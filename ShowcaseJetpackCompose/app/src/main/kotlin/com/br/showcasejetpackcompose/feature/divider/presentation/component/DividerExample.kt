package com.br.showcasejetpackcompose.feature.divider.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun DividerExample() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Acima da linha horizontal",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(8.dp),
        )
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .semantics {
                    contentDescription = "Linha divisória horizontal"
                },
        )
        Text(
            "Abaixo da linha horizontal",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(8.dp),
        )

        Row(
            modifier = Modifier
                .padding(top = 16.dp)
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Esquerda", modifier = Modifier.padding(horizontal = 8.dp))
            VerticalDivider(
                Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = "Linha divisória vertical entre colunas" },
            )
            Text("Direita", modifier = Modifier.padding(horizontal = 8.dp))
        }
        Text(
            "divider() legado migrou para HorizontalDivider em Material 3.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, name = "Dividers")
@Composable
private fun DividerExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        DividerExample()
    }
}
