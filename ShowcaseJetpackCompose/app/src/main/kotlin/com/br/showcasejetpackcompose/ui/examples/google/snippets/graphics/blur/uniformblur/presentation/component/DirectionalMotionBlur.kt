package com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.uniformblur.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.ui.examples.google.snippets.ui.theme.ShowcaseJetpackComposeTheme

@Composable
fun DirectionalMotionBlurImageComponent(modifier: Modifier = Modifier) {
    /*
        Cria um efeito motion-blur direcionado a passar radiuxX e radiusY para
        o Modifier.blur
     */
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.sunset),
            contentDescription = stringResource(id = R.string.sunset_image_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier.blur(
                radiusX = 20.dp,
                radiusY = 5.dp,
                edgeTreatment = BlurredEdgeTreatment.Unbounded
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Directional Motion Blur Image claro",
    showSystemUi = true
)
@Composable
private fun DirectionalMotionBlurImageComponentPreview() {
    ShowcaseJetpackComposeTheme {
        DirectionalMotionBlurImageComponent()
    }
}
