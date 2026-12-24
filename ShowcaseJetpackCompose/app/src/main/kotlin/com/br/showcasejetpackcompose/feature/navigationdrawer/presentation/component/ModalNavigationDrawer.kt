package com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/*
    https://developer.android.com/develop/ui/compose/components/drawer

    - O componente Navigation Drawer é um menu slide-in que permite o usuario navegar por
    várias seções do app.

    - Casos de uso para implementar Navigation Drawer:
        - organizacao do conteúdo: Permitir que o usuario troque ebtre diferentes
        categorias.

        - Gerenciamento de conta: Prover links para secao de settings, profile.

    - Ha 2 tipos de Navigation Drawer:
        - Standard: Compartilha o espaco na tela com outro conteúdo
        - Modal: Aparece sobre o topo de outro conteúdo dentro da tela
 */

@Composable
fun ModalDrawerDemoComponent(
    drawerState: DrawerState = rememberDrawerState(DrawerValue.Closed),
    menu: @Composable ColumnScope.() -> Unit,
    screen: @Composable () -> Unit
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(content = menu)
        }
    ) {
        screen()
    }
}

@Composable
fun NavDrawerSample() {
    /*
        https://share.google/aimode/LRSmtsomIIRvy065r
     */
}

@Preview(showBackground = true)
@Composable
fun ModalDrawerDemoComponentPreview() {
    ShowcaseJetpackComposeTheme {
        Surface {
            ModalDrawerDemoComponent(
                drawerState = rememberDrawerState(DrawerValue.Open),
                menu = {
                    Text("Drawer title", modifier = Modifier.padding(16.dp))
                    HorizontalDivider()
                    NavigationDrawerItem(
                        label = {
                            Text("Drawer Item#1", modifier = Modifier.padding(16.dp))
                        },
                        selected = true,
                        onClick = {},
                        /**
                         * Aqui podemos usar como shape qualquer objeto que implemente Shape
                         * @see androidx.compose.ui.graphics.Shape
                         */
                        shape = CutCornerShape(1.dp) // RectangleShape
                    )
                    HorizontalDivider()
                    NavigationDrawerItem(
                        label = {
                            Text("Drawer Item#2", modifier = Modifier.padding(16.dp))
                        },
                        selected = false,
                        onClick = {}
                    )
                }
            ) {
                Text("Content Screen", modifier = Modifier.padding(16.dp))
            }
        }
    }
}
