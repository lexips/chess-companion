package com.chesscompanion.app.overlay;

import android.view.View;

import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewTreeLifecycleOwner;
import androidx.savedstate.SavedStateRegistryOwner;
import androidx.savedstate.ViewTreeSavedStateRegistryOwner;

/**
 * Collega una vista Compose ai "proprietari" di ciclo di vita e di stato salvato.
 *
 * E' scritta in Java di proposito: le chiamate statiche set(...) esistono in tutte le versioni
 * di AndroidX (nelle versioni nuove sono funzioni Kotlin visibili a Java con lo stesso nome),
 * mentre da Kotlin il modo di chiamarle cambia da una versione all'altra.
 */
final class ViewTreeOwners {

    private ViewTreeOwners() {}

    static void attach(View view, LifecycleOwner lifecycleOwner, SavedStateRegistryOwner savedStateOwner) {
        ViewTreeLifecycleOwner.set(view, lifecycleOwner);
        ViewTreeSavedStateRegistryOwner.set(view, savedStateOwner);
    }
}
