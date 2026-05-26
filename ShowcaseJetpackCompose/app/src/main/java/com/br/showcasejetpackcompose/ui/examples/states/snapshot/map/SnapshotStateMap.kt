package com.br.showcasejetpackcompose.ui.examples.states.snapshot.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.br.showcasejetpackcompose.ui.theme.ShowcaseJetpackComposeTheme
import kotlin.math.max
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/*
    https://share.google/aimode/PNNboxl7PPtsxeA9E

    Em compose SnapshotStateList e SnapshotStateMap sao tipos observaveis
    de colecoes projetadas para rastrear mudancas internas  de uma colecao
        - Adicao, remocao ou atualizacao de elementos e automaticamente
        disparar uma recomposicao

    SnapshotStateList
        - É a versao compose-aware de MutableList, diferente de MutableState<List> que
        requer que a lista inteira seja atualizada para que as mudancas sejam refletidas
        na composicao, SnapshotStateList rastreia mudancas granulares em elementos individuais.

        - Construtor: usar a funcao mutableStateListOf().

        - Eficiencia: Permite que o compose identifique exatamente qual elemento foi modificado,
        recompondo somente os componentes da UI associados a ele.

    SnapshotStateMap
        - Compose-aware version of MutableMap. Com o comportamento similiar a versao para Lista,
        garante que a atualizacao de uma chave-valor especifica é observada pelo Runtime do Compose

        - Construtor: mutableStateMapOf()

        - Caso de uso: Ideal para gerenciar colecoes onde os items sao identificados por uma chave
        unica.

    Beneficios:

        - Estabilidade: Compilador composae trata essas classes como Estaveis/Stable, isso significa
        que composables que a usam pode ter sua recomposicao pulada/ignorada caso a colecao utilizada
        nao mude.

        - eficiencia: Previne recomposicoes desnecessarias ao nao tratar a colecao como uma unida.
        Somente as partes da UI que lêem os dados que mudaram serão atualizados

        - Snapshot System: Ambas as classes integram o sistema interno de snapshot do compose, que
        armazena as leituras e escritas de estado para gerenciar eficientemente a atualizacao da UI.


 */


data class Product(
    val id: String,
    val name: String,
    val price: Double
)


@Composable
fun CartComponent(products: List<Product>) {

    val cart = remember { mutableStateMapOf<Product, Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .navigationBarsPadding()
            .padding(4.dp)
    ) {
        Text("Items Disponíveis", Modifier.fillMaxWidth())
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 2.dp),
            thickness = 1.dp,
            color = Color.DarkGray
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(products) { product ->
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxWidth()
                    ) {
                        Text("Item: ${product.name}")
                        Text("Preço: R$ ${product.price}")
                        /*
                            Row organiza seus elementos filhos horizontalmente e, por padrao
                            alinha-os ao topo (Veja o argumento verticalAlignment
                            que tem um valor default).
                         */
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            IconButton(
                                onClick = {
                                    cart[product] = (cart[product] ?: 0) + 1
                                },
                                modifier = Modifier.testTag("add"),
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Add,
                                    contentDescription = "Adicionar item",
                                    modifier = Modifier.border(1.dp, Color.Gray)
                                )
                            }


                            Text(
                                text = "Quantidade: ${cart[product] ?: 0}",
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp)
                            )
                        }
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))
        Text("Carrinho de compras", Modifier.fillMaxWidth())
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 2.dp),
            thickness = 1.dp,
            color = Color.DarkGray
        )
        /*
            Verificar se essa implementacao de ordenacao causa
            muitas recomposicoes
         */
        val productsOrder by remember {
            derivedStateOf { cart.entries.toList().sortedBy { it.key.name } }
        }

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(productsOrder) { (product, quantity) ->
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text("Item: ${product.name}")
                        Text("Preço: R$ ${product.price}")
                        /*
                            Row organiza seus elementos filhos horizontalmente e, por padrao
                            alinha-os ao topo (Veja o argumento verticalAlignment
                            que tem um valor default).
                         */
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            IconButton(
                                onClick = {
                                    cart[product] = (cart[product] ?: 0) + 1
                                },
                                modifier = Modifier.testTag("add"),
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Add,
                                    contentDescription = "Adicionar item",
                                    modifier = Modifier.border(1.dp, Color.Gray)
                                )
                            }

                            IconButton(
                                onClick = {
                                    val currentQuantity = max((cart[product] ?: 0) - 1, 0)
                                    if (currentQuantity == 0) {
                                        cart.remove(product)
                                    } else {
                                        cart[product] = currentQuantity
                                    }
                                },
                                modifier = Modifier.testTag("remove")
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Remove,
                                    contentDescription = "Remover item",
                                    modifier = Modifier.border(1.dp, Color.Gray)
                                )
                            }

                            Text(
                                text = "Quantidade: $quantity",
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalUuidApi::class)
@Preview(showBackground = true)
@Composable
fun CartComponentPreview() {
    ShowcaseJetpackComposeTheme {
        CartComponent(buildList {
            repeat(6) { index ->
                add(
                    Product(
                        Uuid.random().toHexDashString(),
                        "Produto ${index + 1}", (index + 1) * 10.0
                    )
                )
            }
        })
    }
}