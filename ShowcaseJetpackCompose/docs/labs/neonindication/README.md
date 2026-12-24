# Neon indication

Pasta do código: [`feature/labs/neonindication/`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/)

## Objetivo

Entender as três peças da API `Modifier.Node` com o menor exemplo possível de desenho: a função de extensão (`Modifier.circle`), o `ModifierNodeElement` (`CircleElement`) e o nó que desenha (`CircleNode`, um `DrawModifierNode`). O arquivo é quase todo comentário explicando o papel de cada peça, quando `create()` e `update()` são chamados e por que o elemento é um `data class`.

Apesar do nome do lab e do arquivo (`NeonBorderIndication.kt`), **o código ainda não tem `Indication` nem efeito neon**: desenha um círculo azul. O nome registra aonde o estudo queria chegar.

## Como abrir

**Home → Laboratório → Neon indication** → "Draw Modifier Node". Não há Activity.

## O que tem

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Draw Modifier Node | `DrawModifierNodeSample` | [`NeonBorderIndication.kt`](../../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/neonindication/presentation/component/NeonBorderIndication.kt) |

## O que observar

1. **Elemento × nó**: `CircleElement` é recriado a cada recomposição e comparado por `equals`; `CircleNode` é criado uma vez (`create()`) e só recebe `update()` quando o elemento muda.
2. **`draw()` sem `drawContent()`**: o nó não desenha o conteúdo da `Box`. Ponha um `Text` dentro da `Box` e veja que ele não aparece; depois chame `drawContent()` antes ou depois do `drawCircle` e compare.
3. **Tamanho**: o raio vem de `size.minDimension / 2f`, o tamanho do nó onde o modifier foi aplicado (a `Box` com `fillMaxSize()`).
4. **Layout Inspector**: `inspectableProperties()` define como o modifier aparece na ferramenta. Aqui o nome está como `"color"`; o esperado é o nome do modifier (`"circle"`).

## Pendências e ideias

- O comentário do arquivo trata `Modifier.drawBehind { }` como API antiga substituída por `Modifier.Node`. Não é: `drawBehind` continua atual. O que `Modifier.Node` substitui é `Modifier.composed { }` (ver pergunta 23).
- O comentário diz que, sem `drawContent()`, o conteúdo "ficaria por baixo/oculto". Na prática ele não é desenhado.
- `inspectableProperties()` usa `name = "color"` em vez de `"circle"`.
- A cor é fixa (`Color.Blue`): `update()` nunca é exercitado. Um botão que troca a cor mostraria o caminho de atualização.
- Para fazer jus ao nome: um `IndicationNodeFactory` que desenha uma borda com brilho ao pressionar, como os do lab [`sonarindication`](../sonarindication/README.md).

## Perguntas relacionadas

[`../02_perguntas_e_respostas.md`](../02_perguntas_e_respostas.md): perguntas **22 a 24**.
