package com.br.justcomposelabs.tutorial.medium.multiplespreviews

import androidx.compose.ui.tooling.preview.Preview

private const val FONT_SCALE = "FONT_SCALE"

@Preview(
    fontScale = 0.85f,
    group = FONT_SCALE,
    showBackground = true,
)
@Preview(
    fontScale = 1f,
    group = FONT_SCALE,
    showBackground = true,
)
@Preview(
    fontScale = 3f,
    group = FONT_SCALE,
    showBackground = true,
)
annotation class FontScalePreview
