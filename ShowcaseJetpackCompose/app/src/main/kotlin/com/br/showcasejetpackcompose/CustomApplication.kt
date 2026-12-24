package com.br.showcasejetpackcompose

import android.app.Application
import org.maplibre.android.MapLibre

class CustomApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
    }
}
