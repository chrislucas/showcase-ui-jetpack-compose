package com.br.showcasejetpackcompose.core.common

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId

// Atribui uma testTag ao composable e habilita a flag `testTagsAsResourceId`, fazendo com que
// a tag de teste seja exposta como resource ID na árvore de acessibilidade. Isso é essencial para
// frameworks de teste de UI como Espresso ou UI Automator consigam localizar o elemento pela tag,
// já que esses frameworks dependem de resource IDs para identificar views na hierarquia.
@Composable
fun Modifier.testTagAsResourceId(tag: String) = this.semantics {
    testTag = tag
    testTagsAsResourceId = true
}

// Aplica padding automático ao composable considerando as áreas seguras de desenho (safe drawing insets)
// nas bordas horizontal (esquerda e direita) e inferior (bottom). Isso garante que o conteúdo não seja
// sobreposto por elementos do sistema como a barra de navegação (navigation bar) ou indicadores gestuais
// na parte inferior da tela, além de respeitar recortes laterais (como câmeras em displays curvos).
// Útil para telas onde o conteúdo precisa estar protegido na parte de baixo mas não necessariamente no topo.
@Composable
fun Modifier.safeBottomDrawing(): Modifier =
    this.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    )

// Aplica padding automático ao composable considerando as áreas seguras de desenho em todas as direções:
// horizontal (esquerda e direita) e vertical (topo e base). Isso protege o conteúdo de ser obscurecido
// por qualquer elemento do sistema — status bar no topo, navigation bar na base, e recortes laterais.
// É a opção mais completa de proteção contra sobreposição de UI do sistema, ideal para telas de conteúdo
// principal onde nenhuma borda deve ser obstruída.
@Composable
fun Modifier.safeDrawing(): Modifier =
    this.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Vertical)
    )

// Aplica padding automático apenas nas bordas horizontais (esquerda e direita) baseado nos safe drawing
// insets. Útil quando o conteúdo pode se estender até o topo e a base da tela (por exemplo, em listas
// com scroll), mas precisa respeitar recortes laterais como notches em dispositivos com telas curvas
// ou câmeras posicionadas nas laterais em modo paisagem.
@Composable
fun Modifier.safeDrawingHorizontal(): Modifier =
    this.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    )

// Aplica padding automático apenas na borda de início (Start) do composable, que corresponde à esquerda
// em layouts LTR (left-to-right) ou à direita em layouts RTL (right-to-left). Isso respeita a direção
// de leitura do idioma do usuário. Útil em cenários onde apenas um lado específico do conteúdo pode
// ser obstruído, como em layouts com navigation drawer ou painéis laterais.
@Composable
fun Modifier.safeDrawingStart(): Modifier =
    this.windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
    )

// Permite aplicar modificadores condicionalmente de forma declarativa e encadeável. Recebe uma condição
// booleana e dois lambdas opcionais (ifTrue e ifFalse) que definem quais modificadores aplicar em cada caso.
// Se a condição for verdadeira, executa o bloco `ifTrue` e encadeia o resultado ao modifier atual via `then()`.
// Se for falsa e `ifFalse` for fornecido, executa esse bloco. Caso contrário, retorna o modifier inalterado.
// Isso evita a necessidade de quebrar a cadeia de modifiers com blocos `if/else` externos, mantendo o código
// mais limpo e legível. Ambos os lambdas são @Composable, permitindo uso de funções composáveis dentro deles.
@Composable
fun Modifier.conditional(
    condition: Boolean,
    ifTrue: @Composable Modifier.() -> Modifier,
    ifFalse: @Composable (Modifier.() -> Modifier)? = null
): Modifier {
    return if (condition) {
        then(ifTrue(Modifier))
    } else if (ifFalse != null) {
        then(ifFalse(Modifier))
    } else {
        this
    }
}

// Adapta o tamanho do composable de acordo com o tamanho da janela/tela do dispositivo. Em telas pequenas
// (Compact), o conteúdo ocupa 100% da largura e altura disponíveis. Em telas médias (Medium), ocupa toda
// a altura mas limita a largura a 85% do espaço disponível. Em telas grandes (Expanded), a largura é
// limitada a 75%, proporcionando ainda mais respiro visual. Isso implementa um layout responsivo que evita
// que o conteúdo fique excessivamente esticado em telas maiores como tablets ou foldables, melhorando a
// legibilidade e a estética.
@Composable
fun Modifier.fillAdaptiveSize(widthSizeClass: WindowWidthSizeClass) = when (widthSizeClass) {
    WindowWidthSizeClass.Compact -> fillMaxSize()
    WindowWidthSizeClass.Medium -> fillMaxHeight().fillMaxWidth(0.85f)
    WindowWidthSizeClass.Expanded -> fillMaxHeight().fillMaxWidth(0.75f)
    else -> fillMaxSize()
}

// Similar ao `fillAdaptiveSize`, mas adapta apenas a largura do composable sem alterar a altura.
// Em telas pequenas ocupa 100% da largura, em médias 85%, e em grandes 75%. Ideal para componentes
// que precisam de largura responsiva mas cuja altura é determinada pelo próprio conteúdo (como cards,
// formulários ou botões), sem a necessidade de forçar o preenchimento vertical completo.
@Composable
fun Modifier.fillAdaptiveWidth(widthSizeClass: WindowWidthSizeClass) = when (widthSizeClass) {
    WindowWidthSizeClass.Compact -> fillMaxWidth()
    WindowWidthSizeClass.Medium -> fillMaxWidth(0.85f)
    WindowWidthSizeClass.Expanded -> fillMaxWidth(0.75f)
    else -> fillMaxWidth()
}

/**
 * Captura o conteúdo visual do composable em um GraphicsLayer, permitindo que ele seja posteriormente
 * convertido em bitmap para exportação (screenshot, compartilhamento, impressão, etc).
 *
 *
 * Funciona usando `drawWithCache` para otimizar a renderização, e dentro de `onDrawWithContent` grava todo o conteúdo
 * desenhado pelo composable no `graphicsLayer` fornecido via `record {}`, e em seguida renderiza essa
 * camada na tela com `drawLayer()` para que o composable continue visível normalmente.
 * Importante: este modifier deve ser colocado ANTES de outros modifiers que se deseja incluir na captura,
 * pois a ordem dos modifiers em Compose determina a hierarquia de renderização. O GraphicsLayer resultante
 * pode ser convertido em ImageBitmap de forma assíncrona usando `graphicsLayer.toImageBitmap()`.
 *
 * Exemplo de uso:
 *  Modifier.printable(graphicsLayer).wrapContentHeight(unbounded = true)
 */
fun Modifier.printable(graphicsLayer: GraphicsLayer): Modifier = drawWithCache {
    onDrawWithContent {
        graphicsLayer.record { this@onDrawWithContent.drawContent() }
        drawLayer(graphicsLayer)
    }
}
