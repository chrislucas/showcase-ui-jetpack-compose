package com.br.justcomposelabs.tutorial.medium.multiplespreviews

import androidx.compose.ui.tooling.preview.Preview

private const val LANGUAGES = "LANGUAGES"

@Preview(
    locale = "pt",
    showBackground = true,
    name = "Portuguese",
    group = LANGUAGES,
    showSystemUi = false,
)
@Preview(
    locale = "es",
    showBackground = true,
    name = "Spanish",
    group = LANGUAGES,
    showSystemUi = false,
)
@Preview(locale = "ko", showBackground = true, name = "Korean", group = LANGUAGES)
@Preview(locale = "ar", showBackground = true, name = "Arabic", group = LANGUAGES)
annotation class LocalePreview
