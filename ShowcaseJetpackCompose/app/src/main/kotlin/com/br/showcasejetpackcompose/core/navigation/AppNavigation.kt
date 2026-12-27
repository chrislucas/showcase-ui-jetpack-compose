package com.br.showcasejetpackcompose.core.navigation

import android.content.Intent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.br.showcasejetpackcompose.CustomApplication
import com.br.showcasejetpackcompose.core.datastore.SettingsStore
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.designsystem.ThemeOptions
import com.br.showcasejetpackcompose.feature.home.presentation.screen.CategoryScreen
import com.br.showcasejetpackcompose.feature.home.presentation.screen.HomeScreen
import com.br.showcasejetpackcompose.feature.home.presentation.screen.TopicScreen
import com.br.showcasejetpackcompose.feature.settings.presentation.screen.SettingsScreen
import kotlinx.coroutines.launch

const val APP_TITLE = "Showcase Compose"

/**
 * Raiz do app: tema + barra superior + [NavDisplay].
 *
 * Home (categorias) → [CategoryDestination] (tópicos) → [TopicDestination] (galeria de exemplos)
 * → [ActivityDestination] (exemplos que são uma Activity).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    settingsStore: SettingsStore = rememberSettingsStore(),
) {
    val isDarkMode by settingsStore.isDarkMode.collectAsState(initial = null)
    val selectedColorIndex by settingsStore.themeColorIndex.collectAsState(initial = 0)

    val scope = rememberCoroutineScope()
    // O back stack é só uma lista observável de chaves.
    val backStack = rememberNavBackStack(HomeDestination)
    val currentKey = backStack.lastOrNull()
    val back: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }

    ShowcaseJetpackComposeTheme(
        darkTheme = isDarkMode ?: isSystemInDarkTheme(),
        baseColor = ThemeOptions.getOrNull(selectedColorIndex)?.primary,
    ) {
        Scaffold(
            modifier = Modifier.testTag("MainScaffold"),
            topBar = {
                TopAppBar(
                    modifier = Modifier.testTag("TopAppBar"),
                    title = { Text(text = titleOf(currentKey)) },
                    navigationIcon = {
                        if (backStack.size > 1) {
                            IconButton(onClick = back) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar")
                            }
                        }
                    },
                    actions = {
                        if (currentKey != SettingsDestination) {
                            IconButton(onClick = { backStack.add(SettingsDestination) }) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                NavDisplay(
                    backStack = backStack,
                    onBack = back,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entry<HomeDestination> {
                            HomeScreen(
                                categories = catalog,
                                onCategoryClick = { backStack.add(CategoryDestination(it.id)) },
                            )
                        }
                        entry<CategoryDestination> { key ->
                            findCategory(key.categoryId)?.let { category ->
                                CategoryScreen(
                                    category = category,
                                    onTopicClick = { backStack.add(TopicDestination(it.id)) },
                                )
                            }
                        }
                        entry<TopicDestination> { key ->
                            findTopic(key.topicId)?.let { topic ->
                                TopicScreen(
                                    topic = topic,
                                    onActivityClick = {
                                        backStack.add(ActivityDestination(it.activity.java.name))
                                    },
                                )
                            }
                        }
                        entry<ActivityDestination> { key ->
                            val context = LocalContext.current
                            LaunchedEffect(key) {
                                context.startActivity(Intent().setClassName(context, key.className))
                                backStack.remove(key)
                            }
                        }
                        entry<SettingsDestination> {
                            SettingsScreen(
                                isDarkMode = isDarkMode,
                                onDarkModeChange = { scope.launch { settingsStore.setDarkMode(it) } },
                                selectedColorIndex = selectedColorIndex,
                                onColorIndexChange = { scope.launch { settingsStore.setThemeColor(it) } },
                            )
                        }
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AppNavigationPreview() {
    ShowcaseJetpackComposeTheme {
        AppNavigation()
    }
}

private fun titleOf(key: NavKey?): String = when (key) {
    is CategoryDestination -> findCategory(key.categoryId)?.title
    is TopicDestination -> findTopic(key.topicId)?.title
    SettingsDestination -> "Settings"
    else -> null
} ?: APP_TITLE

/** O container vive no Application; em testes (Application simples) cai num store avulso. */
@Composable
private fun rememberSettingsStore(): SettingsStore {
    val appContext = LocalContext.current.applicationContext
    return remember(appContext) {
        (appContext as? CustomApplication)?.container?.settingsStore ?: SettingsStore(appContext)
    }
}
