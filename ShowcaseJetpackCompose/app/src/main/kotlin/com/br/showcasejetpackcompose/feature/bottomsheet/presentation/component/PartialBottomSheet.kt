package com.br.showcasejetpackcompose.feature.bottomsheet.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LegendToggle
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

/*
    https://developer.android.com/develop/ui/compose/components/bottom-sheets-partial

    - mostrar parcialmente uma bottom sheet e deixar para o usuário
    fazê-la full screen ou fechá-la.

    - Key Points
        - sheetState é uma instancia de SheetState com o parâmetro skipPartiallyExpanded
        definido como false. Entretanto olhando o código da função rememberModalBottomSheetState,
        o valor padrão de skipPartiallyExpanded é false, então não é necessário
        passar esse parâmetro.

        - ModalBottomSheet leva o modifier.fillMaxHeight para tomar a tela toda (fullscreen),
        quando o usuário expandir a bottom sheet com o arrastar do componente.

            - sem esse modifier o bottom sheet nao toma a tela toda.

        - rememberModalBottomSheetState
            - Não existe um componente Partial Bottom Sheet. Para mostrar uma Bottom Sheet parcialmente
            usamos o ModalBottomSheet com alguns parâmetros para atingir esse objetivo.

            - skipPartiallyExpanded = true
                - Por padrao, o parametro skipPartiallyExpanded é false no método
                rememberModalBottomSheetState, mas quando passamos true
                o Resultado é que a Bottom sheet é expandido
                totalmente na tela SE estiver com o Modifier.fillMaxHeight()

                - então a combinação skipPartiallyExpanded = true + Modifier.fillMaxHeight(),
                expande a bottom sheet de uma vez, mas o usuário ainda tem o controle
                para movimenta-la

             - skipPartiallyExpanded = false
                - A bottom sheet abre parcialmente, e se tiver mais conteúdo é necessário
                o uso do Modifier para ocupar a tela toda. O usuário mantém o controle de
                expansão ao arrastar a bottom sheet.


 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartialBottomSheetComponent() {
    /*
        Para mostrar uma Bottom Sheet Parcial passamos uma instancia de SheetState para
        ModalBottomSheet com skipPartiallyExpanded como false
     */

    var showBottomSheet by remember { mutableStateOf(false) }

    var skipPartiallyExpandedState by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = skipPartiallyExpandedState
    )
    val scope = rememberCoroutineScope()

    Scaffold(
        floatingActionButton = {
            Column {
                val toggleSkipPartiallyExpandedContent = if (skipPartiallyExpandedState) {
                    "skipPartiallyExpandedState = true"
                } else {
                    "skipPartiallyExpandedState = false"
                }

                val paddingBottom = Modifier.padding(bottom = 8.dp)

                ExtendedFloatingActionButton(
                    text = { Text(toggleSkipPartiallyExpandedContent) },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.LegendToggle,
                            contentDescription = "Toggle"
                        )
                    },
                    onClick = {
                        skipPartiallyExpandedState = !skipPartiallyExpandedState
                    },
                    modifier = paddingBottom.align(Alignment.End)
                )

                ExtendedFloatingActionButton(
                    text = { Text("Show Bottom Sheet") },
                    icon = {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
                    },
                    onClick = { showBottomSheet = true },
                    modifier = paddingBottom.align(Alignment.End)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { contentPadding ->
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(contentPadding),
                sheetState = sheetState,
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .fillMaxWidth(),
                        text = "This is a partial bottom sheet",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .fillMaxWidth(),
                        text = "You can swipe up to expand it or swipe down to dismiss it.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            scope.launch {
                                sheetState.hide()
                            }.invokeOnCompletion {
                                if (!sheetState.isVisible) {
                                    showBottomSheet = false
                                }
                            }
                        },
                        shape = RectangleShape
                    ) {
                        Text("Hide Bottom Sheet")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PartialBottomSheetComponentPreview() {
    ShowcaseJetpackComposeTheme {
        PartialBottomSheetComponent()
    }
}
