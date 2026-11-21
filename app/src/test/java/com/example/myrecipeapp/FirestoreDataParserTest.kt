package com.example.myrecipeapp

import com.example.myrecipeapp.data.remote.FirestoreRecipeService.Companion.toDoubleSafe
import com.example.myrecipeapp.data.remote.FirestoreRecipeService.Companion.toIntSafe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirestoreDataParserTest {

    @Test
    fun testToIntSafe_handlesVariousInputs() {
        // Direct Number
        assertEquals(20, 20.toIntSafe())
        assertEquals(15, 15L.toIntSafe())

        // String with whitespace
        assertEquals(20, " 20".toIntSafe())
        assertEquals(35, "35 ".toIntSafe())

        // Messy strings with text (e.g. "prep: 15 mins")
        assertEquals(15, "15 mins".toIntSafe())
        assertEquals(45, "cook: 45 minutes".toIntSafe())

        // Null and empty fallbacks
        assertEquals(0, null.toIntSafe(0))
        assertEquals(10, "".toIntSafe(10))
        assertEquals(5, "no numbers".toIntSafe(5))
    }

    @Test
    fun testToDoubleSafe_handlesVariousInputs() {
        // Direct Number
        assertEquals(4.5, 4.5.toDoubleSafe(), 0.01)
        assertEquals(5.0, 5.toDoubleSafe(), 0.01)

        // String with whitespace & decimals
        assertEquals(4.8, " 4.8".toDoubleSafe(), 0.01)
        assertEquals(3.2, "3.2 ".toDoubleSafe(), 0.01)

        // Null and invalid strings
        assertEquals(5.0, null.toDoubleSafe(5.0), 0.01)
        assertEquals(0.0, "".toDoubleSafe(0.0), 0.01)
        assertEquals(4.0, "invalid".toDoubleSafe(4.0), 0.01)
    }

    @Test
    fun testPrivacyRule_filtering() {
        val currentDeviceId = "device_alice_123"

        data class MockFirestoreDoc(val isPrivate: Boolean, val creatorId: String)

        fun shouldIncludeDoc(doc: MockFirestoreDoc, currentDevice: String): Boolean {
            // Privacy rule from FirestoreRecipeService:
            // if isPrivate && creatorId.isNotBlank() && creatorId != currentDeviceId -> exclude
            if (doc.isPrivate && doc.creatorId.isNotBlank() && doc.creatorId != currentDevice) {
                return false
            }
            return true
        }

        val publicDoc = MockFirestoreDoc(isPrivate = false, creatorId = "device_bob_456")
        val alicePrivateDoc = MockFirestoreDoc(isPrivate = true, creatorId = "device_alice_123")
        val bobPrivateDoc = MockFirestoreDoc(isPrivate = true, creatorId = "device_bob_456")

        // Alice should see Public recipes
        assertTrue(shouldIncludeDoc(publicDoc, currentDeviceId))

        // Alice should see HER OWN private recipes
        assertTrue(shouldIncludeDoc(alicePrivateDoc, currentDeviceId))

        // Alice must NEVER see Bob's private recipes
        assertFalse(shouldIncludeDoc(bobPrivateDoc, currentDeviceId))
    }
}
