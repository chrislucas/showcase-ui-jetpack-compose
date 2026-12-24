package com.br.showcasejetpackcompose.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.ui.examples.ExampleModel
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme

@Composable
fun ExampleGallery(examples: List<ExampleModel>) {
    val pagerState = rememberPagerState(pageCount = { examples.size })

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .semantics {
                    contentDescription =
                        "${pagerState.currentPage + 1} de ${examples.size}: ${examples.getOrNull(pagerState.currentPage)?.title.orEmpty()}"
                },
            contentPadding = PaddingValues(horizontal = if (examples.any { it.fullScreenSlide }) 8.dp else 32.dp),
            pageSpacing = 16.dp
        ) { page ->
            val example = examples[page]
            if (example.fullScreenSlide) {
                FullScreenExampleSlide(example = example)
            } else {
                ExampleCard(example = example)
            }
        }

        Row(
            Modifier
                .height(50.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(examples.size) { iteration ->
                val color =
                    if (pagerState.currentPage == iteration) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    }
                Surface(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(8.dp)
                        .semantics(mergeDescendants = true) {
                            contentDescription = if (pagerState.currentPage == iteration) {
                                "Página ${iteration + 1} selecionada"
                            } else {
                                "Ir para página ${iteration + 1}"
                            }
                        },
                    shape = MaterialTheme.shapes.extraLarge,
                    color = color
                ) {}
            }
        }
    }
}

@Composable
private fun FullScreenExampleSlide(example: ExampleModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            text = example.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Start,
            modifier = Modifier.semantics { contentDescription = example.title }
        )
        Text(
            text = example.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(top = 4.dp)
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            example.content()
        }
    }
}

@Composable
fun ExampleCard(example: ExampleModel) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = example.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = example.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                example.content()
            }
        }
    }
}

@Preview(showBackground = true, name = "Gallery duas páginas")
@Composable
fun ExampleGalleryPreview() {
    ShowcaseJetpackComposeTheme {
        ExampleGallery(
            listOf(
                ExampleModel("Example 1", "Description 1") {
                    Box(Modifier.size(100.dp).background(MaterialTheme.colorScheme.primary))
                },
                ExampleModel("Example 2", "Description 2") {
                    Box(Modifier.size(100.dp).background(MaterialTheme.colorScheme.secondary))
                },
            ),
        )
    }
}

@Preview(showBackground = true, name = "Gallery fullScreenSlide")
@Composable
private fun ExampleGalleryFullSlidePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        ExampleGallery(
            listOf(
                ExampleModel(
                    title = "Slides full screen",
                    description = "Conteúdo sem card",
                    fullScreenSlide = true,
                ) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.tertiaryContainer))
                },
            ),
        )
    }
}

@Preview(showBackground = true, name = "Example card", apiLevel = 34)
@Composable
private fun ExampleCardPreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(modifier = Modifier.height(340.dp).fillMaxWidth()) {
            ExampleCard(
                ExampleModel("Título exemplo", "Descrição do cartão dentro do pager.") {
                    Text("Conteúdo do exemplo", style = MaterialTheme.typography.bodyLarge)
                },
            )
        }
    }
}

@Preview(showBackground = true, name = "Full screen slide")
@Composable
private fun FullScreenExampleSlidePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        Box(modifier = Modifier.height(360.dp).fillMaxWidth()) {
            FullScreenExampleSlide(
                ExampleModel(
                    title = "Modo full screen",
                    description = "Cabeçalho + conteúdo como no layout app.",
                    fullScreenSlide = true,
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                    )
                },
            )
        }
    }
}
