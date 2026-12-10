package com.chesscompanion.app.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.ServiceCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.ViewTreeSavedStateRegistryOwner
import com.chesscompanion.app.Notifications
import com.chesscompanion.app.capture.CaptureRequestActivity

/**
 * Mostra la finestra flottante sopra le altre app.
 * La barra scura in alto serve per trascinare la finestra.
 */
class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private var rootView: LinearLayout? = null
    private val owner = OverlayLifecycleOwner()

    private val widthsDp = listOf(200, 260, 320)
    private var widthIndex = 1

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, NOTIFICATION_ID,
            Notifications.build(this, "Finestra flottante attiva"),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (rootView == null) showOverlay()
        return START_NOT_STICKY
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun showOverlay() {
        owner.start()

        params = WindowManager.LayoutParams(
            dp(widthsDp[widthIndex]),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(120)
        }

        val handle = View(this).apply {
            setBackgroundColor(0x44FFFFFF)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(22))
        }
        attachDragBehaviour(handle)

        val compose = ComposeView(this).apply {
            setContent {
                OverlayPanel(
                    onClose = { stopSelf() },
                    onSizeChanged = { index ->
                        widthIndex = index
                        params.width = dp(widthsDp[index])
                        rootView?.let { windowManager.updateViewLayout(it, params) }
                    },
                    onMinimizedChanged = { minimized ->
                        params.width =
                            if (minimized) WindowManager.LayoutParams.WRAP_CONTENT
                            else dp(widthsDp[widthIndex])
                        rootView?.let { windowManager.updateViewLayout(it, params) }
                    },
                    onCaptureTest = {
                        startActivity(
                            Intent(this@OverlayService, CaptureRequestActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                )
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(0xEE1E1E24.toInt())
                cornerRadius = dp(16).toFloat()
            }
            clipToOutline = true
            addView(handle)
            addView(compose)
        }
        // Compose dentro un servizio ha bisogno di questi "proprietari" per funzionare.
        root.setViewTreeLifecycleOwner(owner)
        ViewTreeSavedStateRegistryOwner.set(root, owner)

        rootView = root
        windowManager.addView(root, params)
    }

    private fun attachDragBehaviour(handle: View) {
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        handle.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()
                    rootView?.let { windowManager.updateViewLayout(it, params) }
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        rootView?.let {
            runCatching { windowManager.removeView(it) }
        }
        rootView = null
        owner.stop()
        super.onDestroy()
    }

    private class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val controller = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry

        fun start() {
            controller.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }

        fun stop() {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 1
    }
}
