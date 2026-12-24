package com.br.showcasejetpackcompose.feature.labs.neonindication.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.tooling.preview.Preview

/*
    https://developer.android.com/reference/kotlin/androidx/compose/ui/node/DrawModifierNode
 */

/*
    VISÃO GERAL: as 3 peças

    Este arquivo demonstra a Modifier.Node API — a forma moderna (e mais performática)
    de criar modifiers customizados no Jetpack Compose, substituindo as antigas APIs
    como Modifier.drawBehind {} / composed {}.

    Para criar um modifier customizado com a Node API, você sempre monta três partes
    que trabalham juntas:

        Modifier.circle(color)   ← 1. função de extensão (a "fachada" pública)
                │
                ▼
        CircleElement(color)      ← 2. ModifierNodeElement (a "receita"/fábrica, imutável)
                │  create() / update()
                ▼
        CircleNode(color)         ← 3. Modifier.Node (a "instância viva" que desenha)

    A ideia central: o Element é descartável e barato de recriar a cada recomposição;
    o Node é persistente e sobrevive às recomposições. Essa separação é o que torna a
    API performática.
 */

/*
    1. CircleNode — o nó que de fato desenha

    - Modifier.Node() é a classe base de todo nó. Um Node é um objeto de LONGA DURAÇÃO:
      o Compose o cria uma vez e o mantém vivo enquanto o modifier estiver na árvore de
      UI, mesmo que a tela recomponha dezenas de vezes.
    - DrawModifierNode é a interface que diz "este nó sabe desenhar". Ela obriga você a
      implementar ContentDrawScope.draw().
    - var color — repare que é var (mutável). Isso é intencional: quando a cor muda, não
      recriamos o nó; apenas atualizamos este campo (veja update() abaixo).

    Dentro de draw():
    - drawCircle(...) desenha um círculo no canvas.
    - size é o tamanho da área do modifier; size.minDimension / 2f usa a menor dimensão
      (largura ou altura) dividida por 2 como raio — garantindo que o círculo caiba.
    - center é o ponto central da área.

    Detalhe importante sobre ContentDrawScope.draw(): ele te dá acesso a drawContent(),
    que desenha o conteúdo "filho". Como este exemplo NÃO chama drawContent(), o círculo
    é desenhado mas o conteúdo da Box ficaria por baixo/oculto. Se você quisesse desenhar
    o círculo ATRÁS do conteúdo, chamaria drawContent() depois do drawCircle. É um bom
    ponto de experimentação.
 */
class CircleNode(var color: Color) : DrawModifierNode, Modifier.Node() {
    override fun ContentDrawScope.draw() {
        drawCircle(
            color = color,
            radius = size.minDimension / 2f,
            center = center
        )
    }
}

/*
    2. CircleElement — a receita/fábrica

    O ModifierNodeElement é o elo entre o mundo IMUTÁVEL/declarativo do Compose e o mundo
    MUTÁVEL/persistente do Node. Ele é recriado a cada recomposição, por isso é leve e
    idealmente um data class com apenas os dados de configuração (val color).

    Os três métodos:
    - create(): chamado UMA ÚNICA VEZ, quando o modifier entra na árvore pela primeira
      vez. Produz a instância do Node.
    - update(node): chamado em TODAS as recomposições seguintes em que o elemento mudou.
      Em vez de jogar fora o nó e criar outro (caro), o Compose entrega o nó existente
      para você atualizar os campos. Aqui: node.color = color. É por isso que color no
      CircleNode precisa ser var.
    - inspectableProperties(): puramente para ferramentas de depuração (Layout Inspector
      do Android Studio). Expõe o nome e as propriedades do modifier para inspeção. Não
      afeta o comportamento em runtime.

    Por que data class importa: o Compose compara o elemento antigo com o novo usando
    equals(). Como data class gera equals()/hashCode() automaticamente, se a cor não
    mudou (CircleElement(Blue) == CircleElement(Blue)), o Compose PULA o update()
    inteiramente — não há trabalho desperdiçado. Se mudou, ele chama update().

    O ciclo de decisão do Compose, de forma simplificada:

        Recomposição → novo CircleElement
           │
           ├─ Nó ainda não existe?           → create()            (cria CircleNode)
           │
           ├─ elementoNovo == elementoAntigo? → não faz nada
           │
           └─ diferente?                      → update(nóExistente) (reaproveita o CircleNode)
 */
data class CircleElement(val color: Color) : ModifierNodeElement<CircleNode>() {
    override fun create() = CircleNode(color)

    override fun update(node: CircleNode) {
        node.color = color
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "color"
        properties["color"] = color
    }
}

/*
    3. Modifier.circle — a fachada pública

    Esta é a API que o usuário final chama. O then encadeia o seu elemento na cadeia de
    modifiers existente (this). É só "açúcar sintático" para expor algo ergonômico como
    Modifier.circle(Color.Blue) em vez de obrigar o chamador a instanciar CircleElement
    manualmente.
 */
fun Modifier.circle(color: Color) = this then CircleElement(color)

/*
    4. O uso

    A Box preenche a tela toda e aplica o modifier circle(Color.Blue), que desenha um
    círculo azul centralizado, com raio igual à metade da menor dimensão da tela.

    POR QUE NÃO USAR Modifier.drawBehind {}?

    A API antiga (drawBehind, composed) alocava/recriava objetos a cada recomposição e
    tinha overhead de rastreamento de estado. A Modifier.Node API separa explicitamente:
    - dados imutáveis (o Element, barato e descartável), de
    - estado/lógica persistente (o Node, criado uma vez e atualizado in-place).

    Isso reduz alocações e torna o desenho mais eficiente — por isso é a abordagem
    recomendada hoje para modifiers customizados, especialmente os que desenham, medem
    ou tratam entrada.

    Resumindo a divisão de responsabilidades:
    - DrawModifierNode    = o que e como desenhar (persistente).
    - ModifierNodeElement = qual configuração usar e quando criar/atualizar o nó
      (imutável, recriado a cada recomposição).
 */
@Preview(showBackground = true)
@Composable
fun DrawModifierNodeSample() {
    Box(Modifier.fillMaxSize().circle(Color.Blue)) {
        // Conteúdo da Box
    }
}
