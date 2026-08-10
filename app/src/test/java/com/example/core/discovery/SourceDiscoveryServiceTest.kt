package com.example.core.discovery

import com.example.core.source.SnapshotStatus
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files

class SourceDiscoveryServiceTest {

    @Test
    fun testDiscovery_NoPathFound_ReturnsEmptyBlockedSnapshot() {
        val service = SourceDiscoveryService()
        // Provide a deliberately non-existent path
        val snapshot = service.discover(File("/does/not/exist/12345"))
        
        assertEquals(SnapshotStatus.RESEARCH, snapshot.status)
        assertTrue(snapshot.sourcePackages.isEmpty())
        assertEquals("NONE", snapshot.sourceRootFingerprint)
    }

    @Test
    fun testDiscovery_PathFound_HashesFiles() {
        val tempDir = Files.createTempDirectory("mcd_test_discovery").toFile()
        try {
            // Create a fake pak file
            val fakePak = File(tempDir, "test.pak")
            fakePak.writeText("fake pak data")
            
            val service = SourceDiscoveryService()
            val snapshot = service.discover(tempDir)
            
            assertEquals(1, snapshot.sourcePackages.size)
            assertEquals("test.pak", snapshot.sourcePackages[0].fileName)
            assertNotEquals("NONE", snapshot.sourceRootFingerprint)
            assertNotEquals("EMPTY", snapshot.sourceRootFingerprint)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
