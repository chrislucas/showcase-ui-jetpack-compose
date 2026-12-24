package com.br.showcasejetpackcompose

import android.app.Application
import com.br.showcasejetpackcompose.core.di.AppContainer
import org.maplibre.android.MapLibre

class CustomApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
    }
}
