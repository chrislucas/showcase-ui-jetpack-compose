package com.br.showcasejetpackcompose.feature.button.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun ButtonsExample(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(onClick = { }) {
            Text("Filled Button")
        }
        ElevatedButton(onClick = { }) {
            Text("Elevated Button")
        }
        FilledTonalButton(onClick = { }) {
            Text("Tonal Button")
        }
        OutlinedButton(onClick = { }) {
            Text("Outlined Button")
        }
        TextButton(onClick = { }) {
            Text("Text Button")
        }
    }
}

@Preview(showBackground = true, name = "Buttons claro")
@Composable
fun ButtonsExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ButtonsExample()
    }
}

@Preview(showBackground = true, name = "Buttons escuro")
@Composable
fun ButtonsExampleDarkPreview() {
    ShowcaseJetpackComposeTheme(darkTheme = true, dynamicColor = false) {
        ButtonsExample()
    }
}
