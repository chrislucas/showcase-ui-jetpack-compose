package com.br.showcasejetpackcompose.feature.textfieldstate.presentation.component

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.common.safeDrawing

/*
    https://gemini.google.com/app/54f02623e8e8ba42?pli=1
 */

@Preview(showBackground = true)
@Composable
fun SimpleTextFieldState() {
    val stateText = rememberTextFieldState(initialText = "")
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .safeDrawing()
    ) {
        OutlinedTextField(state = stateText, label = { Text("Label") })
        Text("Typing: ${stateText.text}")

        val context = LocalContext.current
        Button(
            onClick = {
                Toast.makeText(
                    context,
                    "Text: ${if (stateText.text.isEmpty()) "Empty" else stateText.text.toString()}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Show Toast")
        }
    }
}
