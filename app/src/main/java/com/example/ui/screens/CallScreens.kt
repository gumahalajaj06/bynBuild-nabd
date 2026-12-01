package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VerifiedType
import com.example.data.remote.CallSession
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.VerifiedBadge
import com.example.util.LocalNabdStrings
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun IncomingCallOverlay(
    callSession: CallSession,
    callerVerifiedOverride: String? = null,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val strings = LocalNabdStrings.current
    val resolvedVerifiedType = callerVerifiedOverride
        ?.takeIf { VerifiedType.fromKey(it) != VerifiedType.NONE }
        ?: callSession.callerVerifiedType
    val infiniteTransition = rememberInfiniteTransition(label = "incoming_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val outerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outerAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF090E16), Color(0xFF0E1B24), Color(0xFF070A0F))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = if (callSession.callType == "video") Icons.Filled.Videocam else Icons.Filled.Call,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (callSession.callType == "video") strings.incomingVideoCall else strings.incomingVoiceCall,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(36.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(152.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size((126f * pulseScale).dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = outerAlpha))
                )
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape)
                )
                MonogramAvatar(
                    name = callSession.callerName,
                    colorHex = "#0D9488",
                    avatarPattern = "pulse",
                    size = 98.dp
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = callSession.callerName.ifBlank { strings.nabdUserFallback },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (VerifiedType.fromKey(resolvedVerifiedType) != VerifiedType.NONE) {
                    Spacer(Modifier.width(6.dp))
                    VerifiedBadge(resolvedVerifiedType)
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "@${callSession.callerUsername.ifEmpty { "caller" }}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.68f)
            )

            Spacer(Modifier.height(72.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onDecline,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444), CircleShape)
                            .testTag("decline_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = strings.declineCallLabel,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(strings.declineCallLabel, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onAccept,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981), CircleShape)
                            .testTag("accept_call_button")
                    ) {
                        Icon(
                            imageVector = if (callSession.callType == "video") Icons.Filled.Videocam else Icons.Filled.Phone,
                            contentDescription = strings.acceptCallLabel,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(strings.acceptCallLabel, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun ActiveVoiceCallScreen(
    callSession: CallSession,
    currentUid: String,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onSwitchToVideo: () -> Unit,
    onEndCall: () -> Unit
) {
    val strings = LocalNabdStrings.current
    val isConnected = callSession.state == "active"
    var secondsElapsed by remember(callSession.callId, isConnected) { mutableIntStateOf(0) }

    LaunchedEffect(callSession.callId, isConnected) {
        if (!isConnected) {
            secondsElapsed = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(1000L)
            secondsElapsed++
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voice_halo")
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isConnected && !isMuted) 1.18f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )

    val peerName = if (callSession.callerId == currentUid) {
        callSession.calleeName.ifBlank { strings.nabdUserFallback }
    } else {
        callSession.callerName.ifBlank { strings.nabdUserFallback }
    }
    val timeFormatted = String.format(Locale.US, "%02d:%02d", secondsElapsed / 60, secondsElapsed % 60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B121B), Color(0xFF10202C), Color(0xFF080B10))
                )
            )
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Spacer(Modifier.height(36.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Text(
                    text = "${strings.ethoraHdLabel} · ${strings.voiceCallLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = if (isConnected) timeFormatted else strings.ringingLabel,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Spacer(Modifier.weight(0.6f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(164.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size((134f * haloScale).dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isConnected && !isMuted) 0.22f else 0.10f))
                )
                MonogramAvatar(
                    name = peerName,
                    colorHex = "#0D9488",
                    avatarPattern = "rings",
                    size = 122.dp
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = peerName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (isConnected) strings.connectedHdLabel else strings.ringingLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isConnected) Color(0xFF34D399) else Color.White.copy(alpha = 0.7f)
            )

            Spacer(Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 16.dp)
                ) {
                    CallControlButton(
                        icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        label = if (isMuted) strings.unmuteLabel else strings.muteLabel,
                        isActive = isMuted,
                        activeColor = Color(0xFFF59E0B),
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("voice_mute_button")
                    )

                    CallControlButton(
                        icon = if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        label = strings.speakerLabel,
                        isActive = isSpeakerOn,
                        activeColor = MaterialTheme.colorScheme.primary,
                        onClick = onToggleSpeaker,
                        modifier = Modifier.testTag("voice_speaker_button")
                    )

                    CallControlButton(
                        icon = Icons.Filled.Videocam,
                        label = strings.videoCallLabel,
                        isActive = false,
                        onClick = onSwitchToVideo,
                        modifier = Modifier.testTag("switch_to_video_button")
                    )

                    CallControlButton(
                        icon = Icons.Filled.CallEnd,
                        label = strings.endCallLabel,
                        isActive = true,
                        activeColor = Color(0xFFEF4444),
                        onClick = onEndCall,
                        modifier = Modifier.testTag("end_voice_call_button")
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ActiveVideoCallScreen(
    callSession: CallSession,
    currentUid: String,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    isCameraOn: Boolean,
    isFrontCamera: Boolean,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleCamera: () -> Unit,
    onFlipCamera: () -> Unit,
    onEndCall: () -> Unit
) {
    val strings = LocalNabdStrings.current
    val isConnected = callSession.state == "active"
    var secondsElapsed by remember(callSession.callId, isConnected) { mutableIntStateOf(0) }
    var showControls by remember { mutableStateOf(true) }

    LaunchedEffect(callSession.callId, isConnected) {
        if (!isConnected) {
            secondsElapsed = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(1000L)
            secondsElapsed++
        }
    }

    LaunchedEffect(showControls, isConnected) {
        if (showControls && isConnected) {
            delay(5000L)
            showControls = false
        }
    }

    val peerName = if (callSession.callerId == currentUid) {
        callSession.calleeName.ifBlank { strings.nabdUserFallback }
    } else {
        callSession.callerName.ifBlank { strings.nabdUserFallback }
    }
    val timeFormatted = String.format(Locale.US, "%02d:%02d", secondsElapsed / 60, secondsElapsed % 60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF132634), Color(0xFF090E14))
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showControls = !showControls }
    ) {
        // Remote participant viewport
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MonogramAvatar(
                    name = peerName,
                    colorHex = "#2563EB",
                    avatarPattern = "pulse",
                    size = 112.dp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = peerName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isConnected) "${strings.ethoraWebRtcLabel} · $timeFormatted" else strings.ringingLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }

        // Top bar + Flip Camera
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) Color(0xFF10B981) else Color(0xFFF59E0B))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isConnected) timeFormatted else strings.ringingLabel,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onFlipCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                        .testTag("video_flip_camera_button")
                ) {
                    Icon(Icons.Filled.Cameraswitch, contentDescription = strings.flipCameraDesc, tint = Color.White)
                }
            }
        }

        // Corner PiP local camera preview
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 74.dp, end = 16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.32f)),
                modifier = Modifier.size(106.dp, 152.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isCameraOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                            contentDescription = null,
                            tint = if (isCameraOn) Color(0xFF34D399) else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isCameraOn) {
                                if (isFrontCamera) strings.frontCamLabel else strings.backCamLabel
                            } else {
                                strings.cameraOffLabel
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Auto-hiding translucent control dock
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(32.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleMute, modifier = Modifier.size(48.dp)) {
                            Icon(
                                if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = strings.muteLabel,
                                tint = if (isMuted) Color(0xFFEF4444) else Color.White
                            )
                        }
                        IconButton(onClick = onToggleCamera, modifier = Modifier.size(48.dp)) {
                            Icon(
                                if (isCameraOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                contentDescription = strings.cameraLabel,
                                tint = if (isCameraOn) Color.White else Color(0xFFEF4444)
                            )
                        }
                        IconButton(onClick = onFlipCamera, modifier = Modifier.size(48.dp)) {
                            Icon(
                                Icons.Filled.Cameraswitch,
                                contentDescription = strings.flipCameraDesc,
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onToggleSpeaker, modifier = Modifier.size(48.dp)) {
                            Icon(
                                if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = strings.speakerLabel,
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onEndCall,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444), CircleShape)
                                .testTag("end_video_call_button")
                        ) {
                            Icon(Icons.Filled.CallEnd, contentDescription = strings.endCallLabel, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CallControlButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color = Color.White.copy(alpha = 0.24f),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (isActive) activeColor else Color.White.copy(alpha = 0.12f), CircleShape)
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
