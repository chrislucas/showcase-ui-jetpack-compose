package com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.QuestionMark
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

@Composable
fun ModalNavigationDrawerSlot(
    drawerState: DrawerState = rememberDrawerState(DrawerValue.Closed),
    menu: @Composable ColumnScope.() -> Unit,
    screen: @Composable () -> Unit,
    gesturesEnabled: Boolean = false
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(content = menu)
        },
        gesturesEnabled = gesturesEnabled
    ) {
        screen()
    }
}

@Preview(showBackground = true)
@Composable
fun ModalNavigationDrawerSlotPreview() {
    ShowcaseJetpackComposeTheme {
        Surface {
            ModalNavigationDrawerSlot(
                drawerState = rememberDrawerState(DrawerValue.Open),
                menu = {
                    Text(text = "Drawer Title", modifier = Modifier.padding(16.dp))
                    HorizontalDivider()
                    NavigationDrawerItem(
                        label = { Text(text = "Item 1") },
                        selected = true,
                        onClick = { },
                        shape = RectangleShape

                    )
                    NavigationDrawerItem(
                        label = { Text(text = "Item 2") },
                        selected = false,
                        onClick = { }
                    )
                },
                screen = {
                    Text(text = "Screen Content", modifier = Modifier.padding(16.dp))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun ModalDrawerSlotGroupNavNavigationDrawerPreview() {
    ShowcaseJetpackComposeTheme {
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val coroutineScope = rememberCoroutineScope()

        val onClickToolbar = {
            coroutineScope.launch {
                drawerState.apply {
                    if (isClosed) open() else close()
                }
            }
        }

        Surface {
            ModalNavigationDrawerSlot(
                drawerState = drawerState,
                menu = {
                    /*
                        Create groups within a navigation drawer
                        https://developer.android.com/develop/ui/compose/components/drawer#create-groups
                     */
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .verticalScroll(rememberScrollState())

                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Drawer Title",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.titleLarge
                        )
                        HorizontalDivider()

                        Text(
                            "Section 1",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        NavigationDrawerItem(
                            label = { Text(text = "Item 1") },
                            selected = false,
                            onClick = { },
                            shape = RectangleShape
                        )
                        NavigationDrawerItem(
                            label = { Text(text = "Item 2") },
                            selected = false,
                            onClick = { }
                        )

                        NavigationDrawerItem(
                            label = { Text(text = "Item 3") },
                            selected = true,
                            onClick = { },
                            shape = RectangleShape
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            "Section 2",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        NavigationDrawerItem(
                            label = { Text(text = "Settings") },
                            selected = false,
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings"
                                )
                            },
                            badge = {
                                Text(text = "1")
                            },
                            onClick = { },
                            shape = RectangleShape
                        )
                        NavigationDrawerItem(
                            label = { Text(text = "FAQ") },
                            selected = false,
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.QuestionMark,
                                    contentDescription = "FAQ"
                                )
                            },
                            onClick = { }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                },
                screen = {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = { Text("Screen Content") },
                                navigationIcon = {
                                    IconButton(onClick = { onClickToolbar() }) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Menu"
                                        )
                                    }
                                },
                                modifier = Modifier.clickable {
                                    onClickToolbar()
                                }
                            )
                        }
                    ) { innerPadding ->
                        /*
                            Screen
                         */
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Text(
                                text = "Screen Content",
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                },
                gesturesEnabled = true
            )
        }
    }
}
