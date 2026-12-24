package com.br.showcasejetpackcompose.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val CompactWindowMaxWidthDp = 600
private const val MediumWindowMaxWidthDp = 840

// Enum que representa a classe de tamanho da janela/tela do dispositivo, servindo como base
// para layouts responsivos em telas Compact (celulares), Medium (foldables/small tablets) e
// Expanded (tablets/desktop).
enum class ShoeCaseWindowSize { COMPACT, MEDIUM, EXPANDED }

// Enum que representa a orientação atual do dispositivo. Útil para adaptar layouts em modo
// paisagem (landscape) ou retrato (portrait).
enum class ShoeCaseOrientation { LANDSCAPE, PORTRAIT }

// Informações da tela expostas via CompositionLocal para que qualquer composable possa consultar
// largura/altura em dp, a classe de tamanho e a orientação sem precisar receber essas
// informações por parâmetro. Substitui o antigo `C6ScreenInfo`.
@Immutable
data class ShoeCaseScreenInfo(
    val widthDp: Dp = 0.dp,
    val heightDp: Dp = 0.dp,
    val size: ShoeCaseWindowSize = ShoeCaseWindowSize.COMPACT,
    val orientation: ShoeCaseOrientation = ShoeCaseOrientation.PORTRAIT
) {
    val isLandscape: Boolean = orientation == ShoeCaseOrientation.LANDSCAPE
    val isPortrait: Boolean = orientation == ShoeCaseOrientation.PORTRAIT
}

// Conjunto imutável de dimensões (spacing, radius, elevation, borderWidth, fontSize, opacity, blur)
// centralizado em um único data object, substituindo o antigo `DimenComposable`. Todos os valores
// seguem a escala de design (Xxs → Xxxl) para consistência visual em toda a aplicação.
@Immutable
data object ShoeCaseDimens {
    // Border widths
    val borderWidthS: Dp = 0.5.dp
    val borderWidthM: Dp = 1.dp
    val borderWidthL: Dp = 2.dp

    // Elevations
    val elevationLv1: Dp = 1.dp
    val elevationLv2: Dp = 2.dp
    val elevationLv3: Dp = 4.dp
    val elevationLv4: Dp = 8.dp

    // Opacities
    val opacityLevel1: Float = 0.08f
    val opacityLevel2: Float = 0.16f
    val opacityLevel3: Float = 0.32f
    val opacityLevel4: Float = 0.64f
    val opacityLevel5: Float = 0.88f

    // Radius
    val radiusXs: Dp = 4.dp
    val radiusS: Dp = 8.dp
    val radiusXm: Dp = 12.dp
    val radiusM: Dp = 16.dp
    val radiusL: Dp = 24.dp
    val radiusXl: Dp = 32.dp
    val radiusXxl: Dp = 40.dp
    val radiusPill: Dp = 100.dp

    // Spacings
    val spacingXxs: Dp = 4.dp
    val spacingXs: Dp = 8.dp
    val spacingS: Dp = 12.dp
    val spacingM: Dp = 16.dp
    val spacingL: Dp = 20.dp
    val spacingXl: Dp = 24.dp
    val spacingXxl: Dp = 32.dp
    val spacingXxxl: Dp = 40.dp
    val spacingH: Dp = 48.dp
    val spacingXh: Dp = 56.dp
    val spacingG: Dp = 64.dp

    // Blurs
    val blurSoft: Dp = 16.dp
    val blurMedium: Dp = 24.dp
    val blurStrong: Dp = 32.dp
    val blurIntense: Dp = 40.dp

    // Font sizes
    val fontSizeS: TextUnit = 12.sp
    val fontSizeM: TextUnit = 14.sp
    val fontSizeL: TextUnit = 16.sp
    val fontSizeXl: TextUnit = 18.sp
    val fontSizeXxl: TextUnit = 20.sp
    val fontSizeXxxl: TextUnit = 24.sp
    val fontSizeH: TextUnit = 32.sp
    val fontSizeG: TextUnit = 40.sp
    val fontSizeXg: TextUnit = 48.sp
    val fontSizeXxg: TextUnit = 56.sp
}

// Catálogo de estilos de texto usados no design system. Substitui o antigo
// `TextAppearanceComposable`. Cada estilo referencia os tamanhos definidos em `ShoeCaseDimens`
// para manter uma única fonte de verdade para escala tipográfica.
@Immutable
data object ShoeCaseTextAppearance {
    private val DefaultFontFamily = FontFamily.Default
    private val DefaultLinkFontWeight = FontWeight.Normal

    val linkS: TextStyle = linkTextStyle(fontSize = ShoeCaseDimens.fontSizeS)
    val linkM: TextStyle = linkTextStyle(fontSize = ShoeCaseDimens.fontSizeM)
    val linkMBold: TextStyle = linkM.copy(fontWeight = FontWeight.Bold)
    val linkL: TextStyle = linkTextStyle(fontSize = ShoeCaseDimens.fontSizeL)
    val linkLBold: TextStyle = linkL.copy(fontWeight = FontWeight.Bold)
    val linkLSemiBold: TextStyle = linkL.copy(fontWeight = FontWeight.SemiBold)

    private fun linkTextStyle(
        fontSize: TextUnit,
        fontWeight: FontWeight = DefaultLinkFontWeight
    ): TextStyle = TextStyle(
        color = Color.Unspecified,
        fontSize = fontSize,
        fontFamily = DefaultFontFamily,
        fontWeight = fontWeight
    )
}

// CompositionLocal que expõe `ShoeCaseScreenInfo` para toda a árvore composable envolvida pelo
// tema. Consumido por `ShoeCaseTheme.screen`.
internal val LocalShoeCaseScreenInfo = staticCompositionLocalOf { ShoeCaseScreenInfo() }

// Ponto de acesso único (fachada) para o design system dentro dos composables. Ao invés de
// importar cada objeto individualmente, o consumidor usa `ShoeCaseTheme.dimen.spacingM`,
// `ShoeCaseTheme.textAppearance.linkM`, `ShoeCaseTheme.screen.widthDp`, etc.
object ShoeCaseTheme {
    // Informações responsivas da janela atual, como largura, altura, classe de tamanho e
    // orientação. Deve ser usado por composables que precisam adaptar seu layout.
    val screen: ShoeCaseScreenInfo
        @Composable
        @ReadOnlyComposable
        get() = LocalShoeCaseScreenInfo.current

    // Escala centralizada de dimensões do design system, incluindo espaçamentos, raios,
    // elevações, bordas, opacidades, blur e tamanhos de fonte.
    val dimen: ShoeCaseDimens
        @Composable
        @ReadOnlyComposable
        get() = ShoeCaseDimens

    // Catálogo centralizado de estilos de texto específicos do design system.
    val textAppearance: ShoeCaseTextAppearance
        @Composable
        @ReadOnlyComposable
        get() = ShoeCaseTextAppearance
}

// Calcula as informações da janela atual a partir do tamanho real do container,
// mapeando os breakpoints do Material3 (Compact/Medium/Expanded) para
// `ShoeCaseWindowSize` e detectando a orientação.
@Composable
private fun currentScreenInfo(): ShoeCaseScreenInfo {
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current

    val widthDp = with(density) { containerSize.width.toDp() }
    val heightDp = with(density) { containerSize.height.toDp() }

    return ShoeCaseScreenInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        size = widthDp.toWindowSize(),
        orientation = toOrientation(widthDp = widthDp, heightDp = heightDp)
    )
}

private fun Dp.toWindowSize(): ShoeCaseWindowSize = when {
    this < CompactWindowMaxWidthDp.dp -> ShoeCaseWindowSize.COMPACT
    this < MediumWindowMaxWidthDp.dp -> ShoeCaseWindowSize.MEDIUM
    else -> ShoeCaseWindowSize.EXPANDED
}

private fun toOrientation(widthDp: Dp, heightDp: Dp): ShoeCaseOrientation =
    if (widthDp > heightDp) {
        ShoeCaseOrientation.LANDSCAPE
    } else {
        ShoeCaseOrientation.PORTRAIT
    }

// Composable raiz do design system. Deve envolver o conteúdo que consumirá `ShoeCaseTheme`.
// Provê o CompositionLocal `LocalShoeCaseScreenInfo` e delega colorScheme/typography ao
// MaterialTheme, permitindo interoperabilidade total com componentes Material3.
@Composable
fun ShoeCaseTheme(
    typography: Typography = MaterialTheme.typography,
    content: @Composable () -> Unit
) {
    val screenInfo = currentScreenInfo()

    CompositionLocalProvider(
        LocalShoeCaseScreenInfo provides screenInfo
    ) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme,
            typography = typography,
            content = content
        )
    }
}
