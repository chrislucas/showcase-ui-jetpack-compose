package com.br.showcasejetpackcompose.feature.slider.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun SliderExample() {
    var value by remember { mutableFloatStateOf(0.3f) }
    var sliderRange by remember { mutableStateOf(0.2f..0.8f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Text(
            "Valor único: ${(value * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription =
                        "Controlo de deslizamento. Valor ${(value * 100).toInt()} por cento."
                },
            steps = 9,
            valueRange = 0f..1f,
        )
        Text(
            "Intervalo: ${(sliderRange.start * 100).toInt()}% – ${(sliderRange.endInclusive * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                contentDescription =
                    "Intervalo entre ${(sliderRange.start * 100).toInt()} por cento e ${(sliderRange.endInclusive * 100).toInt()} por cento."
            },
        )
        RangeSlider(
            value = sliderRange,
            onValueChange = { sliderRange = it },
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription =
                        "Controlo de intervalo com dois indicadores deslizantes."
                },
            valueRange = 0f..1f,
        )
    }
}

@Preview(showBackground = true, name = "Sliders")
@Composable
private fun SliderExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        SliderExample()
    }
}
