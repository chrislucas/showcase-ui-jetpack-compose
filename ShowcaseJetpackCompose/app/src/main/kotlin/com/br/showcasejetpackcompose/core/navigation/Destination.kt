package com.br.showcasejetpackcompose.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destination : NavKey {
    @Serializable
    data object Components : Destination

    @Serializable
    data object FoundationLayout : Destination

    @Serializable
    data object LayoutApp : Destination

    @Serializable
    data object TouchAndInput : Destination

    @Serializable
    data object Settings : Destination
}
