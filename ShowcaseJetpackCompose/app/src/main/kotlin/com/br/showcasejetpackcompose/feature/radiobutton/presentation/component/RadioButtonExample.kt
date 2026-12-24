package com.br.showcasejetpackcompose.feature.radiobutton.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/*
    TODO estudar
 */
@Composable
fun RadioButtonExample() {
    val options = remember { listOf("Início", "Trabalho", "Outro") }
    var selected by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .semantics { contentDescription = "Grupo de opções para endereço de entrega" },
    ) {
        Text(
            "Endereço de entrega",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .semantics { contentDescription = "Título: endereço de entrega" },
        )
        options.forEachIndexed { index, label ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = index == selected,
                        onClick = { selected = index },
                        role = Role.RadioButton,
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription =
                            "$label. Opção ${index + 1} de ${options.size}. ${if (index == selected) "Selecionada." else "Não selecionada."}"
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = index == selected,
                    onClick = null,
                    modifier = Modifier.clearAndSetSemantics { },
                )
                Text(label, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}

@Preview(showBackground = true, name = "Radio")
@Composable
private fun RadioButtonExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        RadioButtonExample()
    }
}
