# Animation — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada tópico e o arquivo de anotações. No app: **Home → Animation**.
> **Atenção:** os tópicos desta categoria ainda são só anotações (comentários e links), sem exemplo executável. Por isso as perguntas trazem **sem exemplo no app ainda** e, em uma linha, o exemplo que demonstraria a resposta. Quando há código relacionado em outra categoria, ele é indicado.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13). Os detalhes internos citados foram conferidos no código-fonte da 1.13.1. Este documento não traz medições: onde um número seria necessário, a resposta diz como medir.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | `spring` × `tween` × `keyframes`: quando usar cada um? | Sênior | anotação `CreatePhysicsWithSpring.kt` |
| 2 | O que significam `dampingRatio` e `stiffness`? | Sênior | anotação `CreatePhysicsWithSpring.kt` |
| 3 | Quando uma mola termina e como coordenar outras animações com ela? | Staff | anotação `SpringAnimationExamples.kt` |
| 4 | Mola com quique num valor que não pode passar do limite | Sênior | anotação `SpringAnimationExamples.kt` |
| 5 | Interrupção: o que acontece com a velocidade? | Staff | `NeonBorderNode` (Modifiers) |
| 6 | `Easing`, o `CustomEasing` do projeto e curvas de design | Sênior | anotação `CustomEasingFunction.kt` |
| 7 | `animate*AsState` × `updateTransition` × `Animatable` × `Animation` | Sênior | anotação `LowLevelAnimationApi.kt` |
| 8 | `TargetBasedAnimation`, `DecayAnimation` e `withFrameNanos` | Staff | anotação `LowLevelAnimationApi.kt` |
| 9 | Card que segue o dedo: gesto, velocidade e decisão | Sênior | sem exemplo no app ainda |
| 10 | Cancelamento: `collect` × `collectLatest` no sonar | Staff | `SonarButtonScreen`, `MultiColorSonarScreen` (Laboratório) |
| 11 | Como animar um tipo próprio? `TwoWayConverter` | Sênior | anotação `LowLevelAnimationApi.kt` |
| 12 | Onde ler o valor animado? Fases do Compose | Staff | `CustomScaleClickableBox` (Gestures) |
| 13 | `AnimatedVectorDrawable` no Compose | Sênior | anotação `AnimatedVectorImages.kt` |
| 14 | Vetor animado × Lottie × animação em código | Staff | anotação `AnimatedVectorImages.kt` |
| 15 | Acessibilidade: o usuário removeu as animações | Staff | sem exemplo no app ainda |
| 16 | Como testar animações sem teste instável? | Staff | sem exemplo no app ainda |
| 17 | Movimento num design system: tokens | Staff | sem exemplo no app ainda |
| 18 | Code review: selo animado | Staff | sem exemplo no app ainda |

---

### 1. [Sênior] `spring` × `tween` × `keyframes`: quando usar cada um?

**Resposta curta:** `tween` vai de um valor a outro em uma **duração fixa**, seguindo uma curva (`Easing`). `spring` simula uma mola: você não escolhe a duração, e o movimento depende da distância e da **velocidade** no início. `keyframes` fixa valores em instantes específicos, para movimentos que não são "de A para B". Uso `spring` no que pode ser interrompido ou continua um gesto, `tween` quando a duração é requisito e `keyframes` quando o caminho tem pontos intermediários.

**Explicação aprofundada:** a diferença principal aparece na interrupção. Se o alvo muda no meio, um `tween` recomeça a curva do zero e ignora a velocidade que o elemento tinha: o ritmo quebra. A mola recebe a velocidade atual como ponto de partida e o movimento continua suave (pergunta 5). Por isso `spring` é a especificação padrão de `animate*AsState` e de `Animatable.animateTo`.

| Especificação | Duração | Aproveita a velocidade atual? | Uso típico |
|---|---|---|---|
| `spring` | calculada a partir dos parâmetros | sim | toque, arrasto, estado que alterna rápido |
| `tween` | fixa | não | coreografia com tempos combinados, opacidade |
| `keyframes` | fixa | não | tremor de erro (0 → -8 → 8 → -4 → 0), pulso |
| `repeatable` / `infiniteRepeatable` | repete uma especificação com duração | não | destaque, carregamento |
| `snap` | imediata (atraso opcional) | não | desligar uma animação sem mudar a estrutura do código |

`repeatable` e `infiniteRepeatable` só aceitam especificações com duração definida, então uma mola não entra ali. Existe também `keyframesWithSpline`, que passa pelos pontos com uma curva suave em vez de trechos independentes.

**Follow-ups prováveis:**
- *Padrões do `tween`?* → 300 ms com `FastOutSlowInEasing`.
- *Como repetir para sempre?* → `rememberInfiniteTransition`. Ela trabalha enquanto estiver na composição, mesmo coberta por outro elemento; remova-a quando o conteúdo não estiver visível.

**O que diferencia uma resposta staff:** escolher pela natureza da interação (interrompível ou não), e saber que "a animação engasga quando toco rápido" costuma ser um `tween` sendo reiniciado, não queda de quadros.

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`CreatePhysicsWithSpring.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spring/presentation/component/CreatePhysicsWithSpring.kt) (Home → Animation → Spring). Exemplo sugerido: três quadrados que vão e voltam ao toque, um por especificação, para tocar várias vezes seguidas e comparar a interrupção.

---

### 2. [Sênior] O que significam `dampingRatio` e `stiffness` em `spring(…)`?

**Resposta curta:** `stiffness` (rigidez) define a força da mola: quanto maior, mais rápido o valor vai ao alvo. `dampingRatio` (amortecimento) define quanto a mola oscila: 1 chega ao alvo sem passar dele; abaixo de 1 passa e volta (quica), e quanto menor, mais oscilações; acima de 1 chega sem quicar, porém mais devagar.

**Explicação aprofundada:** a biblioteca traz constantes para os dois: `Spring.DampingRatioNoBouncy`, `DampingRatioLowBouncy`, `DampingRatioMediumBouncy`, `DampingRatioHighBouncy`, e `Spring.StiffnessHigh`, `StiffnessMedium`, `StiffnessMediumLow`, `StiffnessLow`, `StiffnessVeryLow`. O padrão de `spring()` é `DampingRatioNoBouncy` com `StiffnessMedium`. Na prática, ajusta-se primeiro a rigidez (a "velocidade" percebida) e depois o amortecimento (o "caráter"). Quique é enfeite: funciona em elementos pequenos e lúdicos e cansa em movimentos grandes ou frequentes.

**Follow-ups prováveis:**
- *Amortecimento zero?* → a mola oscilaria para sempre; não use.
- *Por que não existe "massa"?* → a API fixa a massa e expõe os dois parâmetros que bastam para descrever o comportamento.

**O que diferencia uma resposta staff:** não deixar cada tela escolher números: manter poucas molas nomeadas no design system (pergunta 17).

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`CreatePhysicsWithSpring.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spring/presentation/component/CreatePhysicsWithSpring.kt) (Home → Animation → Spring). Exemplo sugerido: dois controles deslizantes (rigidez e amortecimento) e um objeto que anima a cada mudança, com o gráfico do valor ao longo do tempo desenhado num `Canvas`.

---

### 3. [Staff] Uma mola não tem duração configurável. Quando ela termina e como você coordena outras animações com ela?

**Resposta curta:** matematicamente a mola só se aproxima do alvo. O Compose considera que ela terminou quando a distância que falta fica menor que o `visibilityThreshold`, e nesse momento o valor vai exatamente para o alvo. Como esse instante depende da distância, da velocidade e do limite, não coordeno por tempo: coordeno por **valor** (um progresso, o resto derivado dele) ou por **término** (`animateTo` só retorna no fim).

**Explicação aprofundada:** a biblioteca **estima** a duração a partir de rigidez, amortecimento, deslocamento, velocidade inicial e limite. O limite certo depende da unidade. O padrão de `Float` é 0,01: bom para uma fração de 0 a 1, e bem mais fino que o necessário se o `Float` representa pixels, o que prolonga a animação sem ninguém ver. No sentido contrário, um limite de 1 pensado para pixels, usado numa fração, encerra a animação antes de ela aparecer. As funções tipadas (`animateDpAsState`, `animateIntOffsetAsState`) já usam limites próprios, como `Dp.VisibilityThreshold`. O cuidado manual fica para `Animatable` de `Float` em pixels e para tipos próprios (pergunta 11).

Consequências de um limite fino demais: quadros produzidos com a tela já parada aos olhos do usuário e atraso em tudo o que está encadeado depois de `animateTo`. Um `delay` que "adivinha" o fim da mola falha pelo mesmo motivo: qualquer mudança de distância ou de velocidade muda a duração.

**Follow-ups prováveis:**
- *Preciso executar algo no fim, com `animate*AsState`.* → parâmetro `finishedListener`. Com `updateTransition`, compare `currentState` com `targetState`.
- *E se o design exige "300 ms"?* → é requisito de `tween`. Vale perguntar se o que se quer é o número ou a sensação.
- *Dá para consultar a duração estimada?* → sim: `TargetBasedAnimation(…).durationNanos` (pergunta 8).

**O que diferencia uma resposta staff:** ligar um parâmetro obscuro a sintomas de sistema (quadros desnecessários, callbacks atrasados), fixar o limite por tipo de valor nas molas do design system e levar a conversa com design de "quanto dura" para "como se comporta ao ser interrompida".

🛠️ Exemplo: sem exemplo no app ainda; anotações em [`CreatePhysicsWithSpring.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spring/presentation/component/CreatePhysicsWithSpring.kt) e [`SpringAnimationExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spring/presentation/component/SpringAnimationExamples.kt) (Home → Animation → Spring). Exemplo sugerido: a mesma mola com três limites, mostrando quantos quadros cada uma produz até `isRunning` virar `false`.

---

### 4. [Sênior] Você anima a escala de um selo de 1 para 0 com uma mola que quica. O que pode dar errado?

**Resposta curta:** uma mola com quique **passa do alvo**. Indo para 0, o valor fica negativo por alguns quadros: escala negativa espelha o conteúdo; tamanho ou espaçamento negativo pode dar resultado errado ou exceção (`Modifier.padding` rejeita valor negativo).

**Explicação aprofundada:** vale para qualquer valor com limite físico: opacidade (0 a 1), tamanho e `padding` (não negativos), cor, progresso. As saídas: usar mola sem quique para esses valores; limitar o valor na leitura (`coerceIn`); ou, com `Animatable`, definir limites com `updateBounds(lowerBound, upperBound)`, sabendo que a animação é encerrada ao atingir o limite (o resultado traz `endReason = BoundReached`). O quique faz sentido em posição e em escala que parte de 0 e vai para 1 (passar um pouco de 1 é o efeito desejado).

**Follow-ups prováveis:**
- *E em cor?* → passar do alvo não tem significado visual útil em cor; use mola sem quique ou `tween`.
- *Por que o bug escapa?* → porque dura poucos quadros; aparece em vídeo em câmera lenta ou em teste que registra o valor a cada quadro.

**O que diferencia uma resposta staff:** amarrar a mola ao tipo de propriedade no design system ("molas espaciais" para posição e tamanho, "molas de efeito" sem quique para cor e opacidade).

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`SpringAnimationExamples.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/spring/presentation/component/SpringAnimationExamples.kt) (Home → Animation → Spring). Exemplo sugerido: um selo que some com mola de quique alto, com um texto mostrando o menor valor atingido.

---

### 5. [Staff] O alvo muda no meio da animação. O que acontece com a velocidade, e quando a continuidade se perde?

**Resposta curta:** com `animate*AsState` e mola, a nova animação parte do **valor e da velocidade atuais**. A continuidade se perde em três casos: a especificação ignora a velocidade (`tween`, `keyframes`); o código chama `snapTo` ou `stop`, que zeram a velocidade; ou a animação antiga é **cancelada e finalizada antes** de a nova ler a velocidade.

**Explicação aprofundada:** `Animatable.animateTo` tem o parâmetro `initialVelocity`, cujo padrão é a velocidade do momento da chamada. Se a chamada nova acontece com a antiga ainda rodando, ela lê a velocidade e só depois cancela a anterior. Mas, no código-fonte da versão 1.13.1, quando a animação é cancelada o `Animatable` zera a velocidade antes de propagar o cancelamento. A ordem, portanto, importa:

- **`animate*AsState`:** cancela a anterior e inicia a nova imediatamente, sem passar pela fila do dispatcher (`CoroutineStart.UNDISPATCHED`); a velocidade ainda está lá.
- **`collectLatest { animateTo(…) }`:** cancela o bloco anterior e **espera ele terminar** antes de iniciar o próximo. Quando o novo `animateTo` lê a velocidade, ela já foi zerada. O valor é contínuo; a velocidade não.
- **`LaunchedEffect(alvo) { animatable.animateTo(alvo) }`:** a documentação diz que a animação nova continua com a velocidade atual. Pela leitura do código, o cancelamento da corrotina antiga é processado antes de a nova começar, o que daria o mesmo resultado do `collectLatest`. Não executei esse caso: confirme com um teste antes de afirmar.

Quando a continuidade é requisito com `Animatable`, uso um escopo que não cancela a animação por fora e deixo o próprio `Animatable` fazer a troca (`scope.launch { animatable.animateTo(alvo) }`), ou passo a velocidade explicitamente.

**Follow-ups prováveis:**
- *Passar a velocidade explicitamente resolve com `tween`?* → não: o parâmetro existe, mas a curva por duração não o usa.
- *Como provar a perda?* → teste com relógio manual, registrando `velocity` nos quadros antes e depois da troca de alvo.

**O que diferencia uma resposta staff:** distinguir continuidade de **valor** (sempre existe) de continuidade de **velocidade** (depende de quem cancela quem), e verificar no código-fonte ou em teste quando a documentação é genérica.

🛠️ Exemplo: sem exemplo no app ainda neste tópico. Código relacionado: `NeonBorderNode` em [`IndicationNodeFactory.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/indication/presentation/component/IndicationNodeFactory.kt) (Home → Modifiers → Indication) usa mola dentro de `collectLatest`. Exemplo sugerido: a mesma mola disparada pelas três formas acima, com o gráfico de velocidade no momento da interrupção.

---

### 6. [Sênior] O que é um `Easing`, que curva é o `CustomEasing` do projeto e como traduzir uma curva entregue pelo design?

**Resposta curta:** `Easing` é uma função que recebe a fração de **tempo** (0 a 1) e devolve a fração de **progresso**. O projeto declara `val CustomEasing = Easing { fraction -> fraction * fraction }`: começa devagar e termina na velocidade máxima, o que serve para elementos que **saem** da tela. Uma curva de design com quatro números vira `CubicBezierEasing(a, b, c, d)`.

**Explicação aprofundada:** as curvas prontas seguem o papel do elemento: `FastOutSlowInEasing` (acelera e desacelera) para o que se move dentro da tela; `LinearOutSlowInEasing` (só desacelera) para o que entra; `FastOutLinearInEasing` (só acelera) para o que sai; `LinearEasing` para rotação contínua. No `CustomEasing`, com 50% do tempo o progresso é 25%. Para algo que para à vista do usuário, o fim abrupto parece uma batida; o espelho para entradas é `1 - (1 - t)²`.

Os quatro números da Bézier são as coordenadas dos dois pontos de controle de uma curva que vai de (0, 0) a (1, 1), com o tempo na horizontal. `FastOutSlowInEasing`, por exemplo, é `CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)`. Coordenadas verticais fora de 0 a 1 produzem ultrapassagem, com o mesmo cuidado da pergunta 4. Confira se a duração veio junto: a curva sozinha não define o movimento. `Easing` só vale para especificações com duração; `spring` não usa.

**Follow-ups prováveis:**
- *Lambda ou `CubicBezierEasing`?* → Bézier para o que vem de design; lambda para o que ela não representa bem (degraus, quique).
- *Cuidados ao escrever a função?* → ela roda a cada quadro: deve ser pura, barata e devolver 0 em 0 e 1 em 1, senão há salto no começo ou no fim.
- *A mesma especificação serve para iOS e web?* → os quatro números são portáteis; molas usam parâmetros diferentes em cada plataforma e pedem uma tabela de equivalência.

**O que diferencia uma resposta staff:** perguntar "para qual movimento?" antes de avaliar a curva, e transformar curvas em constantes nomeadas compartilhadas (pergunta 17) em vez de números soltos em cada `tween`.

🛠️ Exemplo: sem exemplo no app ainda; `CustomEasing` está em [`CustomEasingFunction.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/easing/presentation/component/CustomEasingFunction.kt), sem uso, e [`EasingCurves.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/easing/presentation/component/EasingCurves.kt) só tem um link (Home → Animation → Easing). Exemplo sugerido: uma corrida de bolinhas, uma por curva, com o gráfico de cada função ao lado.

---

### 7. [Sênior] `animate*AsState` × `updateTransition` × `Animatable` × `Animation`: como escolher?

**Resposta curta:** uso o nível mais alto que resolve. Um valor que segue um estado: `animate*AsState`. Várias propriedades que mudam juntas a partir do mesmo estado: `updateTransition`. Controle por corrotina (gesto, sequência, velocidade, limites): `Animatable`. Controle do próprio **tempo** (pausar, retroceder): `Animation`, com `TargetBasedAnimation` ou `DecayAnimation`.

**Explicação aprofundada:**

| API | Quem dispara | O que oferece a mais |
|---|---|---|
| `AnimatedVisibility`, `AnimatedContent`, `animateContentSize` | mudança de estado | entrada, saída e troca de conteúdo prontas |
| `animate*AsState` | mudança do alvo | interrupção tratada; um valor por chamada |
| `updateTransition` | mudança do estado da transição | várias propriedades com início e fim comuns, especificação por par de estados, transições filhas |
| `Animatable` | você, numa corrotina | `snapTo`, `animateDecay`, `stop`, `updateBounds`, velocidade inicial |
| `Animation` | você, quadro a quadro | cálculo puro: dado um tempo, devolve valor e velocidade |

`animate*AsState` usa um `Animatable` por baixo. O `Animatable` garante uma animação por vez: uma chamada nova cancela a anterior. Cuidados: criá-lo com `remember` (sem isso cada recomposição cria outro), chamar as funções suspensas num `LaunchedEffect` ou escopo lembrado e usar como chave do efeito aquilo que dispara a animação.

**Follow-ups prováveis:**
- *Vários `animate*AsState` ou uma `updateTransition`?* → com estados nomeados e propriedades que precisam terminar como um conjunto, `updateTransition`; ela também aparece agrupada na pré-visualização de animações do Android Studio.
- *Quero animar assim que o elemento entra na tela.* → `animate*AsState` começa já no primeiro alvo. Use `MutableTransitionState` com `rememberTransition`, ou um `Animatable` com valor inicial diferente.
- *O `Animatable` lembrado muda quando o parâmetro inicial muda?* → não; é preciso `snapTo` ou `animateTo` explícito.

**O que diferencia uma resposta staff:** justificar a descida de nível por um requisito concreto e encapsular o `Animatable` num objeto de estado testável, em vez de espalhá-lo pelo composable.

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`LowLevelAnimationApi.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/lowlevelanimation/presentation/component/LowLevelAnimationApi.kt) (Home → Animation → Low-level animation). Exemplo sugerido: um card que expande, feito com três `animate*AsState` e com `updateTransition`, ao lado de um `Animatable` equivalente.

---

### 8. [Staff] Para que servem `TargetBasedAnimation`, `DecayAnimation` e `withFrameNanos`, e que responsabilidades passam a ser suas?

**Resposta curta:** `TargetBasedAnimation` e `DecayAnimation` são cálculo puro: dado um tempo de reprodução em nanossegundos, devolvem valor e velocidade. A primeira tem alvo; a segunda parte de uma velocidade e calcula onde vai parar. `withFrameNanos` suspende até o próximo quadro e entrega o instante dele. Uso quando preciso controlar o tempo (pausar, retroceder, sincronizar); em troca, passo a cuidar de escala de duração, cancelamento e fim.

**Explicação aprofundada:** o laço básico:

```kotlin
LaunchedEffect(animation) {
    val start = withFrameNanos { it }
    do {
        val playTime = withFrameNanos { it } - start
        value = animation.getValueFromNanos(playTime)
    } while (!animation.isFinishedFromNanos(playTime))
}
```

Duas coisas diferentes vêm do contexto da corrotina. O **relógio de quadros** (`MonotonicFrameClock`) é o que o `withFrameNanos` usa e o que os testes controlam. A **escala de duração** (`MotionDurationScale`) é separada: as APIs prontas dividem o tempo por ela, e o laço acima não. Do jeito que está, ele ignora a opção de remover animações (pergunta 15). A correção é ler `coroutineContext[MotionDurationScale]?.scaleFactor` e, se for zero, ir direto ao valor final.

`LaunchedEffect`, `rememberCoroutineScope` e o `coroutineScope` de um `Modifier.Node` já têm o relógio. Uma corrotina do `viewModelScope` não tem, e `withFrameNanos` falha ali.

**Follow-ups prováveis:**
- *Animação dirigida pela rolagem precisa disso?* → em geral não: derive os valores da posição de rolagem e leia-os no desenho. `TargetBasedAnimation` entra quando se quer a curva de uma especificação aplicada a um progresso externo.
- *Existe uso sem relógio?* → sim: perguntar a duração (`durationNanos`) ou o destino de uma `DecayAnimation` (`targetValue`) antes de animar.
- *Preciso de uma transição que o usuário arrasta para frente e para trás.* → avalie antes `SeekableTransitionState`, que já cobre esse caso.

**O que diferencia uma resposta staff:** tratar essas APIs como infraestrutura (um motor compartilhado, com testes) e listar o que se perde ao sair do nível de cima.

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`LowLevelAnimationApi.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/lowlevelanimation/presentation/component/LowLevelAnimationApi.kt) (Home → Animation → Low-level animation). Exemplo sugerido: uma animação com pausar, continuar e um controle deslizante que move o tempo de reprodução.

---

### 9. [Sênior] Implemente um card que segue o dedo e, ao soltar, volta ao centro ou sai da tela.

**Resposta curta:** um `Animatable` guarda o deslocamento. Durante o arrasto, `snapTo` acompanha o dedo sem animar. Ao soltar, projeto onde o movimento terminaria com a velocidade do gesto e decido o destino: `animateTo` para fora ou de volta a zero, passando a velocidade como `initialVelocity`. Um toque novo interrompe a animação.

**Explicação aprofundada:**

```kotlin
@Composable
fun SwipeCard(onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val offsetX = remember { Animatable(0f, visibilityThreshold = 1f) } // valor em pixels
    val decay = rememberSplineBasedDecay<Float>()
    val scope = rememberCoroutineScope()
    var widthPx by remember { mutableIntStateOf(0) }

    Box(
        modifier
            .onSizeChanged { widthPx = it.width }
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    scope.launch { offsetX.snapTo(offsetX.value + delta) }
                },
                startDragImmediately = offsetX.isRunning,
                onDragStopped = { velocity ->
                    val projected = decay.calculateTargetValue(offsetX.value, velocity)
                    if (abs(projected) > widthPx / 2f) {
                        offsetX.animateTo(sign(projected) * widthPx, initialVelocity = velocity)
                        onDismiss()
                    } else {
                        offsetX.animateTo(0f, initialVelocity = velocity)
                    }
                },
            ),
    ) { content() }
}
```

Decidir pela **projeção**, e não só pela posição, faz um movimento curto e rápido dispensar o card, como o usuário espera. Se o dedo volta durante a animação de saída, `snapTo` cancela o `animateTo`; o cancelamento sai da função suspensa como exceção e `onDismiss()` não é chamado, que é o comportamento desejado. O deslocamento é lido no lambda de `offset`, sem recompor o card a cada quadro.

**Follow-ups prováveis:**
- *Existe algo pronto?* → `SwipeToDismissBox` (Material 3) para esse caso, e `anchoredDraggable` (foundation) para posições de repouso. Escrever à mão se justifica quando o comportamento foge deles.
- *Quando `animateDecay` em vez de `animateTo`?* → quando não há destino: o elemento desacelera e para onde a velocidade o levar.
- *E quem não consegue arrastar?* → a mesma ação precisa existir como botão ou como ação de acessibilidade (`customActions` em `semantics`).

**O que diferencia uma resposta staff:** separar a regra de decisão (posição, velocidade e largura entram; destino sai) numa função pura testável, tratar interrupção como caso normal e não esquecer a alternativa ao gesto.

🛠️ Exemplo: sem exemplo no app ainda. Exemplo sugerido: o `SwipeCard` acima com o destino projetado desenhado na tela durante o arrasto.

---

### 10. [Staff] No laboratório do sonar, um nó usa `collect` e o outro `collectLatest` para animar o toque. Que diferença isso faz?

**Resposta curta:** `animateTo` suspende até o fim. Com `collect`, o evento de soltar só é processado **depois** que a animação do toque termina. Com `collectLatest`, cada evento novo cancela o bloco anterior, e soltar tem efeito imediato. Mas `collectLatest` também cancela por eventos que não interessam, e a animação pode ficar parada no meio.

**Explicação aprofundada:** `MultiColorScreenSonarNode` usa `collect`. No toque, `animateTo(1f)` ocupa o coletor por 800 ms. Quando o `Release` é tratado, o progresso já é 1, então o ramo que deveria "completar em 300 ms" não roda nesse fluxo. Toques rápidos em sequência entram em fila e aparecem atrasados.

`SonarNode` usa `collectLatest`: soltar cancela a expansão, e o ramo do `Release` completa a onda a partir do ponto atual. O risco é outro: o mesmo `InteractionSource` recebe também interações de foco e de ponteiro sobre o elemento (hover). Se uma delas chega durante a onda, o bloco é cancelado, o `when` não faz nada com o evento novo e o progresso fica congelado, com o círculo desenhado, até o próximo toque. A correção é filtrar antes:

```kotlin
interactionSource.interactions
    .filterIsInstance<PressInteraction>()
    .collectLatest { interaction -> /* Press, Release, Cancel */ }
```

O que os dois nós acertam: a corrotina vive no `coroutineScope` do `Modifier.Node`, cancelado quando o nó sai da árvore, e o valor é lido em `draw()`, então cada quadro só redesenha.

**Follow-ups prováveis:**
- *Como garantir a limpeza quando há cancelamento?* → `try/finally`. Se a limpeza precisa suspender (como `snapTo`), ela só roda dentro de `withContext(NonCancellable)`, com cuidado para não disputar o `Animatable` com a animação nova.
- *Posso capturar `CancellationException`?* → só para limpar e relançar. Engoli-la quebra o cancelamento da corrotina.
- *E várias ondas simultâneas?* → um `Animatable` anima uma coisa por vez; seria uma lista de ondas, cada uma com o seu, em corrotinas próprias.

**O que diferencia uma resposta staff:** tratar o cancelamento como parte do contrato da animação (em que valor ela fica se for interrompida **em qualquer ponto**?) e cobrir isso com teste.

🛠️ Exemplo: `SonarButtonScreen` em [`SonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/SonarIndication.kt) e `MultiColorSonarScreen` em [`MultiColorSonarIndication.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/sonarindication/presentation/component/MultiColorSonarIndication.kt) (Home → Laboratório → Sonar indication). Sem exemplo nos tópicos de Animation ainda; exemplo sugerido: os dois coletores lado a lado, com um registro dos eventos recebidos e do progresso.

---

### 11. [Sênior] Como animar um tipo que a biblioteca não conhece, por exemplo uma classe com raio e ângulo?

**Resposta curta:** com um `TwoWayConverter`: duas funções que convertem o tipo em um vetor de números (`AnimationVector1D` a `AnimationVector4D`) e de volta. O sistema de animação só sabe animar esses vetores; `Dp`, `Offset`, `Color` e os demais tipos prontos têm conversores fornecidos pela biblioteca. Com o conversor, o tipo funciona em `animateValueAsState`, `Animatable` e `updateTransition`.

**Explicação aprofundada:** cada dimensão do vetor é animada de forma independente, com a mesma especificação. Isso define o que é uma boa conversão: os componentes devem ser grandezas que faz sentido interpolar separadamente. Cor é o exemplo clássico: o conversor da biblioteca leva a cor a um espaço de cor pensado para a percepção humana antes de animar, porque interpolar vermelho, verde e azul diretamente pode produzir tons intermediários apagados. Para ângulo, é preciso decidir o caminho (de 350° para 10° passa por 0° ou dá a volta?). Tipos com mais de quatro dimensões, como uma forma, pedem outra abordagem: animar um progresso de 0 a 1 e interpolar o objeto a partir dele.

**Follow-ups prováveis:**
- *E o limite de precisão?* → ao criar o `Animatable` do tipo, informe um `visibilityThreshold` coerente com as unidades (pergunta 3).
- *Posso animar um `String`?* → não por interpolação; troca de conteúdo é caso de `AnimatedContent` ou `Crossfade`.

**O que diferencia uma resposta staff:** perceber quando o problema não é "animar o tipo", e sim "animar um progresso e derivar o resto", o que costuma ser mais simples e testável.

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`LowLevelAnimationApi.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/lowlevelanimation/presentation/component/LowLevelAnimationApi.kt) (Home → Animation → Low-level animation). Exemplo sugerido: um ponteiro definido por raio e ângulo, animado com `animateValueAsState` e um conversor próprio.

---

### 12. [Staff] Uma tela com várias animações está engasgando. O que você olha primeiro?

**Resposta curta:** **onde** cada valor animado é lido. O Compose tem três fases: Composition (o que mostrar), Layout (medir e posicionar) e Drawing (pintar). Um valor lido no corpo do composable obriga a recompor a cada quadro, e o que mudar segue para layout e desenho. Lido no lambda de `offset { }`, pula a composição e refaz só o posicionamento e o desenho. Lido em `graphicsLayer { }` ou `drawBehind { }`, também pula o layout. A primeira correção é levar a leitura para a fase mais tardia possível.

**Explicação aprofundada:** `Modifier.alpha(valor)`, `scale(valor)`, `offset(x = valor.dp)` e `size(valor.dp)` recebem o número pronto, então a leitura acontece na composição. As versões com lambda adiam a leitura. Animar **tamanho** é o caso mais caro: muda o layout dos vizinhos a cada quadro; quando o design aceita, animar escala na camada gráfica dá efeito parecido sem remedir. O app tem um exemplo vivo da leitura na composição fora desta categoria: `CustomScaleClickableBox` usa `animateFloatAsState` e passa o valor a `Modifier.scale(scale)`. Depois da leitura, o que investigar: trabalho pesado no desenho (alocação por quadro, sombras e desfoques grandes), muitas camadas gráficas, e se o engasgo vem mesmo da animação ou de outra coisa na thread principal.

**Follow-ups prováveis:**
- *Como medir?* → contagem de recomposições no Layout Inspector para a primeira hipótese; rastreamento de sistema (Perfetto) para ver o tempo de cada quadro; Macrobenchmark com métrica de tempo de quadro para comparar antes e depois e proteger contra regressão.
- *Em que aparelho?* → num de entrada, com build de release. Build de depuração distorce o resultado.

**O que diferencia uma resposta staff:** pedir medição antes e depois em vez de aplicar receitas, e transformar o resultado em orçamento verificado no CI para as telas críticas.

🛠️ Exemplo: sem exemplo no app ainda nos tópicos de Animation. Código relacionado: `CustomScaleClickableBox` em [`CustomScaleClickableBox.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/clickable/presentation/component/CustomScaleClickableBox.kt) (Home → Gestures → Clickable). Exemplo sugerido: a mesma animação com leitura na composição e com leitura no desenho, cada versão com um contador de recomposições na tela.

---

### 13. [Sênior] Como usar um vetor animado (`AnimatedVectorDrawable`) no Compose?

**Resposta curta:** carregue o recurso com `AnimatedImageVector.animatedVectorResource(R.drawable.…)` e crie o pintor com `rememberAnimatedVectorPainter(imagem, atEnd)`. O booleano `atEnd` é o estado: quando muda, o pintor anima do início ao fim, ou de volta. O pintor vai num `Image` ou `Icon`. A API fica no artefato `androidx.compose.animation:animation-graphics`, que o projeto ainda não declara, e tem sido marcada como experimental (`ExperimentalAnimationGraphicsApi`); confira na versão que for usar.

**Explicação aprofundada:** o modelo é de dois estados (início e fim) dirigidos por estado, o que combina com ícones que alternam (menu ↔ fechar, reproduzir ↔ pausar, marcar ↔ desmarcar). O arquivo XML é o mesmo formato usado com Views; ferramentas como o Shape Shifter ajudam a produzi-lo. Para transformar um desenho em outro, os dois caminhos precisam ter a mesma sequência de comandos. O que o modelo não cobre bem: animação contínua, sequência com vários estados, controle do progresso por gesto. Teste cada arquivo no Compose antes de assumir paridade com a implementação de Views.

**Follow-ups prováveis:**
- *Acessibilidade?* → `contentDescription` deve descrever o **estado ou a ação atual** ("Pausar"/"Reproduzir"), e mudar junto com o ícone.
- *E um `VectorDrawable` estático animado por código?* → a versão de `rememberVectorPainter` que recebe conteúdo permite declarar `Group` e `Path` e animar suas propriedades (rotação, escala, cor) com as APIs normais.

**O que diferencia uma resposta staff:** pesar o risco de depender de uma API experimental num componente base e isolar o uso atrás de um componente do design system.

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`AnimatedVectorImages.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/animatedvector/presentation/component/AnimatedVectorImages.kt) só tem um link (Home → Animation → Animated vector). Exemplo sugerido: um botão reproduzir/pausar com `rememberAnimatedVectorPainter`, alternando `atEnd` no clique.

---

### 14. [Staff] Vetor animado, Lottie ou animação escrita em código: como você decide?

**Resposta curta:** pelo tipo de conteúdo e por quem o mantém. **Vetor animado:** ícones pequenos de dois estados; sem biblioteca de terceiros; arquivo pequeno. **Lottie** (biblioteca que reproduz animações exportadas do After Effects): ilustrações complexas feitas por um time de motion design; custa uma dependência, o tamanho dos arquivos e o trabalho de reprodução em tempo de execução. **Código** (`Canvas`, `graphicsLayer`, APIs de animação): movimento que reage a estado, gesto ou dado (gráficos, progresso, transições de layout); máximo controle, e o custo é ser código a manter.

**Explicação aprofundada:** perguntas que decidem. A animação precisa reagir a tema (cores dinâmicas, modo escuro), tamanho de fonte ou direção do texto? Código e vetor herdam isso com naturalidade; em Lottie é preciso configurar. Quem altera, engenharia ou design? Se for design, um formato exportável evita que cada ajuste vire tarefa de engenharia. Qual o impacto no tamanho do app e no tempo de carregamento? Arquivos de animação grandes podem ser baixados sob demanda. Aparece em lista com muitos itens ao mesmo tempo? Então o custo por instância manda. E o que é mostrado quando o usuário desliga animações (pergunta 15)? Toda opção precisa de um quadro estático aceitável.

**Follow-ups prováveis:**
- *Como evitar regressão de tamanho e desempenho?* → orçamento de tamanho por arquivo verificado no CI e revisão de desempenho para animações em telas críticas.
- *E transformação de formas (morph)?* → para formas geométricas, o Compose tem suporte em código (`Morph`, da biblioteca `androidx.graphics:graphics-shapes`, que o projeto já declara).

**O que diferencia uma resposta staff:** decidir com critérios escritos e acordados com design, incluindo custo de manutenção e de tamanho, em vez de caso a caso.

🛠️ Exemplo: sem exemplo no app ainda; anotação em [`AnimatedVectorImages.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/animatedvector/presentation/component/AnimatedVectorImages.kt) (Home → Animation → Animated vector). Exemplo sugerido: o mesmo ícone "marcar como concluído" feito como vetor animado e em código com `Canvas`, lado a lado.

---

### 15. [Staff] O usuário ativou "remover animações" nas configurações de acessibilidade. O que acontece com as animações do Compose e o que o app precisa garantir?

**Resposta curta:** a opção zera a escala de duração das animações do sistema. O Compose a lê e a coloca no contexto das corrotinas (`MotionDurationScale`), e as APIs padrão a respeitam: com escala zero, a animação vai para o valor final no quadro seguinte. O app precisa garantir que o **estado final** esteja correto e completo sem depender do percurso, e que nenhum código próprio ignore a escala.

**Explicação aprofundada:** onde isso quebra. (1) Lógica presa à animação: conteúdo que só aparece "no meio", ou uma etapa que espera um `delay` calculado em vez do fim da animação. (2) Laços próprios com `withFrameNanos` que calculam o tempo sem aplicar a escala (pergunta 8). (3) Conteúdo de terceiros (Lottie, vídeo em repetição): confira como cada biblioteca reage. (4) Animações infinitas: com escala zero, `rememberInfiniteTransition` pula para o valor final e fica parada ali; um indicador de carregamento precisa continuar compreensível assim, por exemplo com texto. Motivo para levar a sério: movimento excessivo causa desconforto físico em parte dos usuários; é requisito de acessibilidade, não preferência estética.

**Follow-ups prováveis:**
- *Como testar?* → rodar os fluxos principais com a escala em zero (opções de desenvolvedor ou comando do `adb`) e, em teste automatizado, fornecer uma `MotionDurationScale` com `scaleFactor = 0f` pelo `effectContext` da regra de teste e verificar o estado final.
- *Reduzir é o mesmo que remover?* → não necessariamente: uma opção de produto é trocar deslocamentos grandes por transições de opacidade, mantendo a noção de mudança sem o movimento.

**O que diferencia uma resposta staff:** incluir "funciona com animações desligadas" na definição de pronto e centralizar a decisão (uma função do design system que devolve a especificação certa conforme a preferência).

🛠️ Exemplo: sem exemplo no app ainda. Exemplo sugerido: uma tela que mostra a escala de duração atual e a mesma transição em duas versões (padrão e alternativa reduzida).

---

### 16. [Staff] Como você testa animações sem testes instáveis?

**Resposta curta:** controlando o relógio. No teste de UI do Compose: `mainClock.autoAdvance = false`, disparar a mudança, avançar com `advanceTimeBy(ms)` ou `advanceTimeByFrame()` e verificar em instantes conhecidos. Nada de `Thread.sleep`. E verificar o **contrato** (estado final, interrupção, escala zero), não cada pixel do caminho.

**Explicação aprofundada:**

```kotlin
@get:Rule val rule = createComposeRule() // androidx.compose.ui.test.junit4.v2

@Test fun invertidoNoMeio_terminaNoInicio() {
    var expanded by mutableStateOf(false)
    rule.setContent { AnimatedSquare(expanded) } // tween de 300 ms
    rule.mainClock.autoAdvance = false

    rule.runOnUiThread { expanded = true }
    rule.mainClock.advanceTimeBy(150)            // no meio do caminho
    rule.runOnUiThread { expanded = false }

    rule.mainClock.autoAdvance = true
    rule.waitForIdle()
    rule.onNodeWithTag("square").assertLeftPositionInRootIsEqualTo(0.dp)
}
```

- **Estado final:** a verificação mais barata e a mais importante; com avanço automático, `waitForIdle()` espera as animações finitas terminarem.
- **Meio do caminho:** com `tween`, dá para verificar um instante, com tolerância de um quadro (o relógio avança em quadros). Com mola, afirme propriedades: está entre início e fim, terminou.
- **Animação infinita:** com avanço automático, o ambiente de teste cancela as criadas pelas APIs do Compose (`rememberInfiniteTransition`, `infiniteRepeatable`). Um laço próprio com `withFrameNanos` não passa por essa regra e impede a tela de ficar ociosa. Para testar um ciclo infinito, use o relógio manual.
- **Lógica:** a regra de decisão de um gesto (pergunta 9) testa-se como função pura, sem UI.

**Follow-ups prováveis:**
- *Captura de tela de animação?* → quadros em instantes fixos com relógio manual; nunca "uma captura depois de um tempo".
- *Por que a regra do pacote `v2`?* → a anterior está obsoleta no Compose 1.13. A nova enfileira as corrotinas em vez de executá-las na hora, então testes que dependiam de execução imediata precisam de sincronização explícita.
- *E o desempenho?* → teste funcional não mede fluidez; isso é Macrobenchmark com métrica de tempo de quadro, em aparelho real.

**O que diferencia uma resposta staff:** separar o que é contrato (estado final, interrupção, respeito à escala de duração) do que é detalhe estético, e só automatizar o contrato.

🛠️ Exemplo: sem exemplo no app ainda (não há testes para os tópicos de Animation). Exemplo sugerido: o teste acima aplicado ao quadrado com `tween` da pergunta 1.

---

### 17. [Staff] Como você padronizaria movimento num design system usado por dezenas de times?

**Resposta curta:** com **tokens de movimento**: um conjunto pequeno de especificações nomeadas pelo papel (rápida, padrão, lenta; espacial ou de efeito; entrada ou saída), expostas pelo tema. As telas pedem "a mola espacial padrão" e nunca escrevem números de rigidez, duração ou curva.

**Explicação aprofundada:** os tokens resolvem três problemas. Consistência: a mesma ação se move igual em todo o app. Evolução: mudar o caráter do movimento vira alteração num lugar. Acessibilidade e desempenho: a função que entrega a especificação pode considerar a preferência de movimento reduzido (pergunta 15) ou a classe do aparelho. O Material 3 oferece isso no tema com `MotionScheme`: três velocidades (`fast`, `default`, `slow`) para dois papéis, espacial (posição, tamanho) e de efeito (cor, opacidade), nas variantes `standard()` e `expressive()`. Na 1.5.0 a interface não tem marca de experimental. Na prática: os tokens moram junto de cores e tipografia; componentes do design system já vêm animados; uma verificação estática sinaliza `tween(` e `spring(` com números literais fora do design system; e a especificação é a mesma para as outras plataformas, com tabela de equivalência para as molas.

**Follow-ups prováveis:**
- *Quantos tokens?* → poucos; se cada caso especial vira token, a padronização se perde.
- *Como migrar um app com centenas de animações avulsas?* → inventário por análise estática, mapeamento para os tokens mais próximos, migração por módulo, com revisão de design nos fluxos principais.

**O que diferencia uma resposta staff:** tratar movimento como parte do sistema (tokens, dono, governança, métrica de adoção) e não como acabamento de cada tela.

🛠️ Exemplo: sem exemplo no app ainda. Exemplo sugerido: um objeto `ShowcaseMotion` em `core/designsystem` com três molas e duas curvas nomeadas, usado pelos exemplos de Spring e Easing.

---

### 18. [Staff] Code review: selo animado. O que está errado?

```kotlin
@Composable
fun CounterBadge(count: Int, expanded: Boolean) {
    val offsetX = Animatable(0f)

    LaunchedEffect(Unit) {
        offsetX.animateTo(
            targetValue = if (expanded) 120f else 0f,
            animationSpec = tween(durationMillis = 300, easing = LinearEasing),
        )
    }

    val scale by animateFloatAsState(
        targetValue = if (count > 0) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.2f, stiffness = 50f),
    )

    Box(
        Modifier
            .offset(x = offsetX.value.dp)
            .scale(scale),
    ) {
        Text("$count")
    }
}
```

**Problemas:**
1. `Animatable(0f)` sem `remember`: cada recomposição cria um objeto novo, começando em 0. Como o valor é lido na composição, a própria animação provoca a recomposição que descarta o objeto animado (pergunta 7).
2. `LaunchedEffect(Unit)` capturando `expanded`: o efeito roda uma vez; quando `expanded` muda, nada anima (a chave deve ser o que dispara a animação).
3. Leituras na composição: `offset(x = offsetX.value.dp)` e `scale(scale)` recompõem o selo a cada quadro (pergunta 12).
4. `tween` com `LinearEasing` para um movimento dirigido por estado: aparência mecânica e quebra de ritmo se `expanded` alternar no meio (perguntas 1 e 6).
5. Mola com muito quique e rigidez muito baixa indo para 0: a escala fica negativa por alguns quadros (o conteúdo aparece espelhado) e a animação demora a terminar (perguntas 3 e 4).

Detalhes menores: faltam `label` nas animações e o parâmetro `modifier`.

**Versão corrigida:**

```kotlin
@Composable
fun CounterBadge(
    count: Int,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val offsetX by animateDpAsState(
        targetValue = if (expanded) 120.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "badgeOffset",
    )
    val scale by animateFloatAsState(
        targetValue = if (count > 0) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "badgeScale",
    )

    Box(
        modifier
            .offset { IntOffset(offsetX.roundToPx(), 0) }           // leitura no layout
            .graphicsLayer { scaleX = scale; scaleY = scale },      // leitura no desenho
    ) {
        Text("$count")
    }
}
```

Como só há "ir para o alvo quando o estado muda", `animate*AsState` basta e elimina o `Animatable` e o `LaunchedEffect` (o nível mais alto que resolve, pergunta 7). As molas viriam dos tokens do design system (pergunta 17). Se o design quiser quique na **entrada** do selo, a especificação pode depender da direção: com quique ao aparecer, sem quique ao sumir.

🛠️ Exemplo: sem exemplo no app ainda. Exemplo sugerido: o `CounterBadge` nas duas versões, com um contador de recomposições em cada uma e botões para alternar `expanded` e `count` rapidamente.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe a animação de um botão 'favoritar' usado num feed com milhares de itens: o ícone se transforma de contorno em preenchido, cresce com um leve quique, um contador ao lado troca de número, e o usuário pode tocar várias vezes seguidas. Que API de animação você usa em cada parte e por quê, que especificação (mola ou curva) e de onde ela vem, em que fase cada valor é lido, o que acontece com animações desligadas no sistema, e que testes e medições você exige antes de liberar para todos os usuários?"*
