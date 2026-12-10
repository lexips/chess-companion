package com.chesscompanion.app.capture

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.chesscompanion.app.AppState

/**
 * Activity trasparente: mostra la richiesta di consenso di Android per la cattura dello schermo
 * e, se l'utente accetta, avvia CaptureService. Non salva nulla.
 */
class CaptureRequestActivity : ComponentActivity() {

    private val projectionRequest =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (result.resultCode == Activity.RESULT_OK && data != null) {
                AppState.captureBusy = true
                AppState.captureStatus = "Cattura in corso..."
                val serviceIntent = Intent(this, CaptureService::class.java)
                    .putExtra(CaptureService.EXTRA_RESULT_CODE, result.resultCode)
                    .putExtra(CaptureService.EXTRA_RESULT_DATA, data)
                ContextCompat.startForegroundService(this, serviceIntent)
            } else {
                AppState.captureStatus = "Consenso negato: nessuna cattura eseguita."
            }
            finish()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            val manager = getSystemService(MediaProjectionManager::class.java)
            projectionRequest.launch(manager.createScreenCaptureIntent())
        }
    }
}
