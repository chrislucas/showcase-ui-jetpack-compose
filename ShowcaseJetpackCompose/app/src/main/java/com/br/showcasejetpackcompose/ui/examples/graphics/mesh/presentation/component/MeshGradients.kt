package com.br.showcasejetpackcompose.ui.examples.graphics.mesh.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.MeshGradientPainter

/*
    https://developer.android.com/develop/ui/compose/graphics/draw/mesh-gradient
    Mesh gradiente cria uma transição de cor usando uma grade 2D de patches complexa e
    multi-directional. Diferente dos gradientes lienar e radial, mesh gradiente interpola
    suavemente entre cores numa grade/matriz 2D

    Usar um gradiente de malha em vez de empilhar varios gradientes lineares ou radiais
    ao criar fundos fluídos, orgânicos ou com vários pontos em sua interface de usuário
 */


@Composable
fun MeshGradientSampleComponent(modifier: Modifier = Modifier) {
    val rows = 1
    val columns = 1
    val gradientPainter = remember {
        MeshGradientPainter(rows, columns) {
            // Top Left
            setVertex(0, 0, Offset(0f, 0f), Color.Red)
            // Top Right
            setVertex(0, 1, Offset(1f, 0f), Color.Blue)
            // Bottom Left
            setVertex(1, 0, Offset(0f, 1f), Color.Green)
            // Bottom Right
            setVertex(1, 1, Offset(1f, 1f), Color.Yellow)
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .fillMaxSize()
            .paint(painter = gradientPainter)
    )
}