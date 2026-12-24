package com.br.showcasejetpackcompose.feature.bottomsheet.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

/*
    https://developer.android.com/develop/ui/compose/components/bottom-sheets
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheetComponent() {
    /*
        Para controlar a expansao e colapso da BottomSheet, use instancia SheetState.

        - SheetState prove acesso as funcoes show e hide, bem como propriedades relacionadas
        ao sheet state.

        - Os métodos show e hide sao suspend functions, que requerem uma CoroutineScope.
            - Para isso use rememberCoroutineScope. Podemos chamar os metodos em resposta de um
            evento ocorrido na UI.

            - Temos que garatir a remocao da ModalBottomSheet da composicao ao ocultar
            a BottomSheet

     */
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Show Bottom Sheet") },
                icon = {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
                },
                onClick = { showBottomSheet = true }
            )
        },
        floatingActionButtonPosition = FabPosition.End
    ) { contentPadding ->

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                modifier = Modifier.padding(contentPadding)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        text = "This is a modal bottom sheet. Swipe down to dismiss.",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        text = "You can also use the button below to hide the bottom sheet.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Button(onClick = {
                        scope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                showBottomSheet = false
                            }
                        }
                    }) {
                        Text("Hide Bottom Sheet")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ModalBottomSheetComponentPreview() {
    ShowcaseJetpackComposeTheme {
        ModalBottomSheetComponent()
    }
}
