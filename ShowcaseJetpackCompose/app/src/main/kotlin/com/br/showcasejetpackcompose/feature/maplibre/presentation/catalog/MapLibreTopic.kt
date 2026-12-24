package com.br.showcasejetpackcompose.feature.maplibre.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ActivityLink
import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.maplibre.presentation.screen.MapLibreLoadFromJsonActivity
import com.br.showcasejetpackcompose.feature.maplibre.presentation.screen.MapLibreWithListSaverActivity
import com.br.showcasejetpackcompose.feature.maplibre.presentation.screen.MapLibreWithViewModelActivity
import com.br.showcasejetpackcompose.feature.maplibre.presentation.screen.MapUnavailableNotice
import com.br.showcasejetpackcompose.feature.maplibre.presentation.screen.SimpleMapLibreViewActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val mapLibreTopic = Topic(
    id = "maplibre",
    title = "MapLibre",
    examples = listOf(
        ExampleModel(
            title = "Map Unavailable Notice",
            description = "MapLibreFromJsonScreen.kt",
            fullScreenSlide = true,
            content = { MapUnavailableNotice() },
        ),
    ),
    activities = listOf(
        ActivityLink(title = "Map Libre Load From Json", activity = MapLibreLoadFromJsonActivity::class),
        ActivityLink(title = "Map Libre With List Saver", activity = MapLibreWithListSaverActivity::class),
        ActivityLink(title = "Map Libre With View Model", activity = MapLibreWithViewModelActivity::class),
        ActivityLink(title = "Simple Map Libre View", activity = SimpleMapLibreViewActivity::class),
    ),
)
