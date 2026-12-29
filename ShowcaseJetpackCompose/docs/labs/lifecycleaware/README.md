# Lifecycle aware

Pasta do código: [`feature/labs/lifecycleaware/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/)

## Objetivo

Entender o que é um componente *lifecycle-aware*, que problema ele resolve e quando usar um. O lab parte de dois componentes do projeto, [`ComponentLifecycleAware.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/ComponentLifecycleAware.kt) e [`CollectEffect.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/CollectEffect.kt), mostra onde eles falham e traz uma versão melhorada de cada um. Também dá um caso de uso real para cada `Lifecycle.State`, com `LocationManager` e mapa.

O passo a passo está no [**GUIA.md**](GUIA.md).

## Como abrir

- **Home → Laboratório → Lifecycle aware** → um dos cinco exemplos da galeria.
- Activity (na lista de Activities do tópico): "Location Map".
- Para o Google Maps, defina `google.maps.key=<sua chave>` no `local.properties` (fora do Git) e recompile. Sem a chave, a tela avisa; o MapLibre não precisa de chave.

## O que tem

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Lifecycle State Order | `LifecycleStateOrderSample` | [`LifecycleStateOrderSample.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleStateOrderSample.kt) |
| Lifecycle Events | `LifecycleEventsSample` | [`LifecycleEventsSample.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleEventsSample.kt) |
| Component Lifecycle Aware | `ComponentLifecycleAwareSample` | [`ComponentLifecycleAwareSample.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/ComponentLifecycleAwareSample.kt) |
| Original Vs Improved | `OriginalVsImprovedSample` | [`OriginalVsImprovedSample.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/OriginalVsImprovedSample.kt) |
| Collect Effect | `CollectEffectSample` | [`CollectEffectSample.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/CollectEffectSample.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `LocationMapActivity` | [`LocationMapActivity.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/screen/LocationMapActivity.kt) |

- Versões melhoradas (`LifecycleAwareEffect`, `LifecycleAwareCollectEffect`): [`ImprovedLifecycleEffects.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/ImprovedLifecycleEffects.kt).
- Ciclo de vida controlado por botões: [`LifecycleSimulator.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleSimulator.kt).
- Localização como fluxo frio: [`LocationManagerRepository.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/data/sensor/LocationManagerRepository.kt).
- Mapas: [`MapLibreLifecycleMap.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/MapLibreLifecycleMap.kt) e [`GoogleLifecycleMap.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/GoogleLifecycleMap.kt), com o repasse de eventos em [`LifecycleForwarder.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/lifecycleaware/presentation/component/LifecycleForwarder.kt).

## O que observar

1. **Ordem dos estados** ("Lifecycle State Order"): `DESTROYED` é o último no tempo e o menor na comparação.
2. **Trabalho desperdiçado** ("Component Lifecycle Aware"): em CREATED, o contador do `LaunchedEffect` continua e o outro para.
3. **Valores congelados** ("Original Vs Improved"): mude a versão e passe por CREATED e RESUMED. O original repete a versão 1.
4. **Efeito guardado × perdido** ("Collect Effect"): envie em CREATED e volte para RESUMED. O `Channel` entrega; o `SharedFlow` perdeu.
5. **Um uso por estado** ("Location Map"): a linha do tempo mostra quem liga e desliga. "Remover mapa" percorre ON_PAUSE, ON_STOP e ON_DESTROY com a Activity ainda ativa.

## Pendências e ideias

- As melhorias vivem só no lab: `core/common` não mudou. O GUIA mostra como levá-las para lá.
- O Google Maps foi aberto no emulador com uma chave fictícia: o repasse do ciclo de vida foi conferido; os blocos do mapa, a câmera e o marcador, não.
- `onLowMemory` e `onSaveInstanceState` não são repassados aos mapas.
- Próximo experimento: a mesma tela com `maps-compose`, que cuida do ciclo de vida do mapa do Google.

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **29 a 32** (e a 5, sobre `ComponentLifecycleAware` no relógio).
