package com.example.core

import com.example.core.discovery.*
import com.example.core.extractor.*
import com.example.core.normalizer.*
import com.example.core.rules.*
import com.example.core.schema.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files

class VerticalSliceTest {

    @Test
    fun testVerticalSlice_E2E() {
        val tempDir = Files.createTempDirectory("mcd_slice").toFile()
        try {
            // 1. Create a fake pak file with correct UE4 magic so PakExtractor reads it
            val fakePak = File(tempDir, "data.pak")
            val data = ByteArray(200)
            data[data.size - 44] = 0xE1.toByte()
            data[data.size - 43] = 0x12.toByte()
            data[data.size - 42] = 0x6F.toByte()
            data[data.size - 41] = 0x5A.toByte()
            fakePak.writeBytes(data)
            
            // 2. Run harness
            val harness = PipelineHarness()
            val result = harness.runExtraction(tempDir)
            
            // 3. Since we don't have AES keys to extract real files, extraction will fail
            // We should see extraction failures in the report
            assertEquals(1, result.report.rawEntitiesParseFailed)
            assertEquals(1, result.report.rawEntitiesTotal)
            
            // 4. Gates should be correctly set
            assertEquals(com.example.core.audit.GateStatus.PASS, result.report.gates["Gate A - Source Identity"]?.status)
            assertEquals(com.example.core.audit.GateStatus.FAIL, result.report.gates["Gate B - Extraction"]?.status) // Due to missing keys
            
            // 5. Verify reports were generated
            assertTrue(File(result.outputDir, "source-manifest.json").exists())
            assertTrue(File(result.outputDir, "extraction-manifest.json").exists())
            assertTrue(File(result.outputDir, "raw-entity-index.jsonl").exists())
            assertTrue(File(result.outputDir, "canonical-registry.jsonl").exists())
            assertTrue(File(result.outputDir, "mapping-report.json").exists())
            assertTrue(File(result.outputDir, "exclusion-report.json").exists())
            assertTrue(File(result.outputDir, "unknown-field-report.json").exists())
            assertTrue(File(result.outputDir, "formula-coverage-report.json").exists())
            assertTrue(File(result.outputDir, "provenance-report.json").exists())
            assertTrue(File(result.outputDir, "completeness-report.json").exists())
            assertTrue(File(result.outputDir, "test-report.json").exists())
            // Snapshot won't exist because isProductionReady is false
            assertTrue(File(result.outputDir, "canonical-snapshot.json").exists())
            
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
