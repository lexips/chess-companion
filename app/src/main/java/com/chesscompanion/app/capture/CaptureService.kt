package com.chesscompanion.app.capture

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.WindowManager
import androidx.core.app.ServiceCompat
import com.chesscompanion.app.AppState
import com.chesscompanion.app.Notifications
import kotlin.math.max

/**
 * Test di cattura: acquisisce UN solo fotogramma, lo analizza in memoria
 * (dimensioni e luminosita') e poi si ferma. Nessuna immagine viene salvata o inviata.
 */
class CaptureService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var finished = false
    private var attempts = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Il servizio in primo piano va dichiarato subito, prima di usare MediaProjection.
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID,
            Notifications.build(this, "Test di cattura in corso"),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        )
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        if (data == null) {
            finishWith("Dati di autorizzazione mancanti.")
            return START_NOT_STICKY
        }
        try {
            startCapture(resultCode, data)
        } catch (e: Exception) {
            finishWith("Errore durante la cattura: " + (e.message ?: e.javaClass.simpleName))
        }
        return START_NOT_STICKY
    }

    private fun startCapture(resultCode: Int, data: Intent) {
        val manager = getSystemService(MediaProjectionManager::class.java)
        val newProjection = manager.getMediaProjection(resultCode, data)
        projection = newProjection

        // Da Android 14 la callback va registrata prima di creare il display virtuale.
        newProjection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                mainHandler.post { finishWith("Cattura interrotta dal sistema o dall'utente.") }
            }
        }, mainHandler)

        val bounds = getSystemService(WindowManager::class.java).maximumWindowMetrics.bounds
        val width = bounds.width()
        val height = bounds.height()
        val dpi = resources.displayMetrics.densityDpi

        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        imageReader = reader
        virtualDisplay = newProjection.createVirtualDisplay(
            "chess-companion-test", width, height, dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface, null, mainHandler
        )

        // Piccola attesa: lascia sparire la finestra di consenso prima di leggere il fotogramma.
        mainHandler.postDelayed({ grabFrame(width, height) }, FIRST_DELAY_MS)
    }

    private fun grabFrame(width: Int, height: Int) {
        if (finished) return
        val image = imageReader?.acquireLatestImage()
        if (image == null) {
            attempts++
            if (attempts >= MAX_ATTEMPTS) {
                finishWith("Nessun fotogramma ricevuto dal sistema.")
            } else {
                mainHandler.postDelayed({ grabFrame(width, height) }, RETRY_DELAY_MS)
            }
            return
        }
        val message = try {
            analyze(image, width, height)
        } finally {
            image.close()
        }
        finishWith(message)
    }

    /** Campiona alcuni pixel: abbastanza per capire se il fotogramma e' nero o contiene qualcosa. */
    private fun analyze(image: android.media.Image, width: Int, height: Int): String {
        val plane = image.planes[0]
        val buffer = plane.buffer
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride
        val stepX = max(1, width / 40)
        val stepY = max(1, height / 60)

        var sum = 0L
        var count = 0
        var brightest = 0
        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                val offset = y * rowStride + x * pixelStride
                val r = buffer.get(offset).toInt() and 0xFF
                val g = buffer.get(offset + 1).toInt() and 0xFF
                val b = buffer.get(offset + 2).toInt() and 0xFF
                val luma = (r * 299 + g * 587 + b * 114) / 1000
                sum += luma
                count++
                if (luma > brightest) brightest = luma
                x += stepX
            }
            y += stepY
        }
        val average = if (count > 0) sum / count else 0
        return if (brightest < 8) {
            "Fotogramma ricevuto (${width}x$height) ma completamente nero: " +
                "l'app potrebbe bloccare la cattura."
        } else {
            "Cattura riuscita: fotogramma ${width}x$height, luminosita' media $average/255. " +
                "Nessuna immagine e' stata salvata."
        }
    }

    private fun releaseAll() {
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
        val oldProjection = projection
        projection = null
        oldProjection?.stop()
    }

    private fun finishWith(message: String) {
        if (finished) return
        finished = true
        AppState.captureStatus = message
        AppState.captureBusy = false
        releaseAll()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (!finished) {
            finished = true
            AppState.captureBusy = false
            releaseAll()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        private const val NOTIFICATION_ID = 2
        private const val FIRST_DELAY_MS = 1500L
        private const val RETRY_DELAY_MS = 500L
        private const val MAX_ATTEMPTS = 6
    }
}
