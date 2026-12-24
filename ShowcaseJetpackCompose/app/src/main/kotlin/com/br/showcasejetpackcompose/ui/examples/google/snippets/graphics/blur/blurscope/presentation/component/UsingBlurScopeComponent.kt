package com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.blurscope.presentation.component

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
import com.br.showcasejetpackcompose.R

@Composable
fun UsingBlurScopeComponent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.dog),
            contentDescription = stringResource(R.string.dog_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.blur {
                /*
                    Configure layer properties with BlurScope
                    Ao inves de parrar uma instancia de blurRadiusSpec podemos usar

                    Uma scope function block: BlurScope.() -> Unit
                 */
            }
        )
    }
}