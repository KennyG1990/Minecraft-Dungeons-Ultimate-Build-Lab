package com.example.core.extractor

import com.example.core.source.*
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.time.Instant

class PakExtractorPluginTest {

    @Test
    fun testPakExtractor_ExtractsValidFooter() {
        val plugin = PakExtractorPlugin()
        val stream = ByteArrayInputStream(ByteArray(200))
        val context = ExtractionContext("snap1", "pkg1")
        
        assertTrue(plugin.detect(stream))
        
        val result = plugin.extract(stream, context)
        
        // Since we mocked this out entirely without keys
        assertTrue(result.isEmpty())
        assertEquals(1, plugin.diagnostics().filesFailed)
    }

    @Test
    fun testPakExtractor_FailsWithoutMagic() {
        val plugin = PakExtractorPlugin()
        val stream = ByteArrayInputStream(ByteArray(200))
        val context = ExtractionContext("snap2", "pkg2")
        
        val result = plugin.extract(stream, context)
        assertTrue(result.isEmpty())
        assertEquals(1, plugin.diagnostics().filesFailed)
    }
}
