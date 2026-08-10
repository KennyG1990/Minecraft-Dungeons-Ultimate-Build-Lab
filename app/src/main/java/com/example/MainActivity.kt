package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MyApplicationTheme
import com.example.core.PipelineHarness
import com.example.core.audit.CompletenessReport
import com.example.core.source.*
import com.example.core.compiler.CompiledSnapshot
import java.time.Instant

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainAppScreen()
      }
    }
  }
}

enum class AppScreen {
    PIPELINE, BUILDER
}

@Composable
fun MainAppScreen() {
    var currentScreen by remember { mutableStateOf(AppScreen.PIPELINE) }
    var dataBuildResult by remember { mutableStateOf<com.example.core.DataBuildResult?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen == AppScreen.PIPELINE,
                    onClick = { currentScreen = AppScreen.PIPELINE },
                    icon = { Text("DB") },
                    label = { Text("Extraction") }
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.BUILDER,
                    onClick = { currentScreen = AppScreen.BUILDER },
                    icon = { Text("Build") },
                    label = { Text("Builder") },
                    enabled = dataBuildResult?.snapshot != null
                )
            }
        }
    ) { innerPadding ->
        when (currentScreen) {
            AppScreen.PIPELINE -> PipelineDashboard(
                modifier = Modifier.padding(innerPadding),
                result = dataBuildResult,
                onRunExtraction = { dataBuildResult = it }
            )
            AppScreen.BUILDER -> BuilderView(
                modifier = Modifier.padding(innerPadding),
                snapshot = dataBuildResult?.snapshot
            )
        }
    }
}

@Composable
fun BuilderView(modifier: Modifier = Modifier, snapshot: CompiledSnapshot?) {
    Column(modifier = modifier.padding(16.dp).fillMaxSize()) {
        Text("Rules-Aware Builder (Phase 1)", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (snapshot == null) {
            Text("No canonical data snapshot available. Run extraction first.")
            return@Column
        }

        val mockWeapon = snapshot.entities["mcd:item:mock_sword"]?.displayName ?: "None selected"
        
        // Placeholder for the equipment slots
        EquipmentSlotCard(title = "Melee Weapon", itemDescription = mockWeapon)
        EquipmentSlotCard(title = "Armor", itemDescription = "None selected")
        EquipmentSlotCard(title = "Ranged Weapon", itemDescription = "None selected")
        
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ArtifactSlotCard(modifier = Modifier.weight(1f), title = "Artifact 1")
            ArtifactSlotCard(modifier = Modifier.weight(1f), title = "Artifact 2")
            ArtifactSlotCard(modifier = Modifier.weight(1f), title = "Artifact 3")
        }
    }
}

@Composable
fun EquipmentSlotCard(title: String, itemDescription: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(itemDescription, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ArtifactSlotCard(modifier: Modifier = Modifier, title: String) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text("Empty", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PipelineDashboard(
    modifier: Modifier = Modifier,
    result: com.example.core.DataBuildResult?,
    onRunExtraction: (com.example.core.DataBuildResult) -> Unit
) {
  
  Column(modifier = modifier.padding(16.dp).fillMaxSize()) {
    Text("Minecraft Dungeons Ultimate Build Lab", style = MaterialTheme.typography.headlineSmall)
    Text("Phase 0: Data Foundation & Extraction", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
    
    Spacer(modifier = Modifier.height(24.dp))
    
    Button(onClick = {
        val harness = PipelineHarness()
        val dataDir = java.io.File("/app/game_data") // Will be missing
        // Simulate a snapshot with 0 installed packages for now
        val snapshot = GameSourceSnapshot(
            snapshotId = "dev_local_01",
            gameVersionLabel = "UNKNOWN",
            buildIdentifier = null,
            platformDistribution = PlatformDistribution.UNKNOWN,
            createdAtUtc = Instant.now(),
            extractorVersion = "0.1.0",
            normalizerVersion = "0.1.0",
            rulesetVersion = "0.1.0",
            sourcePackages = emptyList(),
            sourceRootFingerprint = "none",
            canonicalOutputHash = "none",
            status = SnapshotStatus.RESEARCH,
            notes = listOf("Checking local path: \${dataDir.absolutePath}")
        )
        onRunExtraction(harness.runExtraction(snapshot, dataDir))
    }) {
        Text("Run Extraction Pipeline")
    }
    
    Spacer(modifier = Modifier.height(24.dp))
    
    result?.report?.let { report ->
        Text("Extraction Results:", style = MaterialTheme.typography.titleMedium)
        Text("Raw Entities Found: ${report.rawEntitiesTotal}")
        Text("Parse Failures: ${report.rawEntitiesParseFailed}")
        Text("Unmapped Entities: ${report.rawEntitiesUnmapped}")
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Production Gates:", style = MaterialTheme.typography.titleMedium)
        
        for ((name, gateResult) in report.gates) {
            GateStatusRow(name, gateResult.status.name, gateResult.reason)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        if (report.isProductionReady) {
            Text("STATUS: PRODUCTION READY", color = MaterialTheme.colorScheme.primary)
        } else {
            Text("STATUS: RESEARCH / BLOCKED (See missing real extraction)", color = MaterialTheme.colorScheme.error)
        }
    }
  }
}

@Composable
fun GateStatusRow(name: String, status: String, reason: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row {
            Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            val color = when(status) {
                "PASS" -> MaterialTheme.colorScheme.primary
                "FAIL" -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.tertiary
            }
            Text(
                status, 
                color = color,
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (status != "PASS") {
            Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

