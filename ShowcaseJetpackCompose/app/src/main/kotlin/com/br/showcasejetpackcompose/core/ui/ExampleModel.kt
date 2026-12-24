package com.br.showcasejetpackcompose.core.ui

import androidx.compose.runtime.Composable

data class ExampleModel(
    val title: String,
    val description: String,
    /** When true, the slide fills the gallery area without a card wrapper (for layout demos). */
    val fullScreenSlide: Boolean = false,
    val content: @Composable () -> Unit,
)
