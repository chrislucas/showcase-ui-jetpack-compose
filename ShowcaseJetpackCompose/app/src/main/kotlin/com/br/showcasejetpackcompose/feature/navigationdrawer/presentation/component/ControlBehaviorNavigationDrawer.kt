package com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

/*
    https://developer.android.com/develop/ui/compose/components/drawer#control
 */

@Composable
fun ModalDrawerControlBehavior() {
    val drawerState = rememberDrawerState(DrawerValue.Open)
    val scope = rememberCoroutineScope()

    val menu: @Composable ColumnScope.() -> Unit = {
        Spacer(Modifier.height(12.dp))
        Text("Drawer Title", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
        HorizontalDivider()
    }

    val screen: @Composable () -> Unit = {
        Scaffold(floatingActionButton = {
            ExtendedFloatingActionButton(
                text = {
                    Text(text = if (drawerState.isClosed) "Open Drawer" else "Close Drawer")
                },
                icon = {
                    Icon(
                        imageVector = if (drawerState.isClosed) Icons.Default.Menu else Icons.Default.Close,
                        contentDescription = if (drawerState.isClosed) "Open Drawer" else "Close Drawer"
                    )
                },
                onClick = {
                    scope.launch {
                        drawerState.apply {
                            if (isClosed) open() else close()
                        }
                    }
                }
            )
        }) { contentPadding ->
            Column(modifier = Modifier.padding(contentPadding)) {
            }
        }
    }

    ModalNavigationDrawerSlot(
        drawerState = drawerState,
        menu = menu,
        screen = screen
    )
}

@Preview(showBackground = true)
@Composable
fun ModalDrawerControlBehaviorPreview() {
    ShowcaseJetpackComposeTheme {
        ModalDrawerControlBehavior()
    }
}
