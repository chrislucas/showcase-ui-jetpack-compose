package com.br.showcasejetpackcompose.ui.examples.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenusExample() {
    var expandedDropdown by remember { mutableStateOf(false) }
    var exposedExpanded by remember { mutableStateOf(false) }
    val options = remember { listOf("Abrir", "Duplicar", "Apagar") }
    val optionsAcc = remember { listOf("Opção um", "Opção dois", "Opção três") }
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        TextButton(
            onClick = { expandedDropdown = true },
            modifier = Modifier.semantics {
                contentDescription =
                    if (expandedDropdown) {
                        "Menu suspenso aberto."
                    } else {
                        "Abrir menu com opções rápidas"
                    }
            },
        ) {
            Text("DropdownMenu")
        }

        DropdownMenu(
            expanded = expandedDropdown,
            onDismissRequest = { expandedDropdown = false },
            modifier = Modifier.semantics {
                contentDescription = "Lista de opções do menu rápido"
            },
        ) {
            options.forEachIndexed { i, label ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        expandedDropdown = false
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "$label. Item ${i + 1} de ${options.size}."
                    },
                )
            }
        }

        ExposedDropdownMenuBox(
            expanded = exposedExpanded,
            onExpandedChange = { exposedExpanded = it },
            modifier = Modifier
                .padding(top = 8.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription =
                        "Seleção atual: ${optionsAcc[selectedIndex]}. Abra para alterar usando a árvore de combinação."
                },
        ) {
            OutlinedTextField(
                value = optionsAcc[selectedIndex],
                onValueChange = {},
                readOnly = true,
                label = { Text("Seleção Material") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = exposedExpanded)
                },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .widthIn(max = 320.dp),
            )
            ExposedDropdownMenu(
                expanded = exposedExpanded,
                onDismissRequest = { exposedExpanded = false },
                modifier = Modifier.semantics {
                    contentDescription = "Lista de opções combinadas para seleção"
                },
            ) {
                optionsAcc.forEachIndexed { index, text ->
                    DropdownMenuItem(
                        text = { Text(text) },
                        onClick = {
                            selectedIndex = index
                            exposedExpanded = false
                        },
                        modifier = Modifier.semantics {
                            contentDescription = "$text. ${if (selectedIndex == index) "Seleccionado." else ""}"
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Menus")
@Composable
private fun MenusExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        MenusExample()
    }
}
