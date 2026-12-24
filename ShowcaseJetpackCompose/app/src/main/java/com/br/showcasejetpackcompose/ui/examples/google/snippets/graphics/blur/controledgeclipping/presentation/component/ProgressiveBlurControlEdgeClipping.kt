package com.br.showcasejetpackcompose.ui.examples.google.snippets.graphics.blur.controledgeclipping.presentation.component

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
 * BlurredEdgeTreatment options:
 *
 * - [BlurredEdgeTreatment.Rectangle] (default): Clips the blur result to the
 *   rectangular bounds of the original content and samples the closest edge
 *   pixels (TileMode.Clamp).
 *
 * - [BlurredEdgeTreatment] with shape: Clips the blur result to the specified
 *   Shape (such as RoundedCornerShape(8.dp)) and samples the closest edge
 *   pixels (TileMode.Clamp). Keeps the blurred result sharp at the shape
 *   boundary without bleeding outside the original bounds.
 *
 * - [BlurredEdgeTreatment.Unbounded]: Doesn't clip the blur result
 *   (TileMode.Decal). Pixels outside the content bounds sample transparent
 *   black, making the outer edges of the image appear fuzzy and blurred beyond
 *   the original bounds.
 */

@Composable
fun RoundedCornerShapeImagemComponent(modifier: Modifier = Modifier) {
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

@Preview(showBackground = true, showSystemUi = false)
@Composable
private fun RoundedCornerShapeImagemComponentPreview() {
    ShowcaseJetpackComposeTheme {
        RoundedCornerShapeImagemComponent()
    }
}

@Composable
fun RectangleImagemComponent(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.dog),
            contentDescription = stringResource(R.string.dog_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier.blur(
                blurRadiusSpec = BlurRadiusSpec.verticalGradient(
                    startRadius = 0.dp,
                    endRadius = 6.dp
                )
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
private fun RectangleImagemComponentPreview() {
    ShowcaseJetpackComposeTheme {
        RectangleImagemComponent()
    }
}

@Composable
fun UnboundedImagemComponent(modifier: Modifier = Modifier) {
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
                edgeTreatment = BlurredEdgeTreatment.Unbounded
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = false)
@Composable
private fun UnboundedImagemComponentPreview() {
    ShowcaseJetpackComposeTheme {
        UnboundedImagemComponent()
    }
}
