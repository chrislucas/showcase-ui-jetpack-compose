package com.br.showcasejetpackcompose.feature.gestures.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlin.math.roundToInt

@Composable
fun GestureExample() {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var color by remember { mutableStateOf(Color.Blue) }
    var tapText by remember { mutableStateOf("Tap or drag me") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        color = Color.Green
                        tapText = "Double Tapped!"
                    },
                    onLongPress = {
                        color = Color.Red
                        tapText = "Long Pressed!"
                    },
                    onTap = {
                        color = Color.Magenta
                        tapText = "Tapped!"
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                .size(120.dp)
                .background(color, shape = MaterialTheme.shapes.medium)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offset += dragAmount
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(text = tapText, color = Color.White, modifier = Modifier.padding(8.dp))
        }
    }
}

@Preview(showBackground = true, name = "Gestures")
@Composable
private fun GestureExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(modifier = Modifier.height(380.dp).fillMaxWidth()) {
            GestureExample()
        }
    }
}
