package com.chesscompanion.app.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chesscompanion.app.AppState

private val SIZE_LABELS = listOf("S", "M", "L")

/** Contenuto della finestra flottante. Per ora e' un segnaposto: l'analisi arrivera' nelle fasi 2-4. */
@Composable
fun OverlayPanel(
    onClose: () -> Unit,
    onSizeChanged: (Int) -> Unit,
    onMinimizedChanged: (Boolean) -> Unit,
    onCaptureTest: () -> Unit,
) {
    var minimized by remember { mutableStateOf(false) }
    var sizeIndex by remember { mutableIntStateOf(1) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            if (minimized) {
                Row {
                    TextButton(onClick = {
                        minimized = false
                        onMinimizedChanged(false)
                    }) { Text("Apri") }
                    TextButton(onClick = onClose) { Text("X") }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            minimized = true
                            onMinimizedChanged(true)
                        }) { Text("Riduci") }
                        TextButton(onClick = {
                            sizeIndex = (sizeIndex + 1) % SIZE_LABELS.size
                            onSizeChanged(sizeIndex)
                        }) { Text("Dim: " + SIZE_LABELS[sizeIndex]) }
                        TextButton(onClick = onClose) { Text("X") }
                    }
                    Text("Chess Companion", fontSize = 15.sp)
                    Text(
                        "Posizione: non ancora rilevata (arriva nella Fase 3).",
                        fontSize = 12.sp
                    )
                    Text("Cattura: " + AppState.captureStatus, fontSize = 12.sp)
                    Button(onClick = onCaptureTest, enabled = !AppState.captureBusy) {
                        Text("Test cattura", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
