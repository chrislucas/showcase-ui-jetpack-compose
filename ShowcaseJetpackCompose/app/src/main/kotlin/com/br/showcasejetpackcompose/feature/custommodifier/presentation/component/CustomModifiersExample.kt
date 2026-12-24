package com.br.showcasejetpackcompose.feature.custommodifier.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.debugInspectorInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme
import com.br.showcasejetpackcompose.core.designsystem.ThemeOptions

fun Modifier.emphasisedPane(
    onClickLabel: String,
    accent: Color = Color.Unspecified,
    onClick: () -> Unit,
): Modifier = composed(
    inspectorInfo = debugInspectorInfo {
        name = "emphasisedPane"
        properties["accent"] = accent
    },
) {
    val interaction = remember { MutableInteractionSource() }
    val ripple = ripple(color = accent.takeUnless { it == Color.Unspecified } ?: MaterialTheme.colorScheme.primary)
    val paneColor = accent.takeUnless { it == Color.Unspecified }
        ?: MaterialTheme.colorScheme.secondaryContainer
    this
        .clip(MaterialTheme.shapes.medium)
        .background(color = paneColor.copy(alpha = 0.45f))
        .padding(12.dp)
        .semantics(mergeDescendants = true) {
            contentDescription = onClickLabel
            role = Role.Button
        }
        .clip(MaterialTheme.shapes.medium)
        .clickable(
            interactionSource = interaction,
            indication = ripple,
            onClickLabel = onClickLabel,
            onClick = onClick,
            role = Role.Button,
        )
}

@Composable
fun CustomModifiersExample() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .emphasisedPane(onClickLabel = "Tocar demonstra modificadores encadeados com composed") {},
        ) {
            Text(
                "Modificador `emphasisedPane` combinado com `composed` + ripple Material 3.",
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Use `composed { … }` para capturar `MaterialTheme` e interações apenas quando reusar comportamento novo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, name = "Custom modifiers sample")
@Composable
private fun CustomModifiersExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        CustomModifiersExample()
    }
}

@Preview(showBackground = true, name = "emphasisedPane accent esmeralda")
@Composable
private fun EmphasisedPaneAccentPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .emphasisedPane(
                    onClickLabel = "Pré-visualização modificador ace cor personalizada.",
                    accent = Color(0xFF006B5B),
                    onClick = {},
                ),
        ) {
            Text(
                "Demo `emphasisedPane` + accent não predefinido.",
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Preview(showBackground = true, name = "emphasisedPane cor tema")
@Composable
private fun EmphasisedPanePrimaryPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false, baseColor = ThemeOptions.first().primary) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .emphasisedPane(
                    onClickLabel = "Pré-visualização modificador usando cor principal do tema.",
                    accent = Color.Unspecified,
                    onClick = {},
                ),
        ) {
            Text("Demo `accent` Unspecified herdando tema.", color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}
