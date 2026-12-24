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
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.ui.examples.google.snippets.ui.theme.ShowcaseJetpackComposeTheme

/**
 * BlurRadiusSpec factories:
 *
 * - [BlurRadiusSpec.verticalGradient]: Smoothly changes the blur radius vertically from top (0f) to bottom (1f) across the layer.
 * - [BlurRadiusSpec.horizontalGradient]: Smoothly changes the blur radius horizontally from the left edge (0f) to the right edge (1f).
 * - [BlurRadiusSpec.linearGradient]: Applies a directional blur transition along a straight line connecting specific DpOffset coordinates.
 * - [BlurRadiusSpec.radialGradient]: Spreads the blur outward from a focal point toward the fallOffRadius boundary.
 * - [BlurRadiusSpec.uniform]: Applies an even blur radius across the entire layer.
 * - [BlurRadiusSpec.shader]: Uses a custom Shader's alpha channel to control and scale the maxRadius at each pixel.
 */

@Composable
fun VerticalProgressiveBlurImageComponent(modifier: Modifier = Modifier) {
    /*
        Apply a progressive blur
        - O desfoque proressivo varia o raio de desfoque em toda a área da composable, criando
        uma transição suave entre regiões nítidas e desfocadas.

        - Passar BlurRadiusSpec para o Modifier.blur
            - Usar o verticalGradient com statusRadius = 0.dp e endRaius = 6.dp para manter o topo
            de uma imagem nítida (sharp) enquanto desfocamos progressivamente em direçao a canto
            inferior
     */
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.dog),
            contentDescription = stringResource(R.string.dog_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.blur(
                blurRadiusSpec = BlurRadiusSpec.verticalGradient(
                    startRadius = 0.dp,
                    endRadius = 6.dp
                ),
                edgeTreatment = BlurredEdgeTreatment(RoundedCornerShape(16.dp))
            )
        )
    }
}

@Preview(showBackground = true, name = "Vertical Progressive Blur Image claro", showSystemUi = true)
@Composable
fun VerticalProgressiveBlurImageComponentPreview() {
    ShowcaseJetpackComposeTheme {
        VerticalProgressiveBlurImageComponent()
    }
}

@Composable
fun HorizontalProgressiveBlurImageComponent(modifier: Modifier = Modifier) {
    /*
        Apply a progressive blur
        - O desfoque proressivo varia o raio de desfoque em toda a área da composable, criando
        uma transição suave entre regiões nítidas e desfocadas.

        - Passar BlurRadiusSpec para o Modifier.blur
            - Usar o verticalGradient com statusRadius = 0.dp e endRaius = 6.dp para manter o topo
            de uma imagem nítida (sharp) enquanto desfocamos progressivamente em direçao a canto
            inferior
     */
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.dog),
            contentDescription = stringResource(R.string.dog_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.blur(
                blurRadiusSpec = BlurRadiusSpec.horizontalGradient(
                    startRadius = 0.dp,
                    endRadius = 6.dp
                ),
                edgeTreatment = BlurredEdgeTreatment(RoundedCornerShape(16.dp))
            )
        )
    }
}

@Preview(showBackground = true, name = "Horizontal Progressive Blur Image claro", showSystemUi = true)
@Composable
fun HorizontalProgressiveBlurImageComponentPreview() {
    ShowcaseJetpackComposeTheme {
        HorizontalProgressiveBlurImageComponent()
    }
}
