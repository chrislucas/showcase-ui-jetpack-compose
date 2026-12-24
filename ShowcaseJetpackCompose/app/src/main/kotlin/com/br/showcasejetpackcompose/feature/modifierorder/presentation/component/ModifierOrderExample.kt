package com.br.showcasejetpackcompose.feature.modifierorder.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * Modifiers são aplicados em sequência à esquerda para a direita sobre o modificador pai.
 */
@Composable
fun ModifierOrderExample() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Text(
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            text = "background depois width: o fundo preenche a largura do Box",
            modifier = Modifier.semantics {
                contentDescription = "Descrição exemplo um, fundo primeiro no layout declarado segundo"
            },
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(200.dp)
                .height(72.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)),
        ) {}

        Text(
            "width depois background: o fundo fica apenas no espaço final",
            modifier = Modifier
                .padding(top = 12.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .background(Color.Red.copy(alpha = 0.3f))
                .width(200.dp)
                .height(72.dp),
        ) {}
        Text(
            "Comparativo: dois retângulos com ordem diferentes de modificador.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                contentDescription =
                    "Explicação textual sobre peso da ordem de modificadores de estilo contra tamanhos."
            },
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true, name = "Modifier order")
@Composable
private fun ModifierOrderExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ModifierOrderExample()
    }
}
