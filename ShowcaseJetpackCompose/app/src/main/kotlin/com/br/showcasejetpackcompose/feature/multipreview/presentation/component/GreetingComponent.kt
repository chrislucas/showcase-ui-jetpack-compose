package com.br.showcasejetpackcompose.feature.multipreview.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.ui.preview.FontScalePreview
import com.br.showcasejetpackcompose.core.ui.preview.LocalePreview

/*
    https://medium.com/@kyle.dahlin0/jetpack-compose-multipreview-setup-e9748b3dc86c
    - Regras
        - o Artigo deixa uma sugestao de regras interessante de como usar essas anotacoes
            - Para conteudo de uma página completa
                - Device, Language
            - Para conteudo grafico ou texto que está alinhado a direita ou esquerda do layout
                - Language
            - Conteudo com texto largo ou componentes de multiplos textos
                - Language, FontScale

    Create custom multipreview annotations
    https://developer.android.com/develop/ui/compose/tooling/previews#preview-multipreview
 */

@LocalePreview
@FontScalePreview
@Composable
fun Greeting() {
    ShowcaseJetpackComposeTheme {
        Box(
            modifier =
            Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            Text(text = stringResource(R.string.app_name))
        }
    }
}
