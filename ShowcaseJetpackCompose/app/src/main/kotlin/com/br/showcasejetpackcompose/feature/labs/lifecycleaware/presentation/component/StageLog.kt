package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.Lifecycle

/** Linha do tempo do lab: aparece na tela e no Logcat (tag [TAG]), onde dá para ver o DESTROYED da Activity. */
class StageLog {
    private val _entries = mutableStateListOf<String>()
    val entries: List<String> get() = _entries

    fun add(state: Lifecycle.State, action: String) {
        val entry = "$state: $action"
        Log.d(TAG, entry)
        _entries += entry
    }

    companion object {
        const val TAG = "LifecycleAwareLab"
    }
}
