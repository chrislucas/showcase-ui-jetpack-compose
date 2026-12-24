# Sonar indication

Pasta do código: [`feature/labs/sonarindication/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/)

## Objetivo

Criar uma `Indication` própria (o retorno visual de um componente ao ser pressionado, papel que o ripple cumpre no Material) com a API `IndicationNodeFactory`: uma onda de "sonar" que nasce no ponto do toque e se expande. São três variações, cada uma respondendo a uma pergunta que o autor anotou no código:

- `SonarIndication`: a onda básica, com duas linhas e um preenchimento suave.
- `MultiColorSonarIndication`: "como fazer o sonar mudar de cor dependendo da força e se propagar para a tela inteira?" A cor sai de uma paleta, indexada pela pressão do toque.
- `ParticleSonarIndication`: "como adicionar partículas flutuando junto com a onda?" Está incompleta.

## Como abrir

**Home → Laboratório → Sonar indication** → "Multi Color Sonar" ou "Sonar Button". Não há Activity.

## O que tem

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Multi Color Sonar | `MultiColorSonarScreen` | [`MultiColorSonarIndication.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) |
| Sonar Button | `SonarButtonScreen` | [`SonarIndication.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt) |

Fora da galeria (sem exemplo): `ParticleSonarIndication`, em [`SonarParticle.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarParticle.kt).

## O que observar

1. **A animação não recompõe nada**: o `Animatable` vive dentro do nó, a corrotina roda no `coroutineScope` do nó (iniciada em `onAttach`) e o valor é lido em `draw()`. Só a fase de desenho é refeita.
2. **O ponto de origem** é `PressInteraction.Press.pressPosition`: toque em cantos diferentes do botão.
3. **Recorte**: em "Sonar Button" o `clip(CircleShape)` vem antes do `clickable`, então a onda é cortada no círculo do botão. Em "Multi Color Sonar" não há `clip` e a onda desenha para fora do botão.
4. **Toque rápido × toque longo**: compare os dois exemplos. "Sonar Button" usa `collectLatest` e encurta a onda ao soltar; "Multi Color Sonar" usa `collect` e só trata o soltar depois que a animação do pressionar termina (ver pergunta 27).
5. **Pressão**: a cor do "Multi Color Sonar" depende de `PointerInputChange.pressure`. Muitas telas não medem pressão de verdade; teste com dedo, caneta e mouse.

## Pendências e ideias

- `ParticleSonarNode.draw()` só chama `drawContent()`: as partículas são geradas e nunca desenhadas. A indicação não está no catálogo, e o arquivo importa `androidx.compose.animation.Animatable` sem usar.
- Em `MultiColorSonarIndication`, o comentário promete onda "para a tela inteira partindo do centro do componente", mas o raio máximo é calculado com o `size` do botão e a origem é o ponto do toque.
- No mesmo arquivo, o ramo "soltou antes do fim" (`animateTo` de 300 ms) nunca roda, por causa do `collect`; e o comentário fala em 1000 ms onde o código usa 800.
- Raios e espessuras estão em pixels fixos (`maxRadiusPx = 300f`, `Stroke(width = 4f)`): o efeito muda de tamanho conforme a densidade da tela.
- O comentário sobre `lerp` de cores diz que a função oficial interpola em espaço linear; ela interpola no espaço Oklab.
- Ideias: desenhar as partículas; usar `dp` e converter em `draw()`; filtrar só `PressInteraction` antes do `collectLatest`; versão que responde a foco e hover; teste que emite interações num `MutableInteractionSource`.

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **25 a 28**.
