package com.br.showcasejetpackcompose.feature.settings.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.designsystem.ThemeOptions

@Composable
fun SettingsScreen(
    isDarkMode: Boolean?,
    onDarkModeChange: (Boolean?) -> Unit,
    selectedColorIndex: Int,
    onColorIndexChange: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Appearance", style = MaterialTheme.typography.titleMedium)
        }

        item {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeModeChip(
                            label = "System",
                            selected = isDarkMode == null,
                            onClick = { onDarkModeChange(null) }
                        )
                        ThemeModeChip(
                            label = "Light",
                            selected = isDarkMode == false,
                            onClick = { onDarkModeChange(false) }
                        )
                        ThemeModeChip(
                            label = "Dark",
                            selected = isDarkMode == true,
                            onClick = { onDarkModeChange(true) }
                        )
                    }
                }
            }
        }

        item {
            Text(text = "Theme Color", style = MaterialTheme.typography.titleMedium)
        }

        itemsIndexed(ThemeOptions) { index, option ->
            ListItem(
                headlineContent = { Text(option.name) },
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(option.primary)
                    )
                },
                trailingContent = {
                    if (index == selectedColorIndex) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                },
                modifier = Modifier.clickable { onColorIndexChange(index) }
            )
        }
    }
}

@Composable
fun ThemeModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) }
    )
}

@Preview(showBackground = true, name = "Theme chip selecionado")
@Composable
private fun ThemeModeChipSelectedPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ThemeModeChip(label = "Dark", selected = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "Theme chip não selecionado")
@Composable
private fun ThemeModeChipUnselectedPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ThemeModeChip(label = "Light", selected = false, onClick = {})
    }
}

@Preview(showBackground = true, heightDp = 520, widthDp = 380, name = "Settings modo sistema")
@Composable
private fun SettingsScreenSystemPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(Modifier.height(520.dp)) {
            SettingsScreen(
                isDarkMode = null,
                onDarkModeChange = {},
                selectedColorIndex = 0,
                onColorIndexChange = {},
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 520, widthDp = 380, name = "Settings modo claro + tema 2")
@Composable
private fun SettingsScreenLightPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(Modifier.height(520.dp)) {
            SettingsScreen(
                isDarkMode = false,
                onDarkModeChange = {},
                selectedColorIndex = 1,
                onColorIndexChange = {},
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 520, widthDp = 380, name = "Settings modo escuro")
@Composable
private fun SettingsScreenDarkPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false, darkTheme = true) {
        Box(Modifier.height(520.dp)) {
            SettingsScreen(
                isDarkMode = true,
                onDarkModeChange = {},
                selectedColorIndex = ThemeOptions.lastIndex,
                onColorIndexChange = {},
            )
        }
    }
}
