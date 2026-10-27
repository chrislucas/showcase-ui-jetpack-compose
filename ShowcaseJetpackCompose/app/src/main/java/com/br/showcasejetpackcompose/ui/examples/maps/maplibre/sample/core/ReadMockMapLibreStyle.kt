package com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample.core

import android.content.Context


fun readMapLibreStyle(context: Context): String {

    return try {
        context.assets.open("maplibre/mapstyle/maplibre_style.json")
            .bufferedReader().use { it.readText() }
    } finally {
        ""
    }
}