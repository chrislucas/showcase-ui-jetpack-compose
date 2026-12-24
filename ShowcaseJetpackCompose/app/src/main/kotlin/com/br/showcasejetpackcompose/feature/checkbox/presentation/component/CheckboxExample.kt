package com.br.showcasejetpackcompose.feature.checkbox.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun CheckboxExample() {
    var newsletter by remember { mutableStateOf(false) }
    var terms by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription =
                        "Receber atualizações. Caixa de seleção ${if (newsletter) "marcada" else "desmarcada"}."
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = newsletter,
                onCheckedChange = { newsletter = it },
                modifier = Modifier.clearAndSetSemantics { },
            )
            Text("Receber atualizações (Row + Checkbox)", modifier = Modifier.clearAndSetSemantics { })
        }

        Checkbox(
            checked = terms,
            onCheckedChange = { terms = it },
            modifier = Modifier.semantics {
                contentDescription = "Aceito os termos, ${if (terms) "marcado" else "desmarcado"}."
            },
        )
        Text(
            "Aceitar termos (Checkbox independente)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = true,
                onCheckedChange = null,
                enabled = false,
                modifier = Modifier.semantics {
                    contentDescription = "Preferência apenas leitura, marcada"
                },
            )
            Text(
                "Leitura (desabilitado)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Preview(showBackground = true, name = "Checkbox")
@Composable
private fun CheckboxExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        CheckboxExample()
    }
}
