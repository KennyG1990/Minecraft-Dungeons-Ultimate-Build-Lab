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
                    label = { Text("Builder") }
                )
            }
        }
    ) { innerPadding ->
        when (currentScreen) {
            AppScreen.PIPELINE -> PipelineDashboard(modifier = Modifier.padding(innerPadding))
            AppScreen.BUILDER -> BuilderView(modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun BuilderView(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp).fillMaxSize()) {
        Text("Rules-Aware Builder (Phase 1)", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        
        // Placeholder for the equipment slots
        EquipmentSlotCard(title = "Melee Weapon", itemDescription = "None selected")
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
fun PipelineDashboard(modifier: Modifier = Modifier) {
  var report by remember { mutableStateOf<CompletenessReport?>(null) }
  
  Column(modifier = modifier.padding(16.dp).fillMaxSize()) {
    Text("Minecraft Dungeons Ultimate Build Lab", style = MaterialTheme.typography.headlineSmall)
    Text("Phase 0: Data Foundation & Extraction", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
    
    Spacer(modifier = Modifier.height(24.dp))
    
    Button(onClick = {
        val harness = PipelineHarness()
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
            notes = listOf("No local game data found. Awaiting user pak directory.")
        )
        report = harness.runExtraction(snapshot)
    }) {
        Text("Run Extraction Pipeline")
    }
    
    Spacer(modifier = Modifier.height(24.dp))
    
    report?.let {
        Text("Extraction Results:", style = MaterialTheme.typography.titleMedium)
        Text("Raw Entities Found: ${it.rawEntitiesTotal}")
        Text("Parse Failures: ${it.rawEntitiesParseFailed}")
        Text("Unmapped Entities: ${it.rawEntitiesUnmapped}")
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Production Gates:", style = MaterialTheme.typography.titleMedium)
        GateStatusRow("Gate C - Closed Set Reconciliation", it.gateC_ClosedSetReconciliationPass)
        GateStatusRow("Gate D - Inverse Lineage", it.gateD_InverseLineagePass)
        
        Spacer(modifier = Modifier.height(16.dp))
        if (it.isProductionReady) {
            Text("STATUS: PRODUCTION READY", color = MaterialTheme.colorScheme.primary)
        } else {
            Text("STATUS: RESEARCH / BLOCKED", color = MaterialTheme.colorScheme.error)
        }
    }
  }
}

@Composable
fun GateStatusRow(name: String, passed: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(name, modifier = Modifier.weight(1f))
        Text(
            if (passed) "PASS" else "FAIL", 
            color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

