package com.br.showcasejetpackcompose.ui.examples.maps.maplibre.sample.core

import org.maplibre.android.maps.Style


object TestStyles {
    const val DEMOTILES = "https://demotiles.maplibre.org/style.json"

    const val AMERICANA = "https://americanamap.org/style.json"

    const val OPEN_FREE_MAP_LIBERTY = "https://tiles.openfreemap.org/styles/liberty"

    const val OPEN_FREE_MAP_BRIGHT = "https://tiles.openfreemap.org/styles/bright"

    private fun protoMaps(style: String): String {
        return "https://api.protomaps.com/styles/v2/${style}.json?key=e761cc7daedf832a"
    }
    val PROTO_MAPS_LIGHT = protoMaps("light")

    val PROTO_MAPS_DARK = protoMaps("dark")

    val PROTO_MAPS_GRAYSCALE = protoMaps("grayscale")

    val PROTO_MAPS_WHITE = protoMaps("white")

    val PROTO_MAPS_BLACK = protoMaps("black")

    fun getPredefinedStyleWithFallback(name: String): String {
        try {
            val style = Style.getPredefinedStyle(name)
            return style
        } catch (_: Exception) {
            return OPEN_FREE_MAP_LIBERTY
        }
    }
}