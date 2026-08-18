package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.engine.ImageCompressor
import com.example.engine.ImageProcessor
import com.example.engine.SampleImageGenerator
import com.example.model.CompressionConfig
import com.example.model.FilterType
import com.example.model.PhotoEditSnapshot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("PhotoForge Photo Editor", appName)
    }

    @Test
    fun `generate sample image and apply filter`() {
        val bitmap = SampleImageGenerator.generateSampleBitmap(
            SampleImageGenerator.SampleType.SUNSET_PEAKS,
            400,
            300
        )
        assertNotNull(bitmap)
        assertEquals(400, bitmap.width)
        assertEquals(300, bitmap.height)

        val snapshot = PhotoEditSnapshot(filter = FilterType.CYBER_NEON)
        val processed = ImageProcessor.processFullBitmap(bitmap, snapshot)
        assertNotNull(processed)
    }

    @Test
    fun `image compressor calculates payload and savings`() = runBlocking {
        val bitmap = SampleImageGenerator.generateSampleBitmap(
            SampleImageGenerator.SampleType.CYBER_CITY,
            400,
            300
        )
        val config = CompressionConfig(quality = 60, scalePercent = 80)
        val payload = ImageCompressor.compressBitmap(bitmap, config)

        assertNotNull(payload)
        assertTrue(payload.bytes.isNotEmpty())
        assertTrue(payload.info.compressedSizeBytes > 0)
    }
}
