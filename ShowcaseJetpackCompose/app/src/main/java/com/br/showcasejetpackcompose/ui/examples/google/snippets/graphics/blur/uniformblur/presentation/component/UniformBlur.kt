package com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.uniformblur.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.ui.examples.google.snippets.ui.theme.ShowcaseJetpackComposeTheme

/*
    https://developer.android.com/develop/ui/compose/graphics/blur/overview#progressive-blur

    - Blur effect (desfoque) suaviza os detalhes visuais, cria profundidade de campo fotográfico e
    direcionam o foco para a UI em primeiro plano

    - Modifier.blur: Desfoca o conteúdo desenhado dentro da composable, incluindo
    imagem, shapper, texto e layout containers.

    - Aplicar Modifier.blur renderiza o composable numa layer gráfica separaad.
 */

@Composable
fun UniformBlurImageComponent(modifier: Modifier = Modifier) {
    /*
        Apara aplicar um blur constante ao longo da composable inteira passe um raio em Dp para
        o Modifier.blur. Insera um valor único de raio para desfocar o conteúdo igualmente
        ao longo dos eixos X e Y

        - BlurredEdgeTreatment: Controla como o desfoque é aplicado nas bordas do conteúdo.
        - RoundedCornerShape: Cria um efeito de desfoque uniforme com cantos arredondados.
     */
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.dog),
            contentDescription = "Dog",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .blur(
                    radius = 8.dp,
                    edgeTreatment = BlurredEdgeTreatment(RoundedCornerShape(8.dp))
                )
        )
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
fun UniformBlurImageComponentPreview() {
    ShowcaseJetpackComposeTheme {
        UniformBlurImageComponent()
    }
}
