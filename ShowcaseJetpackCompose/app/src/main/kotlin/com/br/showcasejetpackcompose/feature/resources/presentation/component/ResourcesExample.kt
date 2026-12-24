package com.br.showcasejetpackcompose.feature.resources.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.R
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun ResourcesExample() {
    val context = LocalContext.current
    val title = stringResource(R.string.showcase_resource_title)
    val horizontalPad = dimensionResource(R.dimen.showcase_resource_padding)
    val count = 3
    val pluralLabel = pluralStringResource(R.plurals.showcase_items_count, count, count)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics {
                contentDescription = "Texto a partir de stringResource: $title"
            },
        )
        Text(
            text = pluralLabel,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics {
                contentDescription = pluralLabel
            },
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = horizontalPad.coerceAtMost(24.dp)),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(R.string.cd_launcher_placeholder_icon),
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
        Text(
            text = "${context.packageName.take(28)}…",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                contentDescription = "Pacote aplicacional truncado"
            },
        )
        Text(
            text = "Dimens aplicado em espaçamento lateral: dp do recurso.",
            modifier = Modifier
                .padding(top = horizontalPad.coerceAtMost(24.dp)),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, name = "Resources")
@Composable
private fun ResourcesExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ResourcesExample()
    }
}
