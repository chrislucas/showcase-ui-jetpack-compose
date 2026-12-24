package com.br.showcasejetpackcompose.core.designsystem

import androidx.compose.ui.graphics.Color

data class ThemeOption(
    val name: String,
    val primary: Color
)

val ThemeOptions = listOf(
    ThemeOption("Default", Color(0xFF6750A4)),
    ThemeOption("Emerald", Color(0xFF006B5B)),
    ThemeOption("Ruby", Color(0xFFBF0031)),
    ThemeOption("Sapphire", Color(0xFF005AC1)),
    ThemeOption("Amber", Color(0xFF825500))
)
