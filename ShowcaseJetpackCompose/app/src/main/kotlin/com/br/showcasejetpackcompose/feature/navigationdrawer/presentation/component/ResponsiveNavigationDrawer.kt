package com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.ui.preview.DevicePreview
import com.br.showcasejetpackcompose.core.ui.preview.UiModePreview
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.ModalNavigationDrawerSlot
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component.PermanentNavigationDrawerSlot
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

/*
    https://share.google/aimode/6UJDNIi73ZLrnh3UK
    Tornar esse layout responsivo (virar Modal no celular e Standard no Tablet).

    - Para criar um layout responsivo que alterna automaticamente entre Modal e Standard utilizamos
    o componente WindowWidthSizeClass da bibiloteca material3-window-size-class
 */

@Composable
fun ResponsiveApp(windowWidthSizeClass: WindowWidthSizeClass) {
    /*
        O WindowWidthSizeClass é um componente que nos permite determinar o tamanho da tela do dispositivo
        e, com base nisso, podemos decidir qual layout utilizar (Modal ou Standard).
        WindowWidthSizeClass.Compact = Celular
        WindowWidthSizeClass.Medium = Dobraveis/Tablet pequenos
        WindowWidthSizeClass.Expanded = Desktop/Tablet grandes
     */

    val shouldUseStandardDrawer = windowWidthSizeClass == WindowWidthSizeClass.Expanded
    var selectedIndex by remember { mutableIntStateOf(0) }

    val menuItems = listOf(
        "Screen 1" to Icons.Default.Home,
        "Screen 2" to Icons.Default.Settings
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val menuContent: @Composable ColumnScope.() -> Unit = {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Responsive Drawer Menu",
            modifier = Modifier
                .padding(horizontal = 28.dp, vertical = 16.dp)
                .clickable {
                    if (drawerState.isClosed) {
                        coroutineScope.launch {
                            drawerState.open()
                        }
                    }
                },
        )

        menuItems.forEachIndexed { index, (item, icon) ->
            NavigationDrawerItem(
                label = { Text(item) },
                icon = { Icon(icon, contentDescription = null) },
                selected = selectedIndex == index,
                onClick = { selectedIndex = index },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }

    if (shouldUseStandardDrawer) {
        PermanentNavigationDrawerSlot(
            modifier = Modifier,
            menu = menuContent,
        ) {
            ScreenContent(
                selectedIndexItem = selectedIndex,
                showMenuButton = true
            )
        }
    } else {
        ModalNavigationDrawerSlot(
            drawerState = drawerState,
            menu = menuContent,
            screen = {
                ScreenContent(
                    selectedIndexItem = selectedIndex,
                    showMenuButton = false,
                    onClickMenuButton = {
                        coroutineScope.launch {
                            if (drawerState.isClosed) {
                                drawerState.open()
                            } else {
                                drawerState.close()
                            }
                        }
                    }
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenContent(
    selectedIndexItem: Int,
    showMenuButton: Boolean,
    onClickMenuButton: () -> Unit = {},
) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Screen Content") },
            navigationIcon = {
                if (showMenuButton) {
                    IconButton(onClick = onClickMenuButton) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            modifier = Modifier.clickable { onClickMenuButton() }
                        )
                    }
                }
            }
        )
    }) { paddingValues ->
        val selectedContent = when (selectedIndexItem) {
            0 -> "Content for Screen 1"
            1 -> "Content for Screen 2"
            else -> "Unknown Screen"
        }

        Text(
            text = selectedContent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
internal fun ScreenContentPreview() {
    ShowcaseJetpackComposeTheme {
        ScreenContent(
            selectedIndexItem = 0,
            showMenuButton = true
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
internal fun ResponsiveAppCompactPreview() {
    ShowcaseJetpackComposeTheme {
        ResponsiveApp(windowWidthSizeClass = WindowWidthSizeClass.Compact)
    }
}

@Preview(showBackground = true, widthDp = 1000, heightDp = 800)
@Composable
internal fun ResponsiveAppExpandedPreview() {
    ShowcaseJetpackComposeTheme {
        ResponsiveApp(windowWidthSizeClass = WindowWidthSizeClass.Expanded)
    }
}

@DevicePreview
@UiModePreview
@Composable
internal fun ResponsiveAppPreview() {
    ShowcaseJetpackComposeTheme {
        ResponsiveApp(windowWidthSizeClass = WindowWidthSizeClass.Expanded)
    }
}
