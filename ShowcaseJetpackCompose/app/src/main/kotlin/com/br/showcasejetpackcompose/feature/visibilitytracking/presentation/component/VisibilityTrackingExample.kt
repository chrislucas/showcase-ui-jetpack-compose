package com.br.showcasejetpackcompose.feature.visibilitytracking.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Lista preguiçosa apenas compõe itens dentro do campo visível (+ beyondBounds):
 * exponho os índices reportados pela [LazyListLayoutInfo] para simular observação de visibilidade.
 */
@Composable
fun VisibilityTrackingExample() {
    val listState = rememberLazyListState()
    val payloads = remember { List(160) { index -> "Registo ${index.inc()}" } }
    val visibleSummary by remember {
        derivedStateOf {
            val info = listState.layoutInfo.visibleItemsInfo
            if (info.isEmpty()) {
                "sem itens criados neste instante"
            } else {
                val first = info.first().index
                val last = info.last().index
                "índices $first até $last, total criados neste ciclo=${info.size}"
            }
        }
    }

    var streamed by remember { mutableStateOf("") }
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.map { it.index } }
            .distinctUntilChanged()
            .collect {
                streamed = if (it.isEmpty()) {
                    "(vazio)"
                } else {
                    it.joinToString(prefix = "[", postfix = "]")
                }
            }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Text(
            "Snapshot derivedStateOf: $visibleSummary",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.semantics {
                contentDescription =
                    "Resumo texto para leitura de elementos visivelmente criados atualmente dentro da LazyColumn."
            },
        )
        Text(
            "SnapshotFlow (delta): $streamed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.semantics {
                contentDescription =
                    "Segundo resumo usando snapshotFlow apenas quando os índices mudam durante o scroll."
            },
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(top = 12.dp)
                .height(240.dp),
        ) {
            itemsIndexed(payloads, key = { _, value -> value }) { index, payload ->
                Text(
                    payload,
                    Modifier.semantics {
                        contentDescription =
                            "$payload; posição $index dentro da lista observable"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Preview(showBackground = true, name = "Visibility lazy")
@Composable
private fun VisibilityTrackingExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        VisibilityTrackingExample()
    }
}
