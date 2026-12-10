package com.chesscompanion.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.chesscompanion.app.capture.CaptureRequestActivity
import com.chesscompanion.app.overlay.OverlayService

class MainActivity : ComponentActivity() {

    // Cambia ogni volta che torniamo nell'app, cosi' lo stato dei permessi si aggiorna.
    private var refreshTick by mutableIntStateOf(0)

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { refreshTick++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = scheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Dashboard(
                        refreshTick = refreshTick,
                        onOpenOverlaySettings = {
                            startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName")
                                )
                            )
                        },
                        onAskNotifications = {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        onStartOverlay = {
                            ContextCompat.startForegroundService(
                                this, Intent(this, OverlayService::class.java)
                            )
                        },
                        onStopOverlay = { stopService(Intent(this, OverlayService::class.java)) },
                        onCaptureTest = {
                            startActivity(Intent(this, CaptureRequestActivity::class.java))
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshTick++
    }
}

@Composable
private fun Dashboard(
    refreshTick: Int,
    onOpenOverlaySettings: () -> Unit,
    onAskNotifications: () -> Unit,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onCaptureTest: () -> Unit,
) {
    val context = LocalContext.current
    val overlayGranted = remember(refreshTick) { Settings.canDrawOverlays(context) }
    val notificationsGranted = remember(refreshTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    Column(
        modifier = Modifier
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Chess Companion", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Fase 1: prototipo. Verifica permessi, finestra flottante e test di cattura schermo. " +
                "L'analisi della scacchiera arrivera' nelle fasi successive.",
            style = MaterialTheme.typography.bodyMedium
        )

        StepCard(
            title = "1. Finestra flottante " + if (overlayGranted) "(permesso concesso)" else "(permesso mancante)",
            body = "Serve il permesso \"Mostra sopra altre app\" per tenere la finestra sopra Chess.com."
        ) {
            if (!overlayGranted) Button(onClick = onOpenOverlaySettings) { Text("Concedi il permesso") }
        }

        StepCard(
            title = "2. Notifiche " + if (notificationsGranted) "(permesso concesso)" else "(permesso mancante)",
            body = "Android mostra una notifica fissa mentre l'overlay o la cattura sono attivi. " +
                "Cosi' sai sempre cosa sta girando."
        ) {
            if (!notificationsGranted) Button(onClick = onAskNotifications) { Text("Consenti notifiche") }
        }

        StepCard(
            title = "3. Overlay",
            body = "Avvia la finestra flottante, poi apri Chess.com: la finestra deve restare visibile sopra."
        ) {
            Button(onClick = onStartOverlay, enabled = overlayGranted) { Text("Avvia overlay") }
            OutlinedButton(onClick = onStopOverlay) { Text("Ferma overlay") }
        }

        StepCard(
            title = "4. Test di cattura schermo",
            body = "Android chiedera' il tuo consenso. L'app cattura un solo fotogramma, lo analizza " +
                "in memoria (non lo salva) e si ferma. Serve a verificare che Chess.com si lasci catturare."
        ) {
            Button(onClick = onCaptureTest, enabled = !AppState.captureBusy) { Text("Esegui test di cattura") }
            Text("Esito: " + AppState.captureStatus, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Privacy: nessuna immagine viene salvata o inviata. L'app non tocca la scacchiera " +
                "e non esegue mosse.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun StepCard(title: String, body: String, actions: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
            actions()
        }
    }
}
