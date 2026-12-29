package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.presentation.component

import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * Mostra os dois parâmetros que a versão original congela na primeira composição.
 *
 * Troque a versão ou o estado mínimo e depois passe o limite por CREATED e RESUMED.
 */
@Composable
fun OriginalVsImprovedSample(modifier: Modifier = Modifier) {
    LifecycleSimulator(modifier = modifier) {
        var version by remember { mutableIntStateOf(1) }
        var minState by remember { mutableStateOf(Lifecycle.State.STARTED) }

        Button(onClick = { version++ }) { Text("Versão da lambda: $version") }
        StateSelector(label = "minActiveState", selected = minState, onSelect = { minState = it })
        HorizontalDivider()
        CapturedValues(version = version, minActiveState = minState)
    }
}

/** [version] chega como parâmetro comum: a lambda captura o valor, e não um `State`. */
@Composable
internal fun CapturedValues(version: Int, minActiveState: Lifecycle.State) {
    var original by remember { mutableStateOf("—") }
    var improved by remember { mutableStateOf("—") }

    ComponentLifecycleAware(
        minActiveState = minActiveState,
        onStateActive = { original = "v$version em $minActiveState" },
    )
    LifecycleAwareEffect(minActiveState = minActiveState) {
        improved = "v$version em $minActiveState"
    }

    Text("Original executou: $original")
    Text("Melhorado executou: $improved")
}

@Preview(showBackground = true)
@Composable
private fun OriginalVsImprovedSamplePreview() {
    ShowcaseJetpackComposeTheme { OriginalVsImprovedSample() }
}
