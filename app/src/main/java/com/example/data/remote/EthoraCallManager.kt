package com.example.data.remote

import android.content.Context
import android.media.AudioManager
import android.util.Log
import androidx.annotation.Keep
import com.example.data.model.VerifiedType
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

object EthoraConfig {
    const val APP_ID = "6b04934da487fcd823acf82b"
    const val API_ENDPOINT = "https://api.ethora.com/v1"
}

enum class CallType {
    VOICE, VIDEO
}

enum class CallState {
    IDLE, OUTGOING_RINGING, INCOMING_RINGING, ACTIVE, ENDED, MISSED, DECLINED
}

@Keep
@IgnoreExtraProperties
data class CallSession(
    val callId: String = "",
    val chatId: String = "",
    val participants: List<String> = emptyList(),
    val callerId: String = "",
    val callerName: String = "",
    val callerUsername: String = "",
    val callerVerifiedType: String = "none",
    val calleeId: String = "",
    val calleeName: String = "",
    val callType: String = "voice", // "voice" | "video"
    val state: String = "ringing", // "ringing" | "active" | "ended" | "declined" | "missed"
    val roomId: String = "",
    @ServerTimestamp val startedAt: Timestamp? = null,
    val endedAt: Timestamp? = null,
    val durationSec: Int = 0
)

class EthoraCallManager(private val context: Context) {
    private val db: FirebaseFirestore = FirestoreProvider.get(context)
    private val audioManager: AudioManager? =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var activeChatListener: ListenerRegistration? = null
    private val incomingListeners = mutableMapOf<String, ListenerRegistration>()
    private var ringTimeoutJob: Job? = null

    private val _currentCall = MutableStateFlow<CallSession?>(null)
    val currentCall: StateFlow<CallSession?> = _currentCall.asStateFlow()

    private val _callState = MutableStateFlow(CallState.IDLE)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _callHistory = MutableStateFlow<List<CallSession>>(emptyList())
    val callHistory: StateFlow<List<CallSession>> = _callHistory.asStateFlow()

    private val _callError = MutableStateFlow<String?>(null)
    val callError: StateFlow<String?> = _callError.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(true)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private val _isCameraOn = MutableStateFlow(true)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn.asStateFlow()

    private val _isFrontCamera = MutableStateFlow(true)
    val isFrontCamera: StateFlow<Boolean> = _isFrontCamera.asStateFlow()

    fun observeActiveChatCalls(chatId: String?, currentUid: String) {
        activeChatListener?.remove()
        activeChatListener = null
        if (chatId.isNullOrBlank() || currentUid.isBlank()) {
            _callHistory.value = emptyList()
            return
        }

        activeChatListener = db.collection("chats")
            .document(chatId)
            .collection("calls")
            .whereArrayContains("participants", currentUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("EthoraCallManager", "Failed observing chat calls for $chatId", error)
                    return@addSnapshotListener
                }
                val sessions = snapshot?.documents
                    ?.mapNotNull { doc ->
                        try {
                            doc.toObject(CallSession::class.java)
                        } catch (_: Exception) {
                            null
                        }
                    }
                    ?.sortedBy { it.startedAt?.toDate()?.time ?: Long.MAX_VALUE }
                    ?: emptyList()
                _callHistory.value = sessions
                reconcileCurrentCallFromSnapshots(sessions, currentUid)
            }
    }

    fun observeIncomingCalls(chatIds: List<String>, currentUid: String) {
        if (currentUid.isBlank()) return
        val desired = chatIds.distinct().take(12).toSet()

        // Remove stale listeners
        val toRemove = incomingListeners.keys - desired
        toRemove.forEach { chatId ->
            incomingListeners.remove(chatId)?.remove()
        }

        // Attach missing listeners
        desired.forEach { chatId ->
            if (!incomingListeners.containsKey(chatId)) {
                val reg = db.collection("chats")
                    .document(chatId)
                    .collection("calls")
                    .whereArrayContains("participants", currentUid)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.w("EthoraCallManager", "Incoming call listener error on $chatId: ${error.message}")
                            return@addSnapshotListener
                        }
                        val sessions = snapshot?.documents
                            ?.mapNotNull { doc ->
                                try {
                                    doc.toObject(CallSession::class.java)
                                } catch (_: Exception) {
                                    null
                                }
                            }
                            ?: emptyList()
                        reconcileCurrentCallFromSnapshots(sessions, currentUid)
                    }
                incomingListeners[chatId] = reg
            }
        }
    }

    private fun reconcileCurrentCallFromSnapshots(sessions: List<CallSession>, currentUid: String) {
        val activeLocal = _currentCall.value
        if (activeLocal != null) {
            val updated = sessions.firstOrNull { it.callId == activeLocal.callId }
            if (updated != null) {
                when (updated.state) {
                    "active" -> {
                        ringTimeoutJob?.cancel()
                        ringTimeoutJob = null
                        _currentCall.value = updated
                        _callState.value = CallState.ACTIVE
                    }
                    "ended", "declined", "missed" -> {
                        ringTimeoutJob?.cancel()
                        ringTimeoutJob = null
                        resetCallState()
                    }
                    "ringing" -> {
                        _currentCall.value = updated
                    }
                }
                return
            }
        }

        if (_callState.value == CallState.IDLE) {
            val nowMs = System.currentTimeMillis()
            val ringingForMe = sessions
                .filter {
                    it.state == "ringing" &&
                        it.calleeId == currentUid &&
                        (it.startedAt == null || (nowMs - it.startedAt.toDate().time) < 90_000L)
                }
                .maxByOrNull { it.startedAt?.toDate()?.time ?: nowMs }

            if (ringingForMe != null) {
                _currentCall.value = ringingForMe
                _callState.value = CallState.INCOMING_RINGING
            }
        }
    }

    fun startCall(
        chatId: String,
        currentUid: String,
        currentName: String,
        currentUsername: String,
        currentVerifiedType: String,
        peerId: String,
        peerName: String,
        callType: CallType
    ) {
        if (chatId.isBlank() || currentUid.isBlank() || peerId.isBlank() || currentUid == peerId) return
        scope.launch {
            try {
                val callId = UUID.randomUUID().toString()
                val roomId = "ethora_${EthoraConfig.APP_ID}_${chatId}_${System.currentTimeMillis()}"
                val typeStr = if (callType == CallType.VIDEO) "video" else "voice"
                val participants = listOf(currentUid, peerId)
                val safeName = currentName.ifBlank { "Nabd User" }.take(60)
                val safeUsername = currentUsername.lowercase().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' }.take(24)

                val safeVerifiedType = VerifiedType.fromKey(currentVerifiedType).key

                val payload = hashMapOf<String, Any?>(
                    "callId" to callId,
                    "chatId" to chatId,
                    "participants" to participants,
                    "callerId" to currentUid,
                    "callerName" to safeName,
                    "callerUsername" to safeUsername,
                    "callerVerifiedType" to safeVerifiedType,
                    "calleeId" to peerId,
                    "calleeName" to peerName.ifBlank { "Nabd User" }.take(60),
                    "callType" to typeStr,
                    "state" to "ringing",
                    "roomId" to roomId,
                    "startedAt" to FieldValue.serverTimestamp(),
                    "durationSec" to 0
                )

                val localSession = CallSession(
                    callId = callId,
                    chatId = chatId,
                    participants = participants,
                    callerId = currentUid,
                    callerName = safeName,
                    callerUsername = safeUsername,
                    callerVerifiedType = safeVerifiedType,
                    calleeId = peerId,
                    calleeName = peerName.ifBlank { "Nabd User" }.take(60),
                    callType = typeStr,
                    state = "ringing",
                    roomId = roomId,
                    startedAt = Timestamp.now(),
                    durationSec = 0
                )

                _isSpeakerOn.value = (callType == CallType.VIDEO)
                _isCameraOn.value = (callType == CallType.VIDEO)
                _isMuted.value = false
                applyAudioRouting()

                _currentCall.value = localSession
                _callState.value = CallState.OUTGOING_RINGING

                db.collection("chats").document(chatId)
                    .collection("calls").document(callId)
                    .set(payload)
                    .await()

                ringTimeoutJob?.cancel()
                ringTimeoutJob = scope.launch {
                    delay(45_000L)
                    val cur = _currentCall.value
                    if (cur?.callId == callId && _callState.value == CallState.OUTGOING_RINGING) {
                        endCall(cur, currentUid)
                    }
                }

                Log.d("EthoraCallManager", "Started $typeStr call $callId in room $roomId")
            } catch (e: Exception) {
                Log.e("EthoraCallManager", "Error starting call", e)
                _callError.value = e.localizedMessage ?: "Failed to start call"
                resetCallState()
            }
        }
    }

    fun acceptCall(callSession: CallSession) {
        scope.launch {
            try {
                _isSpeakerOn.value = (callSession.callType == "video")
                _isCameraOn.value = (callSession.callType == "video")
                _isMuted.value = false
                applyAudioRouting()

                db.collection("chats").document(callSession.chatId)
                    .collection("calls").document(callSession.callId)
                    .update(
                        mapOf(
                            "state" to "active",
                            "startedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()

                ringTimeoutJob?.cancel()
                ringTimeoutJob = null
                _currentCall.value = callSession.copy(state = "active", startedAt = Timestamp.now())
                _callState.value = CallState.ACTIVE
            } catch (e: Exception) {
                Log.e("EthoraCallManager", "Error accepting call", e)
                _callError.value = e.localizedMessage ?: "Failed to accept call"
            }
        }
    }

    fun declineCall(callSession: CallSession) {
        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        scope.launch {
            try {
                db.collection("chats").document(callSession.chatId)
                    .collection("calls").document(callSession.callId)
                    .update(
                        mapOf(
                            "state" to "declined",
                            "endedAt" to FieldValue.serverTimestamp(),
                            "durationSec" to 0
                        )
                    )
                    .await()
            } catch (e: Exception) {
                Log.e("EthoraCallManager", "Error declining call", e)
            } finally {
                resetCallState()
            }
        }
    }

    fun switchToVideo(callSession: CallSession) {
        scope.launch {
            try {
                _isCameraOn.value = true
                _isSpeakerOn.value = true
                applyAudioRouting()
                _currentCall.value = callSession.copy(callType = "video")

                db.collection("chats").document(callSession.chatId)
                    .collection("calls").document(callSession.callId)
                    .update(mapOf("callType" to "video"))
                    .await()
            } catch (e: Exception) {
                Log.e("EthoraCallManager", "Error switching to video", e)
            }
        }
    }

    fun endCall(callSession: CallSession?, currentUid: String = "") {
        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        if (callSession == null) {
            resetCallState()
            return
        }
        scope.launch {
            try {
                val isUnansweredCallerCancel =
                    callSession.state == "ringing" &&
                        (currentUid.isBlank() || callSession.callerId == currentUid)
                val targetState = if (isUnansweredCallerCancel) "missed" else "ended"
                val elapsedSec = if (callSession.state == "active" && callSession.startedAt != null) {
                    ((System.currentTimeMillis() - callSession.startedAt.toDate().time) / 1000L)
                        .toInt()
                        .coerceIn(1, 86400)
                } else {
                    0
                }

                db.collection("chats").document(callSession.chatId)
                    .collection("calls").document(callSession.callId)
                    .update(
                        mapOf(
                            "state" to targetState,
                            "endedAt" to FieldValue.serverTimestamp(),
                            "durationSec" to elapsedSec
                        )
                    )
                    .await()
            } catch (e: Exception) {
                Log.e("EthoraCallManager", "Error ending call", e)
            } finally {
                resetCallState()
            }
        }
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
        applyAudioRouting()
    }

    fun toggleSpeaker() {
        _isSpeakerOn.value = !_isSpeakerOn.value
        applyAudioRouting()
    }

    fun toggleCamera() {
        _isCameraOn.value = !_isCameraOn.value
    }

    fun flipCamera() {
        _isFrontCamera.value = !_isFrontCamera.value
    }

    fun clearCallError() {
        _callError.value = null
    }

    private fun applyAudioRouting() {
        try {
            audioManager?.let { am ->
                am.mode = AudioManager.MODE_IN_COMMUNICATION
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = _isSpeakerOn.value
                am.isMicrophoneMute = _isMuted.value
            }
        } catch (e: Exception) {
            Log.w("EthoraCallManager", "Audio routing update skipped: ${e.message}")
        }
    }

    private fun resetCallState() {
        try {
            audioManager?.let { am ->
                am.isMicrophoneMute = false
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = false
                am.mode = AudioManager.MODE_NORMAL
            }
        } catch (_: Exception) {
        }
        _currentCall.value = null
        _callState.value = CallState.IDLE
        _isMuted.value = false
        _isSpeakerOn.value = true
        _isCameraOn.value = true
    }

    fun release() {
        ringTimeoutJob?.cancel()
        ringTimeoutJob = null
        activeChatListener?.remove()
        activeChatListener = null
        incomingListeners.values.forEach { it.remove() }
        incomingListeners.clear()
        resetCallState()
        scope.cancel()
    }
}
