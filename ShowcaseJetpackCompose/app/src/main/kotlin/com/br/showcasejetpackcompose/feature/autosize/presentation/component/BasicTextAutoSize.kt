package com.br.showcasejetpackcompose.feature.autosize.presentation.component

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
    https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/TextAutoSize

    Interface usada pela função composable BasicText para sobreescrever o tamanho
    do texto para que ele automaticamente cresça ou contraia para
    se encaixar no layout
 */

@Preview(showBackground = true)
@Composable
fun BasicTextAutoSize() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(200.dp, 50.dp)
                .border(
                    1.dp,
                    color = Color.Black
                )
        ) {
            BasicText(
                text = "This is a very long text that will be auto-sized to fit within the bounds of the box.",
                modifier = Modifier.fillMaxSize(),
                maxLines = 3,
                softWrap = true,
                /*
                    Automatically size the text with the biggest font size that fits the available space.
                 */
                autoSize = TextAutoSize.StepBased(),
                onTextLayout = { textLayoutResult ->
                    val isTextTruncated =
                        textLayoutResult.didOverflowHeight || textLayoutResult.didOverflowWidth
                    if (isTextTruncated) {
                        // Handle the case when the text is truncated
                        Log.i("BasicTextAutoSize", "Text is truncated")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AutoSizingBasicText() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(
                    200.dp,
                    50.dp
                )
                .border(
                    1.dp,
                    color = Color.Black
                )
        ) {
            BasicText(
                text = "Este é um texto que se ajusta automaticamente ao espaço disponível",
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 12.sp,
                    maxFontSize = 32.sp,
                    // Incremento opcional para transição suave (padrão é 0,25.sp)
                    stepSize = .25.sp
                ),
                maxLines = 1,
                modifier = Modifier
            )
        }
    }
}
