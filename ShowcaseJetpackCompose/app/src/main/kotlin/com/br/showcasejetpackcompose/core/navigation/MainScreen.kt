package com.br.showcasejetpackcompose.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Input
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.br.showcasejetpackcompose.core.datastore.SettingsStore
import com.br.showcasejetpackcompose.core.navigation.Destination
import com.br.showcasejetpackcompose.feature.home.presentation.screen.*
import com.br.showcasejetpackcompose.feature.settings.presentation.screen.*
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.designsystem.ThemeOptions
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    settingsStore: SettingsStore = SettingsStore(LocalContext.current)
) {
    val isDarkMode by settingsStore.isDarkMode.collectAsState(initial = null)
    val selectedColorIndex by settingsStore.themeColorIndex.collectAsState(initial = 0)

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(Destination.Components as NavKey)
    val currentKey = backStack.lastOrNull() as? Destination

    ShowcaseJetpackComposeTheme(
        darkTheme = isDarkMode ?: androidx.compose.foundation.isSystemInDarkTheme(),
        baseColor = ThemeOptions.getOrNull(selectedColorIndex)?.primary
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(
                        text = "Showcase Compose",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.padding(8.dp))
                    DrawerItem(
                        label = "Components",
                        icon = Icons.Rounded.Widgets,
                        selected = currentKey == Destination.Components,
                        onClick = {
                            backStack.clear()
                            backStack.add(Destination.Components)
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerItem(
                        label = "Foundation Layout",
                        icon = Icons.Rounded.Layers,
                        selected = currentKey == Destination.FoundationLayout,
                        onClick = {
                            backStack.clear()
                            backStack.add(Destination.FoundationLayout)
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerItem(
                        label = "Layout App",
                        icon = Icons.Rounded.Category,
                        selected = currentKey == Destination.LayoutApp,
                        onClick = {
                            backStack.clear()
                            backStack.add(Destination.LayoutApp)
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerItem(
                        label = "Touch and Input",
                        icon = Icons.AutoMirrored.Rounded.Input,
                        selected = currentKey == Destination.TouchAndInput,
                        onClick = {
                            backStack.clear()
                            backStack.add(Destination.TouchAndInput)
                            scope.launch { drawerState.close() }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    DrawerItem(
                        label = "Settings",
                        icon = Icons.Rounded.Settings,
                        selected = currentKey == Destination.Settings,
                        onClick = {
                            backStack.clear()
                            backStack.add(Destination.Settings)
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            }
        ) {
            Scaffold(
                modifier = Modifier.testTag("MainScaffold"),
                topBar = {
                    TopAppBar(
                        modifier = Modifier.testTag("TopAppBar"),
                        title = {
                            Text(
                                text = when (currentKey) {
                                    Destination.Components -> "Components"
                                    Destination.FoundationLayout -> "Foundation Layout"
                                    Destination.LayoutApp -> "Layout App"
                                    Destination.TouchAndInput -> "Touch and Input"
                                    Destination.Settings -> "Settings"
                                    else -> "Showcase"
                                }
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                        entryProvider = entryProvider {
                            entry<Destination.Components> { ComponentsScreen() }
                            entry<Destination.FoundationLayout> { FoundationLayoutScreen() }
                            entry<Destination.LayoutApp> { LayoutAppScreen() }
                            entry<Destination.TouchAndInput> { TouchAndInputScreen() }
                            entry<Destination.Settings> {
                                SettingsScreen(
                                    isDarkMode = isDarkMode,
                                    onDarkModeChange = { scope.launch { settingsStore.setDarkMode(it) } },
                                    selectedColorIndex = selectedColorIndex,
                                    onColorIndexChange = { scope.launch { settingsStore.setThemeColor(it) } }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(text = label) },
        icon = { Icon(icon, contentDescription = null) },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
    )
}

@Preview(showBackground = true, name = "Drawer item selecionado")
@Composable
private fun DrawerItemSelectedPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        DrawerItem(
            label = "Foundation Layout",
            icon = Icons.Rounded.Layers,
            selected = true,
            onClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Drawer item não seleccionado")
@Composable
private fun DrawerItemUnselectedPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        DrawerItem(
            label = "Components",
            icon = Icons.Rounded.Widgets,
            selected = false,
            onClick = {},
        )
    }
}
