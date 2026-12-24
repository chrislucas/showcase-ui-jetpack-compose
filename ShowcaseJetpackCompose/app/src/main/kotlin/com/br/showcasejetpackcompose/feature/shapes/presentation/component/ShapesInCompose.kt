package com.br.showcasejetpackcompose.feature.shapes.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.tooling.preview.Preview
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath

/*
    https://developer.android.com/develop/ui/compose/graphics/draw/shapes?hl=pt-br
 */

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HexagonShape() {
    /*
        https://developer.android.com/develop/ui/compose/graphics/draw/shapes#create-polygons
     */
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val roundedPolygon = RoundedPolygon(
                    numVertices = 6,
                    radius = size.minDimension / 2f,
                    centerX = size.width / 2f,
                    centerY = size.height / 2f,
                )
                val roundedPolygonPath = roundedPolygon.toPath().asComposePath()
                onDrawBehind {
                    drawPath(roundedPolygonPath, color = Color.Blue)
                }
            }
    )
}
