package com.br.showcasejetpackcompose.feature.constraints.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

/**
 * Compose ConstraintLayout aligns children by constraints equivalent to Views XML ConstraintLayout.
 */
@Composable
fun ConstraintsExample() {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(12.dp),
    ) {
        val (header, subtitle, footer) = createRefs()
        val guideline = createGuidelineFromStart(fraction = 0.55f)

        Text(
            text = "Cabeçalho",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .constrainAs(header) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(guideline)
                    width = Dimension.fillToConstraints
                }
                .background(MaterialTheme.colorScheme.primary)
                .padding(8.dp),
        )

        Text(
            text = "Subtítulo dentro da guia lateral",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.End,
            modifier = Modifier
                .semantics {
                    contentDescription =
                        "Texto lateral alinhado a uma linha-guia a 55 por cento da largura."
                }
                .constrainAs(subtitle) {
                    top.linkTo(header.bottom, margin = 8.dp)
                    start.linkTo(guideline)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(8.dp),
        )

        Text(
            text = "Rodapé ancorado",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .constrainAs(footer) {
                    bottom.linkTo(parent.bottom)
                    centerHorizontallyTo(parent)
                    width = Dimension.percent(0.6f)
                }
                .background(MaterialTheme.colorScheme.tertiaryContainer)
                .padding(8.dp),
        )
    }
}

@Preview(showBackground = true, name = "Constraints")
@Composable
private fun ConstraintsExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ConstraintsExample()
    }
}
