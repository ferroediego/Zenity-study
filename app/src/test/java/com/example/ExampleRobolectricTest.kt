package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DemoDataFactory
import com.example.data.LocalStudyStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `read app_name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("FocusPro", appName)
    }

    @Test
    fun `local storage serializes and deserializes demo state`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = LocalStudyStorage(context)
        val demo = DemoDataFactory.createRichDemoSnapshot()

        val json = storage.serializeToJson(demo)
        val restored = storage.deserializeFromJson(json)

        assertEquals(demo.subjects.size, restored.subjects.size)
        assertEquals(demo.sessions.size, restored.sessions.size)
        assertEquals(demo.reviews.size, restored.reviews.size)
        assertEquals(demo.flashcards.size, restored.flashcards.size)
        assertTrue(storage.generateSessionsCsv(restored).contains("Direito Constitucional"))
    }
}
