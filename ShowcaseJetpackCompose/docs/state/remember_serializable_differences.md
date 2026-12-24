# 🔄 Comparativo: remember vs rememberSaveable vs rememberSerializable

Para entender a diferença entre eles, precisamos olhar para **quando** os dados são limpos da
memória do Android. Embora todos os três possam gerenciar um `mutableStateOf`, eles reagem de formas
totalmente diferentes aos eventos do ciclo de vida do aplicativo.

## 📊 Tabela Comparativa

| Recurso                    | Sobrevive à Recomposição? | Sobrevive à Rotação de Tela? (Mudança de Configuração) | Sobrevive à Morte do Processo? (App em 2º plano) | Suporta Objetos Complexos nativamente? |
|:---------------------------|:-------------------------:|:------------------------------------------------------:|:------------------------------------------------:|:--------------------------------------:|
| **`remember`**             |          🟢 Sim           |                         ❌ Não                          |                      ❌ Não                       |                 🟢 Sim                 |
| **`rememberSaveable`**     |          🟢 Sim           |                         🟢 Sim                         |                      🟢 Sim                      | ❌ Não (Exige `Parcelable` ou `Saver`)  |
| **`rememberSerializable`** |          🟢 Sim           |                         🟢 Sim                         |                      🟢 Sim                      |      🟢 Sim (Via `@Serializable`)      |

---

## 🔍 Entendendo os Limites de Cada Um

### 1. Por que o `remember` não serve para persistência?

O `remember` guarda o dado apenas na memória da árvore de composição atual do Jetpack Compose. Se a
`Activity` for recriada — como acontece ao **rotacionar a tela** —, a árvore inteira é destruída e
seu modelo complexo volta ao valor inicial. Ele serve apenas para estados rápidos e efêmeros locais.

### 2. Por que o `rememberSaveable` falha com modelos complexos sozinho?

O `rememberSaveable` salva os dados no `Bundle` do Android (o mecanismo nativo do sistema
operacional para restaurar telas). O `Bundle` só aceita tipos primitivos por padrão (como `String`,
`Int`, `Boolean`).

Se você tentar passar um objeto customizado direto no `rememberSaveable`, o aplicativo vai sofrer um
**Crash em tempo de execução** porque o Android não sabe como desestruturar aquela classe. Para
fazê-lo funcionar com modelos complexos, você é obrigado a:

* Implementar a interface `Parcelable` (usando o plugin `@Parcelize`).
* **Ou** escrever um objeto `Saver` customizado manualmente para mapear a classe propriedade por
  propriedade.

### 3. A Solução do `rememberSerializable`

O `rememberSerializable` funciona como uma ponte inteligente. Sob o capô, ele ainda utiliza o
mecanismo do `rememberSaveable`, mas automatiza a parte burocrática usando o ecossistema
multiplataforma do Kotlin.

Em vez de amarrar seu código ao ecossistema do Android (`Parcelable`/`Bundle`), ele usa o *
*`kotlinx.serialization`** para converter automaticamente sua classe complexa em um formato que o
`Bundle` aceita nativamente (como uma String serializada).

### ✨ Vantagens Práticas:

* **Sem Código Repetitivo:** Basta adicionar a anotação `@Serializable` na sua classe de dados.
* **Segurança de Estado:** O formulário complexo do usuário não vai sumir se ele girar o celular ou
  se o sistema fechar o aplicativo em segundo plano para liberar memória RAM.
