package com.chesscompanion.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Stato condiviso tra app principale, overlay e servizio di cattura.
 * Va modificato solo dal thread principale.
 */
object AppState {
    var captureStatus by mutableStateOf("Nessuna cattura eseguita.")
    var captureBusy by mutableStateOf(false)
}
