# Liquid backdrops

Pasta do código: [`feature/labs/liquidbackdrops/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/)

## Objetivo

Guardar a referência de um artigo sobre **fundos "líquidos": gradientes de malha (mesh gradients) animados** no Jetpack Compose, para estudo futuro. O único arquivo do lab contém o título e o link do artigo; não há código, e por isso não dá para afirmar qual técnica o autor pretende seguir.

## Como abrir

**Home → Laboratório → Liquid backdrops**. O tópico aparece só com a anotação; não há exemplo executável nem Activity.

## O que tem

Só anotações (sem exemplo executável ainda): [`LiquidBackdrops.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/component/LiquidBackdrops.kt).

Registro no catálogo: [`LiquidBackdropsTopic.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/catalog/LiquidBackdropsTopic.kt) (`notes = listOf("LiquidBackdrops.kt")`).

Código relacionado fora deste lab: `feature/meshgradient/` tem um gradiente de malha estático com `MeshGradientPainter` (`MeshGradientSampleComponent`) e uma anotação para a versão animada (`AnimatedAuroraMeshBackground.kt`).

## O que observar

Ainda não há o que rodar. Quando houver, o que vale olhar:

1. **Onde a animação é lida**: mover os vértices da malha deve invalidar só o desenho, não recompor a tela.
2. **Custo contínuo**: um fundo que anima o tempo todo desenha todos os quadros. Olhar o uso de GPU e o que acontece quando a tela vai para segundo plano.
3. **Versão do Android**: o teste de fumaça do projeto registra que o exemplo de `feature/meshgradient` depende de `android.graphics.MeshSpecification` (API 34) e não roda no Robolectric. O projeto tem `minSdk` 24: é preciso decidir o que aparece nos aparelhos mais antigos.
4. **Legibilidade**: texto por cima de um fundo que muda de cor precisa manter contraste em todos os quadros.

## Pendências e ideias

- O lab inteiro é uma anotação com um link. Falta ler o artigo e registrar aqui a técnica escolhida.
- [`LiquidBackdropsTopic.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/liquidbackdrops/presentation/catalog/LiquidBackdropsTopic.kt) importa `ExampleModel` sem usar.
- Há sobreposição com `feature/meshgradient/`: decidir se o experimento animado mora aqui (estudo livre) ou lá (tópico da categoria de gráficos).
- Próximos passos plausíveis: animar os vértices de um `MeshGradientPainter`; comparar com um shader AGSL (`RuntimeShader`, Android 13 ou superior); respeitar a preferência de reduzir animações do sistema; pausar quando a tela não está visível.

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **20 e 21**.
