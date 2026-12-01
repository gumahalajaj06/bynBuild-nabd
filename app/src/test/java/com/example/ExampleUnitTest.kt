package com.example

import com.example.data.model.ChatThread
import com.example.data.model.Post
import com.example.data.model.UserProfile
import com.example.data.model.VerifiedType
import com.example.util.NabdLanguage
import com.example.util.NabdStrings
import com.example.util.extractHashtags
import com.example.util.extractMentions
import com.example.util.stringsForLanguage
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class ExampleUnitTest {

    @Test
    fun verifiedTypeFromKey_mapsConsoleAndExplicitValues() {
        assertEquals(VerifiedType.PERSONAL, VerifiedType.fromKey("approved"))
        assertEquals(VerifiedType.PERSONAL, VerifiedType.fromKey("APPROVED"))
        assertEquals(VerifiedType.PERSONAL, VerifiedType.fromKey("verified"))
        assertEquals(VerifiedType.PERSONAL, VerifiedType.fromKey("true"))
        assertEquals(VerifiedType.PERSONAL, VerifiedType.fromKey("personal"))
        assertEquals(VerifiedType.BUSINESS, VerifiedType.fromKey("business"))
        assertEquals(VerifiedType.GOVERNMENT, VerifiedType.fromKey("government"))
        assertEquals(VerifiedType.NONE, VerifiedType.fromKey("none"))
        assertEquals(VerifiedType.NONE, VerifiedType.fromKey(""))
        assertEquals(VerifiedType.NONE, VerifiedType.fromKey(null))
    }

    @Test
    fun userProfile_verificationAndPostLengthLogic() {
        val consoleVerified = UserProfile(uid = "u1", verifiedType = "approved", verified = false, showVerifiedBadge = true)
        assertEquals("personal", consoleVerified.effectiveVerifiedType)
        assertEquals("personal", consoleVerified.displayedVerifiedType)
        assertEquals(2000, consoleVerified.maxPostLength)

        val hiddenBadge = UserProfile(uid = "u2", verified = true, verifiedType = "none", showVerifiedBadge = false)
        assertEquals("personal", hiddenBadge.effectiveVerifiedType)
        assertEquals("none", hiddenBadge.displayedVerifiedType)
        assertEquals(2000, hiddenBadge.maxPostLength)

        val businessUser = UserProfile(uid = "u3", verified = true, verifiedType = "business")
        assertEquals("business", businessUser.effectiveVerifiedType)
        assertEquals(2000, businessUser.maxPostLength)

        val standardUser = UserProfile(uid = "u4", verified = false, verifiedType = "none")
        assertEquals("none", standardUser.effectiveVerifiedType)
        assertEquals(500, standardUser.maxPostLength)
    }

    @Test
    fun textParsing_extractsHashtagsAndMentions() {
        val text = "أهلاً بكم في #نبض و #AndroidDev مع @Gumah_Official و @Ameer123 و #androiddev"
        val tags = extractHashtags(text)
        val mentions = extractMentions(text)

        assertTrue(tags.contains("نبض"))
        assertTrue(tags.contains("androiddev"))
        assertEquals(2, tags.size)
        assertEquals(listOf("gumah_official", "ameer123"), mentions)
    }

    @Test
    fun postEngagement_calculatesEffectiveReactionsAndScore() {
        val now = 1_700_000_000_000L
        val post = Post(
            id = "p1",
            likesCount = 2,
            totalReactionsCount = 5,
            reactionsCount = mapOf("like" to 3L, "love" to 2L),
            commentsCount = 4,
            repostsCount = 3,
            viewsCount = 100,
            createdAt = Timestamp(Date(now - 3_600_000L))
        )
        assertEquals(5L, post.effectiveReactionsCount)
        assertEquals(4L, post.effectiveCommentsCount)
        val score = post.engagementScore(nowMs = now)
        assertTrue(score > 0.0)
    }

    @Test
    fun chatThread_resolvesPeerMetadata() {
        val thread = ChatThread(
            id = "chat_a_b",
            participants = listOf("uid_a", "uid_b"),
            participantNames = mapOf("uid_a" to "Ali", "uid_b" to "Sara"),
            participantUsernames = mapOf("uid_a" to "ali", "uid_b" to "sara"),
            participantVerifiedTypes = mapOf("uid_a" to "none", "uid_b" to "personal")
        )
        assertEquals("uid_b", thread.peerUid("uid_a"))
        assertEquals("Sara", thread.peerName("uid_a"))
        assertEquals("personal", thread.peerVerifiedType("uid_a"))
    }

    @Test
    fun localization_allSixLanguagesHaveNonBlankStrings() {
        assertEquals(6, NabdLanguage.entries.size)
        val stringGetters = NabdStrings::class.java.methods.filter {
            it.parameterCount == 0 && it.returnType == String::class.java && it.name.startsWith("get")
        }
        assertTrue(stringGetters.size > 200)
        NabdLanguage.entries.forEach { lang ->
            val bundle = stringsForLanguage(lang)
            stringGetters.forEach { getter ->
                val value = getter.invoke(bundle) as String
                assertFalse("Blank string '${getter.name}' in ${lang.code}", value.isBlank())
            }
        }
    }
}
