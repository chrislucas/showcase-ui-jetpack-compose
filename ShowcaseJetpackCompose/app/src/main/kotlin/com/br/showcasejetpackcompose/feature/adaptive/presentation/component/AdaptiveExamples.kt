package com.br.showcasejetpackcompose.feature.adaptive.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AdaptiveExample() {
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp).background(MaterialTheme.colorScheme.primaryContainer),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("List Pane", style = MaterialTheme.typography.headlineSmall)
                Button(onClick = { scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, 1) } }) {
                    Text("Go to Detail")
                }
            }
        },
        detailPane = {
            val content = navigator.currentDestination?.contentKey
            Column(
                modifier = Modifier.fillMaxSize().padding(
                    16.dp
                ).background(MaterialTheme.colorScheme.secondaryContainer),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Detail Pane: $content", style = MaterialTheme.typography.headlineSmall)
                Button(onClick = { scope.launch { navigator.navigateBack() } }) {
                    Text("Go Back")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Preview(showBackground = true, name = "Adaptive list/detail")
@Composable
private fun AdaptiveExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(460.dp),
        ) {
            AdaptiveExample()
        }
    }
}
