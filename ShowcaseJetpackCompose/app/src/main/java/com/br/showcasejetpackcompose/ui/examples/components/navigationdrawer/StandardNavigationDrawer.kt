package com.br.showcasejetpackcompose.ui.examples.components.navigationdrawer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.ui.examples.google.snippets.ui.theme.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

/*
    https://share.google/aimode/7u4UpOYeECSCZGRmt

    Existe 2 tipos de Navigation Drawer: Standard e Modal,
    qual a diferença de ambos do ponto de vista visual ?

    - Sim e a principal diferença visual está em como eles interagem com o conteúdo
    principal da tela.

        - Modal Navigation Drawer.
            - Projetado para focar a atenção do usuário nas opcoes do menu, escondendo
            temporariamente o restante da tela
            - Efeito de sobreposicao
            - Fundo Escurecido (Scrim)
            - Bloqueio de Tela: O Conteúdo principal fica borrado e inacessivel visualmente
            ate que o menu seja fechado.
         - Standard Navigation Drawer.
            - Feito para navegação continua e visualização simultânea de dados em telas maiores.
            - Exibicao lado a lado
            - Sem camada Escura
            - Estrutura fixa: Ele geralmente empurra o conteúdo principal para o lado ou
            ocupa um espaço fixo na lateral esquerda
            - Acesso Simultâneo

 */

@Composable
fun PermanentNavigationDrawerSlot(
    modifier: Modifier = Modifier,
    menu: @Composable ColumnScope.() -> Unit,
    screen: @Composable () -> Unit
) {
    /*
        implemente o código de implementação do Standard Drawer no Compose.

        - O Standard Navigation Drawer é implementado atravoes do componente
        PermanentNavigationDrawer ou DismissibleNavigationDrawer.

        - Para telas grandes (tablets ou desktops), o PermanentNavigationDrawer é o
        padrao idela, pois ele mantem o menu fixo na lateral esquerda lado a lado
        com o conteúdo, sem escondê-lo.


     */

    PermanentNavigationDrawer(
        modifier = modifier,
        drawerContent = {
            PermanentDrawerSheet(content = menu)
        }
    ) {
        screen()
    }
}

@Preview(showBackground = true)
@Composable
fun PermanentNavigationDrawerSlotPreview() {
    var selectedItemIndex by remember { mutableIntStateOf(0) }
    val menuItems = listOf(
        "Screen 1" to Icons.Default.Home,
        "Screen 2" to Icons.Default.Settings
    )

    val menu: @Composable ColumnScope.() -> Unit = {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Drawer Title",
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
        )
        menuItems.forEachIndexed { index, (item, icon) ->
            NavigationDrawerItem(
                label = { Text(item) },
                icon = { Icon(icon, contentDescription = null) },
                selected = selectedItemIndex == index,
                onClick = { selectedItemIndex = index },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }

    ShowcaseJetpackComposeTheme {
        PermanentNavigationDrawerSlot(
            modifier = Modifier.fillMaxSize(),
            menu = menu
        ) {
            Scaffold { paddingValues ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    val content = when (selectedItemIndex) {
                        0 -> "Screen 1"
                        else -> "Screen 2"
                    }

                    Text(text = content, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun DismissibleNavigationDrawerSlot(
    modifier: Modifier = Modifier,
    drawerState: DrawerState = rememberDrawerState(DrawerValue.Closed),
    menu: @Composable ColumnScope.() -> Unit,
    gesturesEnabled: Boolean = false,
    screen: @Composable () -> Unit,
) {
    DismissibleNavigationDrawer(
        drawerState = drawerState,
        modifier = modifier,
        gesturesEnabled = gesturesEnabled,
        drawerContent = {
            DismissibleDrawerSheet(content = menu)
        }
    ) {
        screen()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun DismissibleNavigationDrawerSlotPreview() {
    var selectedItemIndex by remember { mutableIntStateOf(0) }

    val menuItems = listOf(
        "Screen 1" to Icons.Default.Home,
        "Screen 2" to Icons.Default.Settings
    )

    val menu: @Composable ColumnScope.() -> Unit = {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Drawer Title",
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
        )

        menuItems.forEachIndexed { index, (item, icon) ->
            NavigationDrawerItem(
                label = { Text(item) },
                icon = { Icon(icon, contentDescription = null) },
                selected = selectedItemIndex == index,
                onClick = { selectedItemIndex = index },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    /**
     * @see com.br.showcasejetpackcompose.ui.examples.components.navigationdrawer.ModalDrawerSlotGroupNavNavigationDrawerPreview
     */
    val onClickToolbar = {
        scope.launch {
            drawerState.apply {
                if (isClosed) open() else close()
            }
        }
    }
    val screen: @Composable () -> Unit = {
        Scaffold(topBar = {
            TopAppBar(
                title = { Text("Screen Content") },
                navigationIcon = {
                    IconButton(onClick = { onClickToolbar() }) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().clickable {
                    onClickToolbar()
                }
            )
        }) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                val content = when (selectedItemIndex) {
                    0 -> "Screen 1"
                    else -> "Screen 2"
                }

                Text(text = content, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    ShowcaseJetpackComposeTheme {
        DismissibleNavigationDrawerSlot(
            modifier = Modifier.fillMaxSize(),
            drawerState = drawerState,
            menu = menu,
            screen = screen,
            gesturesEnabled = true
        )
    }
}
