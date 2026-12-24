# State — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Pratique no app (**Home → State**): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4, Lifecycle 2.11. Este documento não traz medições: onde um número seria necessário, a resposta diz como medir.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | O que o `remember` guarda e quando ele perde o valor? | Sênior | `RememberProfileScreen` |
| 2 | `remember` × `rememberSaveable` × `rememberSerializable` × `SavedStateHandle` × `ViewModel` | Sênior | `RememberSerializableProfileScreen` |
| 3 | O exemplo "Remember Profile" sobrevive à rotação. Por quê? | Sênior | `RememberProfileScreen` |
| 4 | O que o `rememberSerializable` exige e o que ele faz por baixo? | Sênior | `RememberSerializableProfileScreen` |
| 5 | Sincronizar um estado com outro via `LaunchedEffect` é aceitável? | Staff | `RememberSerializableProfileScreen` |
| 6 | Morte de processo: como reproduzir, testar e o que cabe no estado salvo? | Staff | `SimpleProfileViewModelSaverScreen` |
| 7 | `SavedStateHandle` com `TextFieldState`: `snapshotFlow` manual × delegate `saveable` | Sênior | `SimpleProfileViewModelScreen` |
| 8 | O que é `derivedStateOf` e que problema ele resolve? | Sênior | `CartComponent` |
| 9 | Quando **não** usar `derivedStateOf`? | Sênior | `RememberProfileScreen` |
| 10 | `derivedStateOf` × `remember(chave)` × cálculo direto | Sênior | `CartComponent` |
| 11 | Como tornar um composable ciente do ciclo de vida? | Sênior | `StateConditionedComponent` |
| 12 | Como funciona o sistema de snapshots? | Sênior | sem exemplo no app ainda |
| 13 | Escrever estado fora da thread principal e atualizar vários estados de uma vez | Staff | sem exemplo no app ainda |
| 14 | `SnapshotStateList`/`SnapshotStateMap` × `MutableState<List>` | Sênior | `CartComponent` |
| 15 | "`SnapshotStateMap` recompõe só o item que mudou": é verdade? | Staff | `CartComponent` |
| 16 | O que é `snapshotFlow` e quando ele emite? | Sênior | `ProfileScreen` |
| 17 | O que é estabilidade e o que muda com strong skipping? | Sênior | `CartComponent` |
| 18 | `List<Product>` como parâmetro: problema ou não? | Staff | `CartComponent` |
| 19 | Como diagnosticar recomposição em excesso e impedir regressão? | Staff | sem exemplo no app ainda |
| 20 | `stateIn(WhileSubscribed(5000))` + `collectAsStateWithLifecycle`: o que cada peça faz? | Sênior | `SimpleClockComponent` |
| 21 | `mutableStateOf` no ViewModel ou `StateFlow`? | Staff | `ProfileScreen` |
| 22 | Evento único (navegar, snackbar): estado ou canal? | Staff | `CollectEffect` |
| 23 | MVVM ou MVI: como decidir? | Staff | sem exemplo no app ainda |
| 24 | Onde deve morar cada estado de uma tela? | Staff | os quatro exemplos de perfil |
| 25 | Code review: carrinho de compras | Staff | `CartComponent` |

---

### 1. [Sênior] O que o `remember` guarda e quando ele perde o valor?

**Resposta curta:** `remember` guarda um objeto na **composição** (a árvore que o Compose mantém em memória), na posição em que foi chamado. O valor sobrevive a recomposições e é descartado quando aquele ponto sai da composição ou quando a `Activity` é recriada. Ele não sobrevive a mudança de configuração (rotação, tema, idioma) nem à morte do processo.

**Explicação aprofundada:** o valor fica associado à posição da chamada no código (a "chave posicional"). Três situações o descartam: (1) o composable sai da árvore (um `if` que vira falso, um item de lista que rola para fora); (2) uma chave de `remember(chave)` muda; (3) a composição inteira é destruída. `remember { mutableStateOf(x) }` junta duas coisas diferentes: `mutableStateOf` cria um estado **observável** (ler registra dependência, escrever invalida quem leu) e `remember` só evita que esse objeto seja recriado a cada recomposição. Sem `remember`, o estado nasce de novo a cada passada e a tela "não muda".

**Follow-ups prováveis:**
- *Um item de `LazyColumn` perde o `remember` ao rolar?* → sim, quando o item sai da composição. Por isso estado de item vai para `rememberSaveable` (a lista guarda por chave do item) ou sobe para quem é dono da lista.
- *O que é `RememberObserver`?* → interface que avisa o objeto lembrado quando ele entra e sai da composição (`onRemembered`, `onForgotten`, `onAbandoned`); é como `DisposableEffect` e os escopos de corrotina se limpam.

**O que diferencia uma resposta staff:** separar "tempo de vida" de "observabilidade" e perguntar primeiro **quem é o dono** do dado antes de escolher a API.

🛠️ Exemplo: `RememberProfileScreen` em [`RememberComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/remember/presentation/component/RememberComponent.kt) (Home → State → Remember → Remember Profile).

---

### 2. [Sênior] Qual a diferença entre `remember`, `rememberSaveable`, `rememberSerializable`, `SavedStateHandle` e guardar no `ViewModel`?

**Resposta curta:** a diferença é **a que evento cada um sobrevive** e **onde o dado fica**. `remember` fica só na composição. `rememberSaveable` e `rememberSerializable` gravam no estado salvo da `Activity` (o `Bundle`) e voltam após rotação e morte de processo. Um campo comum do `ViewModel` sobrevive à rotação, mas não à morte de processo. `SavedStateHandle` é o estado salvo visto de dentro do `ViewModel`.

**Explicação aprofundada:**

| Onde | Recomposição | Rotação | Morte de processo | Formato aceito |
|---|---|---|---|---|
| `remember` | sim | não | não | qualquer objeto |
| `rememberSaveable` | sim | sim | sim | o que cabe num `Bundle`, `Parcelable` ou um `Saver` |
| `rememberSerializable` | sim | sim | sim | classe `@Serializable` (kotlinx.serialization) |
| campo do `ViewModel` | sim | sim | não | qualquer objeto |
| `SavedStateHandle` | sim | sim | sim | o que cabe num `Bundle` (ou `Saver` com o delegate `saveable`) |

"Morte de processo" aqui é o sistema matar o app em segundo plano para liberar memória e recriá-lo quando o usuário volta. Não inclui o usuário remover o app da lista de recentes ou forçar a parada: nesses casos o estado salvo é descartado de propósito. O que precisa sobreviver a isso é dado persistente (banco, DataStore), não estado de UI.

**Follow-ups prováveis:**
- *`rememberSaveable` com `data class` simples funciona?* → só se ela for `Parcelable` ou se você passar um `Saver`. Caso contrário, falha em tempo de execução ao registrar o valor.
- *E `rememberSaveable` dentro de um destino de navegação?* → o estado é guardado por entrada da pilha. No app, o `rememberSaveableStateHolderNavEntryDecorator` do Navigation 3 faz isso em `AppNavigation.kt`.

**O que diferencia uma resposta staff:** dizer que a escolha é uma decisão de **produto** (o que o usuário espera reencontrar ao voltar) e de **custo** (tamanho do estado salvo), e que a regra deveria estar escrita num guia do time, com teste de restauração para as telas críticas.

🛠️ Exemplo: `RememberSerializableProfileScreen` em [`RememberSerializableComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/component/RememberSerializableComponent.kt) (Home → State → rememberSerializable → Remember Serializable Profile). Nota de estudo: [`remember_serializable_differences.md`](remember_serializable_differences.md).

---

### 3. [Sênior] O exemplo "Remember Profile" usa só `remember`, mas o texto digitado volta depois de girar o aparelho. Por quê?

**Resposta curta:** porque os campos usam `rememberTextFieldState`, que **já é salvável**: por dentro ele usa `rememberSaveable` com `TextFieldState.Saver`. O único `remember` puro da tela guarda um `derivedStateOf`, que é recalculado a partir dos campos restaurados. O exemplo, portanto, não mostra a perda de estado que o nome sugere.

**Explicação aprofundada:** em `RememberComponent.kt`, `stateProfileName` e `stateProfileAge` vêm de `rememberTextFieldState(initialText = "")`. O `profile` é `remember { derivedStateOf { UserProfile(...) } }`: depois da rotação, o `derivedStateOf` é criado de novo e lê os textos já restaurados. Para **ver** `remember` perdendo o valor, o exemplo precisaria de um estado que não seja salvável, como `remember { mutableStateOf(0) }` num contador ou `remember { TextFieldState() }`.

**Follow-ups prováveis:**
- *Como você descobriria isso sem ler o código-fonte da biblioteca?* → girando o aparelho e, depois, ativando "Não manter atividades" nas opções do desenvolvedor: se o texto volta, alguém está salvando.
- *`TextFieldState.Saver` guarda o quê?* → o texto e a seleção (posição do cursor), o que um `String` salvo à mão não guarda.

**O que diferencia uma resposta staff:** notar que um exemplo didático que não falha quando deveria ensina o conceito errado, e propor o par "versão que perde × versão que mantém" lado a lado.

🛠️ Exemplo: `RememberProfileScreen` em [`RememberComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/remember/presentation/component/RememberComponent.kt) (Home → State → Remember → Remember Profile).

---

### 4. [Sênior] O que o `rememberSerializable` exige e o que ele faz por baixo?

**Resposta curta:** ele é um `rememberSaveable` cujo conversor é gerado pelo kotlinx.serialization. Exige a classe anotada com `@Serializable` e o plugin de serialização no build. Em troca, dispensa `@Parcelize` e `Saver` escrito à mão, e funciona em código multiplataforma.

**Explicação aprofundada:** o projeto usa a forma que devolve um `MutableState`: `var profile by rememberSerializable { mutableStateOf(UserProfile(...)) }`, com `UserProfile` anotado com `@Serializable`. O serializador é resolvido pelo tipo. O objeto é codificado no estado salvo da plataforma (no Android, o `Bundle`) pelo suporte de serialização da biblioteca `androidx.savedstate`. A nota [`remember_serializable_differences.md`](remember_serializable_differences.md) descreve o formato como "uma String serializada"; pelo que conheço da API, a codificação é feita campo a campo no próprio estado salvo, não em texto. Vale conferir no código-fonte da versão em uso antes de afirmar isso numa entrevista.

O que continua valendo: o limite de tamanho do estado salvo (pergunta 6), e a **compatibilidade entre versões do app**. O estado salvo pode ser restaurado por uma versão mais nova do app (atualização enquanto o app está em segundo plano). Renomear ou remover um campo de uma classe `@Serializable` pode fazer a restauração falhar.

**Follow-ups prováveis:**
- *Quando ainda usar `Saver` manual?* → quando o tipo não é seu (uma classe de biblioteca), quando só parte do objeto deve ser salva, ou quando o objeto contém algo que não é dado (um `MapView`, um `TextFieldState`).
- *E classes seladas ou polimórficas?* → dependem da configuração de serialização (o parâmetro de configuração da função); teste a restauração.

**O que diferencia uma resposta staff:** tratar o estado salvo como um **formato persistido com versão**: campos novos com valor padrão, teste de restauração no CI e fallback para o estado inicial quando a decodificação falha, em vez de crash.

🛠️ Exemplo: `RememberSerializableProfileScreen` em [`RememberSerializableComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/component/RememberSerializableComponent.kt) (Home → State → rememberSerializable → Remember Serializable Profile).

---

### 5. [Staff] Nesse mesmo exemplo, um `LaunchedEffect` copia o texto dos campos para o `profile`. Isso é aceitável?

**Resposta curta:** não como padrão. O `profile` é **derivado** dos dois campos, então guardá-lo num segundo estado cria duas fontes da verdade. O `LaunchedEffect` só roda depois que a composição é aplicada, logo a tela passa por um quadro com `profile` desatualizado e recompõe de novo. E o `rememberSerializable` fica redundante: os campos já são salvos pelo `rememberTextFieldState`.

**Explicação aprofundada:** em `RememberSerializableComponent.kt`:

```kotlin
var profile by rememberSerializable { mutableStateOf(UserProfile(...)) }

LaunchedEffect(stateProfileName.text.toString(), stateProfileAge.text.toString()) {
    profile = UserProfile(name = ..., age = ...)
}
```

Problemas: (1) estado duplicado, que pode divergir; (2) cada tecla custa duas composições (uma pela mudança do texto, outra pela escrita no `profile`); (3) o mesmo dado é gravado duas vezes no estado salvo; (4) depois de restaurar, o efeito roda e sobrescreve o `profile` restaurado com o valor calculado dos campos, ou seja, a restauração do `profile` nunca foi necessária. A forma correta é derivar: `val profile = UserProfile(name = ..., age = ...)` direto na composição (o cálculo é barato), como a versão com `derivedStateOf` de `RememberComponent.kt` faz na essência.

Para o exemplo demonstrar de fato o `rememberSerializable`, o objeto salvo precisa ser a **fonte** do dado, por exemplo um formulário em que `profile` é editado por botões ou seletores, sem `TextFieldState` por trás.

**Follow-ups prováveis:**
- *Quando um efeito que escreve estado é legítimo?* → quando o destino é **externo** à composição (gravar no `SavedStateHandle`, enviar analytics, chamar uma API) ou quando há trabalho assíncrono no meio (debounce, rede). Copiar estado para estado, não.
- *Como achar esse padrão num código grande?* → procurar `LaunchedEffect` cujo corpo só atribui a um `MutableState`; costuma virar regra de lint do time.

**O que diferencia uma resposta staff:** enunciar a regra geral ("estado derivado se calcula, não se sincroniza") e transformá-la em revisão de código e lint, em vez de corrigir tela por tela.

🛠️ Exemplo: `RememberSerializableProfileScreen` em [`RememberSerializableComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/component/RememberSerializableComponent.kt) (Home → State → rememberSerializable → Remember Serializable Profile).

---

### 6. [Staff] Morte de processo: como você reproduz, testa e decide o que cabe no estado salvo?

**Resposta curta:** reproduzo colocando o app em segundo plano e matando o processo (`adb shell am kill <pacote>`), ou com a opção "Não manter atividades" (que recria a `Activity`, mas não o processo). Testo com `StateRestorationTester` nos testes de UI do Compose e com `SavedStateHandle` construído à mão nos testes de `ViewModel`. No estado salvo entra só o mínimo para reconstruir a tela: ids, texto digitado, posição de rolagem, seleção.

**Explicação aprofundada:** o estado salvo viaja pelo Binder (o mecanismo de comunicação entre processos do Android), cujo buffer de transações é limitado a 1 MB por processo, compartilhado entre todas as transações em andamento. A documentação do Android recomenda manter o estado salvo bem abaixo disso (fala em menos de 50 KB). Passar do limite causa `TransactionTooLargeException`, que aparece como crash ao ir para segundo plano. Listas de itens, imagens e respostas de rede **não** entram: guarda-se a chave (id, consulta, página) e recarrega-se do repositório ou do cache em disco.

Três níveis de teste: (1) `ViewModel`: criar `SavedStateHandle(mapOf("profile_name" to "Ana"))` e verificar o estado inicial; (2) composable: `StateRestorationTester(composeTestRule)` com `emulateSavedInstanceStateRestore()`; (3) fim a fim: teste instrumentado que mata o processo, mais raro e mais lento.

**Follow-ups prováveis:**
- *"Não manter atividades" é igual a morte de processo?* → não. Ela destrói a `Activity`, mas o processo, os singletons e a memória estática continuam. Bugs de singleton vazio só aparecem matando o processo.
- *Como saber em produção?* → taxa de `TransactionTooLargeException` no relatório de crashes, e um evento de analytics "tela restaurada do estado salvo" para medir quanto isso acontece.

**O que diferencia uma resposta staff:** dar o caminho de **prevenção em escala**: orçamento de tamanho do estado salvo por tela, teste de restauração obrigatório para fluxos com formulário (cadastro, pagamento) e monitoramento do crash por versão.

🛠️ Exemplo: `SimpleProfileViewModelSaverScreen` em [`SimplifyUiStateProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/SimplifyUiStateProfileScreen.kt) (Home → State → rememberSerializable → Simple Profile View Model Saver). Compare com `ProfileScreen` (Home → State → rememberSerializable → Profile), cujo `ProfileViewModel` não usa `SavedStateHandle` e por isso perde o texto na morte de processo.

---

### 7. [Sênior] Para guardar um `TextFieldState` no `ViewModel` com `SavedStateHandle`, qual a diferença entre observar com `snapshotFlow` e usar o delegate `saveable`?

**Resposta curta:** com `snapshotFlow` você observa o texto e grava uma `String` no `SavedStateHandle` a cada mudança; restaura criando o `TextFieldState` com o texto salvo. Com `savedStateHandle.saveable(saver = TextFieldState.Saver)`, o próprio `SavedStateHandle` chama o `Saver` na hora de salvar: guarda texto **e** seleção, sem corrotina.

**Explicação aprofundada:** `SimplifyUiStateProfileScreen.kt` tem as duas versões.

- `SimpleProfileViewModel`: `snapshotFlow { state.text.toString() }.onEach { savedStateHandle[key] = it }.launchIn(viewModelScope)`. Funciona, mas grava a cada tecla, perde a posição do cursor e depende de uma corrotina viva.
- `SimpleProfileSaverViewModel`: `val nameState: TextFieldState by savedStateHandle.saveable(saver = TextFieldState.Saver) { TextFieldState() }`. A chave é derivada do nome da propriedade. A API é experimental (`@OptIn(SavedStateHandleSaveableApi::class)`), o que conta numa decisão para um time grande.

Nos dois casos o `TextFieldState` fica no `ViewModel`. Isso é aceitável porque ele é um objeto de estado do Compose sem referência a `View` nem a `Context`. O custo é o `ViewModel` passar a depender de `androidx.compose.foundation`.

**Follow-ups prováveis:**
- *`snapshotFlow` no `ViewModel` funciona em teste unitário?* → só se algo enviar as notificações de snapshot. Num app elas são enviadas pela infraestrutura do Compose UI; num teste JVM puro é preciso chamar `Snapshot.sendApplyNotifications()` depois de alterar o estado, senão o fluxo não emite.
- *Renomear a propriedade `nameState` muda algo?* → muda a chave gerada pelo delegate; o estado salvo pela versão anterior não é encontrado. Para estabilidade, passe a chave explícita.

**O que diferencia uma resposta staff:** pesar API experimental contra código próprio, e definir **um** padrão para formulários no time (o estudo completo está em [`../textinput/saved_state_handle_textfieldstate_approaches.md`](../textinput/saved_state_handle_textfieldstate_approaches.md)).

🛠️ Exemplo: `SimpleProfileViewModelScreen` e `SimpleProfileViewModelSaverScreen` em [`SimplifyUiStateProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/SimplifyUiStateProfileScreen.kt) (Home → State → rememberSerializable → Simple Profile View Model / Simple Profile View Model Saver).

---

### 8. [Sênior] O que é `derivedStateOf` e que problema ele resolve?

**Resposta curta:** é um estado calculado a partir de outros estados. Ele guarda o resultado em cache e só avisa quem o lê quando o **resultado** muda, não a cada mudança das entradas. Serve para transformar uma entrada que muda muito numa saída que muda pouco.

**Explicação aprofundada:** o caso clássico é `val showButton by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }`: o índice muda a cada item rolado, o booleano muda duas vezes. Sem `derivedStateOf`, o composable que lê o índice recompõe a cada mudança; com ele, só quando o booleano vira. O cálculo é preguiçoso (roda na leitura) e as dependências são descobertas sozinhas: qualquer estado lido dentro do bloco passa a ser observado. A comparação do resultado usa igualdade estrutural por padrão (`equals`), e a função aceita uma política diferente como parâmetro.

O `derivedStateOf` precisa ser lembrado (`remember { derivedStateOf { } }`) quando criado num composable; sem isso, um objeto novo é criado a cada recomposição e o cache se perde.

**Follow-ups prováveis:**
- *Ele evita que o bloco rode?* → não. O bloco roda sempre que uma entrada muda e alguém lê. O que ele evita é a **invalidação** de quem lê quando o resultado é igual.
- *Posso usar no `ViewModel`?* → sim, sem `remember` (o `ViewModel` já mantém a instância): `val isValid by derivedStateOf { ... }`.

**O que diferencia uma resposta staff:** explicar o custo (um objeto de estado a mais, registro de dependências a cada cálculo) e que a decisão se apoia em medição de recomposições, não em hábito.

🛠️ Exemplo: `productsOrder` em `CartComponent`, em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component). Nota de estudo: [`derivate_state_jetpack_compose.md`](derivate_state_jetpack_compose.md).

---

### 9. [Sênior] Quando **não** usar `derivedStateOf`?

**Resposta curta:** quando a saída muda toda vez que a entrada muda. Nesse caso não há invalidação para economizar e sobra só o custo. Para um cálculo barato, calcule direto na composição; para um cálculo caro que depende de parâmetros, use `remember(chaves)`.

**Explicação aprofundada:** em `RememberComponent.kt`:

```kotlin
val profile by remember {
    derivedStateOf {
        UserProfile(
            name = stateProfileName.text.toString(),
            age = stateProfileAge.text.toString().toIntOrNull(),
        )
    }
}
```

Cada tecla no nome gera um `UserProfile` diferente, então a tela recompõe a cada tecla de qualquer jeito. O `derivedStateOf` só filtra o caso raro em que o texto muda e o objeto resultante é igual (por exemplo, digitar uma letra no campo de idade, que continua resultando em `null`). `val profile = UserProfile(...)` no corpo do composable faz o mesmo com menos peças.

Segunda situação em que ele é a escolha errada: o bloco lê algo que **não** é estado do Compose (um parâmetro comum, uma variável local). O `derivedStateOf` não percebe a mudança e fica com valor velho.

**Follow-ups prováveis:**
- *E se o parâmetro comum entrar como chave do `remember`?* → aí funciona: `remember(threshold) { derivedStateOf { errorCount > threshold } }` recria o derivado quando `threshold` muda.
- *Como provar que ele não ajuda?* → contando recomposições com e sem ele no Layout Inspector, digitando o mesmo texto.

**O que diferencia uma resposta staff:** dar a regra em uma frase ("entrada muda mais que a saída") e apontar o uso por cópia de exemplo como fonte comum de complexidade inútil em revisão de código.

🛠️ Exemplo: `RememberProfileScreen` em [`RememberComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/remember/presentation/component/RememberComponent.kt) (Home → State → Remember → Remember Profile).

---

### 10. [Sênior] Como escolher entre `derivedStateOf`, `remember(chave)` e calcular direto?

**Resposta curta:** cálculo barato: direto. Cálculo caro que depende de **parâmetros**: `remember(parâmetros) { calcular() }`. Cálculo que depende de **estado observável** e cujo resultado muda menos que as entradas, ou que precisa de cache sem que você liste as dependências: `derivedStateOf`.

**Explicação aprofundada:**

| Situação | Ferramenta | Por quê |
|---|---|---|
| `"${p.protocol} • ${p.ip}"` | cálculo direto | custa menos que o cache |
| formatar um payload grande a partir de `packet.id` e `isHex` | `remember(packet.id, isHex) { }` | recalcula só quando a chave muda |
| `firstVisibleItemIndex > 0` | `remember { derivedStateOf { } }` | entrada frequente, saída rara |
| ordenar o conteúdo de um `SnapshotStateMap` | `remember { derivedStateOf { } }` | cache com dependência descoberta sozinha |
| posição animada usada só no desenho | leitura adiada (`Modifier.offset { }`, `graphicsLayer { }`) | pula a composição inteira |

No carrinho do app, `derivedStateOf { cart.entries.toList().sortedBy { it.key.name } }` cai na quarta linha: toda escrita no mapa muda o resultado, então ele não reduz recomposições causadas pelo carrinho. O ganho é não reordenar quando a tela recompõe por **outro** motivo. O comentário do arquivo ("verificar se essa implementação causa muitas recomposições") se responde assim: a ordenação roda uma vez por alteração do mapa, e a lista recompõe a cada alteração porque o resultado de fato mudou.

**Follow-ups prováveis:**
- *`remember(cart)` resolveria?* → não. A instância do mapa é sempre a mesma; a chave não muda quando o conteúdo muda.
- *E ordenar no `ViewModel`?* → é o destino natural quando a lista cresce ou a ordenação tem regra de negócio: sai da thread principal e fica testável sem UI.

**O que diferencia uma resposta staff:** incluir a quinta linha da tabela (adiar a leitura para layout ou desenho), que resolve casos de animação e rolagem melhor que qualquer cache.

🛠️ Exemplo: `CartComponent` em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component).

---

### 11. [Sênior] Como tornar um composable ciente do ciclo de vida da tela?

**Resposta curta:** para **ler** o estado do ciclo de vida como estado do Compose, `lifecycle.currentStateAsState()`. Para **executar** algo enquanto a tela está pelo menos num estado, `repeatOnLifecycle` dentro de um `LaunchedEffect`, ou os efeitos prontos `LifecycleStartEffect`, `LifecycleResumeEffect` e `LifecycleEventEffect`. Para coletar um `Flow` de estado, `collectAsStateWithLifecycle`.

**Explicação aprofundada:** `StateConditionedComponent` lê `currentStateAsState()` e mostra o estado atual; o `ComponentLifecycleAware` (em `core/common`) roda `onStateActive` dentro de `repeatOnLifecycle(minActiveState)`. Três pontos de revisão nesse código:

1. O exemplo está registrado no tópico **derivedStateOf**, mas não usa `derivedStateOf`. O que ele demonstra é estado de ciclo de vida. Os usos reais de `derivedStateOf` do app estão em `RememberComponent.kt` e `SnapshotStateMap.kt`.
2. `ComponentLifecycleAware` captura `onStateActive` direto no `LaunchedEffect(lifecycleOwner)`. Se o chamador passar uma lambda nova numa recomposição, o efeito continua com a antiga. O `CollectEffect`, no mesmo pacote, faz o certo com `rememberUpdatedState`.
3. `minActiveState` não é chave do efeito: mudar o parâmetro não reinicia nada. E `repeatOnLifecycle` não aceita `Lifecycle.State.INITIALIZED` (lança `IllegalArgumentException`), valor que a assinatura permite passar.

No exemplo, o defeito 2 não aparece porque a lambda lê `currentState`, um delegate sobre um `State` lembrado: a leitura acontece na hora da chamada e pega o valor atual.

**Follow-ups prováveis:**
- *Por que não ler `lifecycle.currentState` direto?* → não é observável: o composable não recompõe quando o estado muda.
- *`STARTED` ou `RESUMED`?* → `STARTED` cobre tela visível (inclusive em multi-janela e atrás de um diálogo); `RESUMED` é só quando a tela tem o foco.

**O que diferencia uma resposta staff:** preferir as APIs prontas da biblioteca a um utilitário próprio, e, se o utilitário existir, exigir dele o mesmo cuidado (lambda atualizada, chaves corretas, validação de argumento).

🛠️ Exemplo: `StateConditionedComponent` em [`StateConditionedComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/derivedstate/presentation/component/StateConditionedComponent.kt) (Home → State → derivedStateOf → State Conditioned) e [`ComponentLifecycleAware.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/ComponentLifecycleAware.kt).

---

### 12. [Sênior] Como funciona o sistema de snapshots do Compose?

**Resposta curta:** todo estado do Compose (`mutableStateOf`, `mutableStateListOf`, `mutableStateMapOf`) guarda versões do seu valor. Um **snapshot** é uma visão consistente desses valores num instante. Leituras feitas dentro de um snapshot podem ser observadas; escritas ficam isoladas até o snapshot ser **aplicado**. É assim que o Compose sabe quem leu o quê e o que invalidar.

**Explicação aprofundada:** as peças:

- **Objeto de estado**: mantém uma lista de registros, cada um marcado com o id do snapshot que o escreveu. Ler devolve o registro mais recente visível para o snapshot atual.
- **Observador de leitura**: a composição roda dentro de um snapshot que registra cada estado lido e o associa ao trecho de composição (o escopo de recomposição) que leu. Layout e desenho fazem o mesmo para as suas fases.
- **Snapshot global**: onde caem as escritas feitas fora de um snapshot explícito, como um `onClick`. As mudanças são notificadas aos observadores quando as notificações de aplicação são enviadas; num app, a infraestrutura do Compose UI agenda isso.
- **Aplicação**: quando um snapshot mutável é aplicado, as escritas ficam visíveis para todos de uma vez e os observadores recebem o conjunto de objetos alterados. O recompositor marca os escopos que leram esses objetos e agenda a recomposição para o próximo quadro.

Consequência prática: várias escritas no mesmo quadro geram **uma** recomposição, e a composição nunca enxerga um estado pela metade.

**Follow-ups prováveis:**
- *O que decide se uma escrita invalida?* → a política de mutação. A padrão (`structuralEqualityPolicy`) ignora a escrita de um valor igual ao atual. Existem `referentialEqualityPolicy` e `neverEqualPolicy`.
- *Isso é exclusivo da UI?* → não. `Snapshot.takeSnapshot()`, `Snapshot.withMutableSnapshot { }` e `snapshotFlow` funcionam em qualquer código Kotlin que use o runtime do Compose.

**O que diferencia uma resposta staff:** ligar o mecanismo aos sintomas: "a tela não atualizou" quase sempre é uma leitura que não passou por um objeto de estado (uma `MutableList` comum, um campo `var`), e "recompõe demais" é uma leitura feita num escopo grande demais.

🛠️ Exemplo: sem exemplo no app ainda. [`SnapshotSystem.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotSystem.kt) guarda só os links de estudo.

---

### 13. [Staff] Posso escrever estado do Compose fora da thread principal? E como atualizar vários estados de forma atômica?

**Resposta curta:** pode: os objetos de estado são seguros para acesso por várias threads. Uma escrita vinda de outra thread cai no snapshot global e aparece na próxima composição. Para que um conjunto de escritas apareça junto, envolva-as em `Snapshot.withMutableSnapshot { }`. Para o estado de uma tela, o padrão mais simples continua sendo produzir um valor imutável no `ViewModel` e publicá-lo num `StateFlow`.

**Explicação aprofundada:** dois riscos ao escrever de outra thread. Primeiro, **estados intermediários**: escrever `loading = false` e depois `items = novos` permite que uma composição aconteça entre as duas escritas. `withMutableSnapshot` isola as escritas e as aplica juntas. Segundo, **conflito**: se dois snapshots mutáveis alteram o mesmo objeto, o segundo a aplicar falha, a menos que a política de mutação do estado saiba combinar os valores. Com `withMutableSnapshot`, essa falha vira exceção.

Para `SnapshotStateList` e `SnapshotStateMap`, operações compostas ("se não existe, adiciona") não são atômicas sozinhas: duas threads podem intercalar. Ou se confina a escrita a uma thread (em geral a principal), ou se usa um snapshot mutável.

**Follow-ups prováveis:**
- *Por que então a recomendação comum é escrever estado na thread principal?* → simplicidade: sem conflito e sem estado intermediário visível. O trabalho pesado roda em outro dispatcher; só a publicação do resultado volta para a principal.
- *`MutableStateFlow.update { }` resolve o mesmo problema?* → resolve a atomicidade de **um** valor (comparar e trocar). Por isso um `UiState` imutável único num `StateFlow` dispensa pensar em snapshots.

**O que diferencia uma resposta staff:** escolher o modelo de concorrência **por camada** (estado de tela imutável via `StateFlow`; estado local de UI em snapshot, na thread principal) e documentar a regra, em vez de permitir os dois em qualquer lugar.

🛠️ Exemplo: sem exemplo no app ainda.

---

### 14. [Sênior] Qual a diferença entre `SnapshotStateList`/`SnapshotStateMap` e um `MutableState<List<T>>`?

**Resposta curta:** `mutableStateListOf()` e `mutableStateMapOf()` devolvem coleções **mutáveis e observáveis**: `add`, `remove` e `map[k] = v` já notificam quem leu. Com `MutableState<List<T>>`, a lista é imutável e cada mudança exige atribuir uma lista nova (`list = list + item`). O erro clássico é `mutableStateOf(mutableListOf())` seguido de `.add()`: ninguém é notificado.

**Explicação aprofundada:** no carrinho do app, `val cart = remember { mutableStateMapOf<Product, Int>() }` e `cart[product] = (cart[product] ?: 0) + 1`. A leitura `cart[product]` dentro do item registra a dependência; a escrita invalida. Como escolher:

- **Estado local de UI, alterado por gestos**: `SnapshotStateList`/`Map` é direto e evita copiar a coleção na mão.
- **Estado que vem do `ViewModel`**: lista imutável dentro de um `UiState` num `StateFlow`. Fica fácil de testar e de comparar, e não expõe mutação para a UI.

Por dentro, essas coleções guardam uma coleção persistente imutável e a trocam a cada escrita, então `toList()` é barato e devolve uma fotografia estável.

**Follow-ups prováveis:**
- *Posso expor um `SnapshotStateList` do `ViewModel`?* → pode, mas exponha como `List<T>` (somente leitura) para a UI não escrever. A leitura continua observável.
- *O carrinho sobrevive à rotação?* → não. Está em `remember`. Precisaria de `rememberSaveable` com um `Saver`, ou de subir para um `ViewModel`.

**O que diferencia uma resposta staff:** decidir pela **direção do dado**: coleção observável mutável só onde a UI é dona do estado; nas fronteiras entre camadas, dado imutável.

🛠️ Exemplo: `CartComponent` em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component).

---

### 15. [Staff] A anotação do exemplo diz que `SnapshotStateMap` permite recompor "somente os componentes associados" ao elemento que mudou. É verdade?

**Resposta curta:** não do jeito que a frase sugere. O mapa inteiro é **um** objeto de estado. Qualquer escrita, em qualquer chave, invalida todo escopo que leu o mapa, seja por `get`, por iteração ou por `size`. O que limita o trabalho depois disso é o Compose pular os composables cujos parâmetros não mudaram.

**Explicação aprofundada:** no carrinho, cada item da grade lê `cart[product]`. Ao tocar em "adicionar" num produto, o escopo de **todos** os itens visíveis é invalidado, porque todos leram o mesmo objeto. Cada item reexecuta e os `Text` cujo conteúdo não mudou são pulados. O custo existe, só é pequeno com seis itens. Para granularidade real por item há dois caminhos:

1. Um estado por elemento: `Map<ProductId, MutableIntState>` ou uma lista de objetos em que cada um tem o seu `mutableStateOf`. Alterar um elemento invalida só quem leu aquele estado.
2. Passar o valor já lido como **parâmetro** para um composable filho (`ProductCard(product, quantity)`): o pai reexecuta, mas só o filho cujo `quantity` mudou recompõe.

A parte correta da anotação: comparado com `MutableState<Map>`, não é preciso copiar o mapa na mão e a classe é tratada como estável pelo compilador.

**Follow-ups prováveis:**
- *Como confirmar no app?* → Layout Inspector com contagem de recomposições, tocando em "adicionar" de um único produto e olhando os contadores dos outros itens.
- *E em listas com milhares de itens?* → só os itens visíveis estão compostos, então o custo é limitado ao que está na tela. O problema maior passa a ser a ordenação e a falta de `key`.

**O que diferencia uma resposta staff:** corrigir uma afirmação popular com o mecanismo (um objeto de estado por coleção) e dizer quando a diferença importa: itens caros ou atualizações frequentes, como cotações ou progresso de download.

🛠️ Exemplo: comentário no topo e `CartComponent` em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component).

---

### 16. [Sênior] O que é `snapshotFlow` e quando ele emite?

**Resposta curta:** é a ponte de estado do Compose para `Flow`. Ele executa o bloco, registra os estados lidos e, quando algum deles muda, executa de novo e emite o resultado **se for diferente** do anterior. Serve para aplicar operadores de fluxo (`debounce`, `filter`, `map`) a estado do Compose.

**Explicação aprofundada:** em `ProfileScreen.kt`:

```kotlin
val profileUiState: StateFlow<ProfileUiState> = snapshotFlow {
    ProfileUiState(_profileTextFieldState.value)
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState(...))
```

O bloco lê `_profileTextFieldState.value`, que é um `MutableStateFlow` e **não** é observado pelo `snapshotFlow`. O que o faz reemitir é o construtor de `ProfileUiState`, que lê `state.name.text` e `state.age.text` (estado do Compose). O exemplo funciona, mas por um caminho indireto. O próprio arquivo avisa que é uma versão redundante feita para estudar `snapshotFlow`: o `MutableStateFlow<ProfileTextFieldState>` nunca recebe um valor novo e poderia ser um `val` simples.

Dois detalhes: (1) com `WhileSubscribed`, sem coletor o fluxo de origem para, e `profileUiState.value` lido nesse intervalo devolve o último valor emitido, que pode estar velho; (2) esse `ViewModel` não usa `SavedStateHandle`, então o texto não volta após morte de processo.

**Follow-ups prováveis:**
- *Onde `snapshotFlow` é indispensável?* → busca com `debounce` a partir de um `TextFieldState`, analytics de rolagem (`snapshotFlow { listState.firstVisibleItemIndex }`), salvar rascunho.
- *Por que ele não emite a cada escrita?* → as mudanças são entregues quando o snapshot é aplicado: várias escritas juntas viram uma emissão, e valores iguais ao anterior são descartados.

**O que diferencia uma resposta staff:** notar que misturar `StateFlow` e estado do Compose no mesmo dado dobra o modelo mental, e escolher um deles por tela.

🛠️ Exemplo: `ProfileViewModel` em [`ProfileViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/viewmodel/ProfileViewModel.kt) (Home → State → rememberSerializable → Profile).

---

### 17. [Sênior] O que é estabilidade no Compose e o que mudou com o strong skipping?

**Resposta curta:** um tipo é **estável** quando o Compose pode confiar que, se duas instâncias são iguais, nada observável mudou (ou que mudanças são notificadas, como em `MutableState`). Com parâmetros estáveis e iguais, o composable é **pulado** na recomposição. Com strong skipping, padrão desde o Kotlin 2.0.20, composables com parâmetros instáveis também podem ser pulados: os instáveis são comparados por **instância** (`===`) e os estáveis por `equals`. Lambdas passam a ser lembradas automaticamente.

**Explicação aprofundada:** o compilador infere estabilidade: tipos primitivos, `String`, funções, `data class` só com `val` de tipos estáveis. São instáveis: classes com `var`, interfaces de coleção (`List`, `Map`, `Set`, porque a implementação pode ser mutável) e classes de módulos compilados sem o plugin do Compose. `@Immutable` e `@Stable` são **promessas** suas ao compilador; ele não verifica.

No app, `Product` (três `val` de tipos estáveis) é estável; `UserProfile` também. `CartComponent(products: List<Product>)` recebe um tipo instável. O `build.gradle.kts` do módulo `app` já liga os relatórios do compilador (`composeCompiler { reportsDestination = ... }`), que listam a classificação de cada classe e de cada composable.

**Follow-ups prováveis:**
- *Strong skipping tornou `@Immutable` inútil?* → não. Um parâmetro instável só é pulado se a **mesma instância** chegar. Uma lista nova com o mesmo conteúdo recompõe; um tipo estável com `equals` verdadeiro, não.
- *`@Stable` numa classe com `var` comum?* → é mentir para o compilador: a tela deixa de atualizar e o bug é difícil de achar.

**O que diferencia uma resposta staff:** tratar estabilidade como propriedade do **modelo de dados do time**: modelos de UI imutáveis, coleções imutáveis nas fronteiras e relatórios do compilador verificados no CI.

🛠️ Exemplo: `Product` e `CartComponent` em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component). Links de estudo: [`stability`](stability).

---

### 18. [Staff] `CartComponent(products: List<Product>)`: receber `List` como parâmetro é um problema?

**Resposta curta:** depende de quem cria a lista. Com strong skipping, a mesma instância é pulada e uma instância nova recompõe. Se o chamador recria a lista a cada recomposição, o composable nunca é pulado. No app acontece algo pior: a lista é recriada com **ids aleatórios novos**, o que quebra o comportamento, não só o desempenho.

**Explicação aprofundada:** `CartComponentPreview` (que é o conteúdo exibido na galeria) monta a lista com `buildList { repeat(6) { add(Product(Uuid.random().toHexDashString(), ...)) } }` **sem** `remember`. Se esse composable recompor, nascem seis produtos com ids diferentes. Como `cart` usa o `Product` inteiro como chave do mapa, as entradas antigas deixam de casar com os produtos novos: a grade passa a mostrar quantidade 0 e a lista do carrinho continua exibindo os produtos antigos.

Opções para o parâmetro, em ordem de preferência:

1. Fazer a lista ter identidade estável: vir de um `StateFlow` do `ViewModel` ou de `remember`.
2. `ImmutableList`/`PersistentList` de kotlinx.collections.immutable: tipo estável, comparado por `equals`.
3. Uma classe `@Immutable` que embrulha a lista.
4. Arquivo de configuração de estabilidade do compilador, marcando tipos de coleção ou de outros módulos como estáveis: resolve em massa, mas é uma promessa global que ninguém verifica.

**Follow-ups prováveis:**
- *Qual a chave correta do mapa do carrinho?* → `product.id`. Usar a `data class` inteira faz o item "sumir" do carrinho quando o preço ou o nome mudam.
- *E os `items(products) { }` sem `key`?* → sem chave, a identidade do item é a posição. Na lista ordenada do carrinho, inserir ou remover desloca o estado e as animações dos itens seguintes. Use `items(productsOrder, key = { it.key.id })`.

**O que diferencia uma resposta staff:** separar o problema de **correção** (identidade dos dados) do de **desempenho** (pular recomposição) e resolver o primeiro antes de discutir anotações.

🛠️ Exemplo: `CartComponentPreview` e `CartComponent` em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component).

---

### 19. [Staff] Como você diagnostica recomposição em excesso e impede que ela volte?

**Resposta curta:** primeiro meço o sintoma para o usuário (quadros lentos numa jornada), depois localizo com contagem de recomposições, e só então mexo no código. Para impedir a volta: teste que conta recomposições nos componentes críticos, relatório de estabilidade comparado no CI e benchmark da jornada.

**Explicação aprofundada:** a sequência de ferramentas:

1. **Layout Inspector**: contagem de recomposições e de composables pulados, por nó. Aponta onde está o excesso.
2. **Relatórios do compilador** (já ligados no projeto via `reportsDestination`): mostram quais composables não são puláveis e quais parâmetros são instáveis.
3. **Rastreamento de composição** no profiler: quais funções composable rodaram em cada quadro e quanto custaram.
4. **Macrobenchmark** com métrica de tempo de quadro numa jornada (rolar a lista, digitar no formulário), em build de release com Baseline Profile. Recomposição medida em build de debug engana.

Correções em ordem de retorno: adiar a leitura de estado para layout ou desenho; ler o estado no menor escopo possível (passar lambda `() -> T` em vez do valor); dar identidade estável aos dados; `key` em listas; por último, anotações de estabilidade.

**Follow-ups prováveis:**
- *Zero recomposições é a meta?* → não. A meta é quadro dentro do orçamento. Recomposição pequena e barata é normal; layout e desenho também custam.
- *Como testar isso na JVM?* → um contador incrementado por `SideEffect` dentro do componente e uma asserção de limite após uma sequência de interações, rodando com Robolectric.

**O que diferencia uma resposta staff:** medir em produção (quadros lentos e travados por tela, via JankStats ou Android Vitals) e ter um **dono** da métrica, para que a regressão seja percebida sem depender de alguém abrir o Layout Inspector.

🛠️ Exemplo: sem exemplo no app ainda. Links de estudo: [`performance`](performance).

---

### 20. [Sênior] No relógio do app, o que fazem `stateIn(WhileSubscribed(5000))` e `collectAsStateWithLifecycle`?

**Resposta curta:** `stateIn` transforma o fluxo frio (o laço que emite a hora) num `StateFlow` compartilhado no `viewModelScope`. `WhileSubscribed(5000)` mantém o laço rodando enquanto há coletor e por mais 5 segundos depois que o último sai, o que cobre a rotação sem reiniciar. `collectAsStateWithLifecycle` coleta só enquanto a tela está no estado mínimo (`STARTED` por padrão) e para quando ela sai dele.

**Explicação aprofundada:** as duas peças se completam. Sem a coleta ciente do ciclo de vida (por exemplo, com `collectAsState`), o coletor continua ativo com o app em segundo plano, `WhileSubscribed` nunca vê zero coletores e o laço roda para sempre. Sem `WhileSubscribed` (por exemplo, com `Eagerly`), o laço roda enquanto o `ViewModel` existir.

`SimpleClockComponent` usa `minActiveState = Lifecycle.State.RESUMED`: a coleta para já no `onPause`, então o relógio congela atrás de um diálogo de permissão ou em multi-janela sem foco. O comentário do arquivo percorre cada etapa. Para um relógio, `STARTED` é a escolha natural. `LifeCycleAwareClockComponent` faz a mesma coleta à mão, com `repeatOnLifecycle` e um `mutableStateOf` local, só para comparação.

Pontos de revisão no `ClockViewModel`: `delay(1000.milliseconds)` depois de cada emissão acumula atraso (o intervalo real é 1 s mais o tempo de execução), então o relógio pode pular um segundo de vez em quando; alinhar a espera ao próximo segundo cheio resolve. O `ViewModel` lê o relógio do sistema direto, o que impede um teste determinístico; injetar a fonte de tempo resolve. E o `initialValue` é calculado na criação do `ViewModel`: quem lê `clockFlow.value` sem coletar pode ver uma hora antiga.

**Follow-ups prováveis:**
- *Por que 5 segundos?* → é uma convenção: precisa ser maior que o tempo de uma recriação por mudança de configuração e pequeno o bastante para não gastar bateria em segundo plano.
- *E `SharingStarted.Lazily`?* → começa no primeiro coletor e nunca para; serve para dado que deve continuar atualizado enquanto o `ViewModel` existir.

**O que diferencia uma resposta staff:** pensar no que a origem do fluxo custa (um laço é barato; localização, Bluetooth ou socket não são) e padronizar a combinação `WhileSubscribed` + `collectAsStateWithLifecycle` no time, com lint contra `collectAsState` em `Flow` de `ViewModel`.

🛠️ Exemplo: `SimpleClockComponent` e `LifeCycleAwareClockComponent` em [`ClockComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/component/ClockComponent.kt), com [`ClockViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/labs/clockview/presentation/viewmodel/ClockViewModel.kt) (Home → Laboratório → Clock view → Simple Clock / Life Cycle Aware Clock). Nota de estudo: [`exemplo_view_model_com_state_flow_e_share_in.md`](exemplo_view_model_com_state_flow_e_share_in.md).

---

### 21. [Staff] No `ViewModel`: `mutableStateOf` do Compose ou `StateFlow`?

**Resposta curta:** os dois funcionam. `StateFlow` é a escolha padrão para o estado de tela: independe do Compose, tem operadores, é fácil de testar e combina com `collectAsStateWithLifecycle`. Estado do Compose no `ViewModel` faz sentido para entrada de texto (`TextFieldState`), que precisa ser atualizada de forma síncrona com a digitação, e para valores derivados simples com `derivedStateOf`.

**Explicação aprofundada:**

| Critério | `StateFlow` | Estado do Compose (`mutableStateOf`, `TextFieldState`) |
|---|---|---|
| Dependência | só corrotinas | runtime do Compose no `ViewModel` |
| Operadores (`debounce`, `combine`) | nativos | via `snapshotFlow` |
| Atualização atômica | `update { }` | `Snapshot.withMutableSnapshot { }` |
| Teste | Turbine ou `first()` | exige cuidar das notificações de snapshot |
| Ciclo de vida da coleta | `collectAsStateWithLifecycle` | leitura direta, sem coleta |
| Texto digitado | risco de perder caracteres se o valor passar por caminho assíncrono | síncrono |

O app tem os dois lados: `ClockViewModel` expõe só `StateFlow`; `SimpleProfileViewModel` guarda `TextFieldState`; `ProfileViewModel` mistura os dois para o mesmo dado, e o comentário do arquivo reconhece a redundância.

**Follow-ups prováveis:**
- *Por que texto por `StateFlow` pode falhar?* → se o valor do campo percorre um caminho assíncrono (outro dispatcher, operadores) antes de voltar à UI, o campo pode ser redesenhado com um valor antigo enquanto o usuário digita. `TextFieldState` elimina a volta.
- *E em Kotlin Multiplatform?* → `StateFlow` é neutro; estado do Compose exige o runtime do Compose no módulo compartilhado.

**O que diferencia uma resposta staff:** fixar uma convenção ("`UiState` em `StateFlow`; campos de texto em `TextFieldState`; nunca os dois para o mesmo dado") e justificá-la por testabilidade e por custo de entrada de novas pessoas no time.

🛠️ Exemplo: `ProfileViewModel` em [`ProfileViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/viewmodel/ProfileViewModel.kt) (Home → State → rememberSerializable → Profile), comparado com `SimpleProfileViewModel` em [`SimplifyUiStateProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/SimplifyUiStateProfileScreen.kt).

---

### 22. [Staff] Um evento único (navegar, mostrar snackbar) deve ser estado ou sair por um canal? E como coletá-lo?

**Resposta curta:** se a ação precisa acontecer **com certeza**, mesmo após rotação, modele como estado e marque como consumido. Se perder uma ocorrência é aceitável e a ação não deve se repetir, use um `Channel` exposto como `Flow`, coletado com `repeatOnLifecycle`. O `CollectEffect` do app implementa a segunda forma.

**Explicação aprofundada:** `CollectEffect` resolve três problemas de uma vez:

1. **Ciclo de vida**: `repeatOnLifecycle(STARTED)` não coleta com a tela parada, evitando navegar em segundo plano.
2. **Lambda desatualizada**: `rememberUpdatedState(onEffect)` guarda sempre a versão mais nova da lambda sem reiniciar o efeito. O comentário do arquivo explica por que usar a lambda como chave do `LaunchedEffect` seria pior: a coleta reiniciaria a cada recomposição.
3. **Chaves**: só `effects` e `lifecycleOwner`, as duas coisas que de fato pedem uma coleta nova.

Limite conhecido do canal: entre a entrega do item e a execução da ação existe uma janela em que a coleta pode ser cancelada. A orientação de arquitetura do Android prefere estado justamente por isso. Na prática, muitos times aceitam o canal para navegação e mensagens, e usam estado para resultados que não podem se perder (pagamento concluído).

**Follow-ups prováveis:**
- *`SharedFlow` sem replay serve?* → sem coletor ativo, o evento é descartado: a tela em segundo plano perde a navegação. O `Channel` guarda o item até alguém coletar.
- *Por que não disparar a navegação dentro do `onClick`?* → quando a decisão depende de resultado assíncrono (resposta de login), quem sabe a hora é o `ViewModel`.

**O que diferencia uma resposta staff:** escolher por **consequência de perder o evento**, registrar a decisão para o time e oferecer um utilitário único como o `CollectEffect`, para que ninguém reimplemente a coleta com erros sutis.

🛠️ Exemplo: `CollectEffect` em [`CollectEffect.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/CollectEffect.kt) (utilitário de `core/common`; sem entrada própria na Home).

---

### 23. [Staff] MVVM ou MVI: como você decide para uma tela ou para um time?

**Resposta curta:** os dois usam `ViewModel` e fluxo de dados em uma direção. A diferença é o **contrato**: no MVI há uma única entrada (`onEvent(UiEvent)`), um `UiState` imutável e uma saída separada para efeitos (`UiEffect`). Eu começo com MVVM simples e passo para o contrato MVI quando os estados se combinam (carregando + erro + vazio + seleção) e os efeitos se multiplicam.

**Explicação aprofundada:** sinais de que a tela pede o contrato mais rígido: vários `StateFlow` públicos cujas combinações inválidas são possíveis (`isLoading = true` com `error != null`); funções públicas demais no `ViewModel`; testes que precisam conhecer a ordem interna das chamadas. Com `UiState` único, o estado inválido deixa de ser representável (uma `sealed interface` com `Loading`, `Content`, `Error`) e o teste vira "dado o estado X e o evento Y, espero o estado Z".

Custos do MVI: mais código por tela; um `UiState` grande copiado a cada mudança (o que reforça a necessidade de tipos estáveis e de ler campos em escopos pequenos); e a tentação de passar texto digitado pelo redutor, que reintroduz o problema da pergunta 21.

**Follow-ups prováveis:**
- *Um redutor puro vale a pena?* → vale quando a lógica de transição é grande: `(State, Event) -> State` testa sem corrotina.
- *Como evitar o `UiState` gigante?* → compor por seções da tela e derivar o que for derivável, em vez de guardar.

**O que diferencia uma resposta staff:** discutir a decisão em nível de **organização**: um contrato igual em todas as telas reduz o custo de revisão e de troca de time, e isso pode valer mais que o código extra em telas simples. O critério e as exceções ficam escritos.

🛠️ Exemplo: sem exemplo no app ainda. Notas de estudo: [`mvvm_vs_mvi`](mvvm_vs_mvi) e a proposta de projeto em [`derivate_state_jetpack_compose.md`](derivate_state_jetpack_compose.md).

---

### 24. [Staff] Numa tela de formulário, onde deve morar cada estado?

**Resposta curta:** cada estado sobe até o **menor dono comum** de quem o lê e de quem o altera, e nenhum degrau a mais. Estado de elemento de UI (menu aberto, rolagem, foco) fica na composição, com `rememberSaveable` se precisar voltar. Estado de tela e regra de negócio ficam no `ViewModel`. O que precisa sobreviver à morte de processo passa pelo `SavedStateHandle`. Dado do usuário vai para a camada de dados.

**Explicação aprofundada:** os quatro exemplos de perfil do app são a mesma tela com donos diferentes:

| Exemplo | Dono do texto | Sobrevive à rotação | Sobrevive à morte de processo |
|---|---|---|---|
| `RememberProfileScreen` | composição (`rememberTextFieldState`) | sim | sim |
| `RememberSerializableProfileScreen` | composição, com cópia em `rememberSerializable` | sim | sim |
| `ProfileScreen` | `ProfileViewModel`, sem `SavedStateHandle` | sim | não |
| `SimpleProfileViewModel*Screen` | `ViewModel` + `SavedStateHandle` | sim | sim |

A pergunta que decide é "quem mais precisa desse dado?". Se só a tela usa e não há validação nem envio, a composição basta. Se há validação com regra de negócio, envio para a rede ou compartilhamento entre telas, é `ViewModel`. Um detalhe do app: os exemplos da galeria pegam o `ViewModel` com `viewModel()`, e o escopo é o da entrada de navegação (`rememberViewModelStoreNavEntryDecorator` em `AppNavigation.kt`). O `ViewModel` vive enquanto a entrada estiver na pilha, não enquanto o exemplo estiver visível.

Um defeito pequeno que aparece ao comparar os exemplos: nos que usam `ProfileTextFieldState.ageValue`, o campo de idade vazio vira `0` e a tela mostra "Age: 0"; nos outros, vazio vira `null` e a tela mostra "...". "Sem valor" e "zero" são coisas diferentes e o modelo deveria representar as duas.

**Follow-ups prováveis:**
- *O que é um "state holder" simples?* → uma classe comum, lembrada com `remember`, que agrupa estado e lógica **de UI** de um componente (como `LazyListState`). Evita criar `ViewModel` para o que não é regra de negócio.
- *Subir tudo para o `ViewModel` não é mais simples?* → acopla a UI ao `ViewModel`, dificulta a reutilização do componente e coloca no `ViewModel` detalhes que mudam com o layout.

**O que diferencia uma resposta staff:** apresentar isso como uma **árvore de decisão** que o time segue, com exemplos de cada folha, e apontar que o erro mais caro é não decidir: o mesmo dado em dois lugares.

🛠️ Exemplo: [`RememberComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/remember/presentation/component/RememberComponent.kt), [`RememberSerializableComponent.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/component/RememberSerializableComponent.kt), [`ProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/ProfileScreen.kt) e [`SimplifyUiStateProfileScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/rememberserializable/presentation/screen/SimplifyUiStateProfileScreen.kt) (Home → State → Remember e Home → State → rememberSerializable).

---

### 25. [Staff] Code review: o que está errado neste carrinho?

Trecho reduzido de [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt), com os mesmos problemas do original:

```kotlin
data class Product(val id: String, val name: String, val price: Double)

@Composable
fun CartScreen() {
    CartComponent(
        buildList {
            repeat(6) { add(Product(Uuid.random().toHexDashString(), "Produto ${it + 1}", (it + 1) * 10.0)) }
        }
    )
}

@Composable
fun CartComponent(products: List<Product>) {
    val cart = remember { mutableStateMapOf<Product, Int>() }

    Column {
        LazyVerticalGrid(columns = GridCells.Fixed(2)) {
            items(products) { product ->
                IconButton(
                    onClick = { cart[product] = (cart[product] ?: 0) + 1 },
                    modifier = Modifier.testTag("add"),
                ) { Icon(Icons.Default.Add, contentDescription = "Adicionar item") }
                Text("Quantidade: ${cart[product] ?: 0}")
            }
        }

        val productsOrder by remember {
            derivedStateOf { cart.entries.toList().sortedBy { it.key.name } }
        }

        LazyColumn {
            items(productsOrder) { (product, quantity) ->
                Text("${product.name}: $quantity")
            }
        }
    }
}
```

**Problemas:**

1. **Dados sem identidade estável.** `buildList` com `Uuid.random()` roda dentro de um composable, sem `remember`. Cada recomposição de `CartScreen` cria produtos com ids novos; o `cart` fica com chaves que não existem mais na grade.
2. **Chave do mapa é o objeto inteiro.** `mutableStateMapOf<Product, Int>` depende de `equals` de todos os campos. Uma mudança de preço transforma o produto em "outro" item. A chave deve ser `product.id`.
3. **Carrinho em `remember`.** O conteúdo se perde na rotação e na morte de processo. Um carrinho é estado de negócio: `ViewModel`, com persistência.
4. **Listas sem `key` e `testTag` repetida.** `items(...)` sem `key` usa a posição como identidade; na lista ordenada, inserir ou remover desloca o estado dos itens. `testTag("add")` igual em todos os itens torna o teste ambíguo.
5. **Leitura do mapa em cada item e `Map.Entry` como modelo de UI.** Todos os itens leem o mesmo objeto de estado e são invalidados juntos (pergunta 15). A lista derivada carrega `Map.Entry`, um tipo sem garantia de igualdade útil para a UI; um tipo próprio e imutável é mais seguro. Fora do tema de estado: preço em `Double` acumula erro de arredondamento; use centavos em `Long` ou `BigDecimal`.

**Versão corrigida:**

```kotlin
@Immutable
data class Product(val id: String, val name: String, val priceInCents: Long)

@Immutable
data class CartLine(val product: Product, val quantity: Int)

@Immutable
data class CartUiState(
    val products: List<Product> = emptyList(),
    val quantities: Map<String, Int> = emptyMap(), // id do produto -> quantidade
) {
    val lines: List<CartLine>
        get() = products
            .filter { (quantities[it.id] ?: 0) > 0 }
            .map { CartLine(it, quantities.getValue(it.id)) }
            .sortedBy { it.product.name }
}

class CartViewModel(repository: ProductRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CartUiState(products = repository.products()))
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    fun add(id: String) = change(id, +1)
    fun remove(id: String) = change(id, -1)

    private fun change(id: String, delta: Int) = _uiState.update { state ->
        val next = ((state.quantities[id] ?: 0) + delta).coerceAtLeast(0)
        state.copy(quantities = if (next == 0) state.quantities - id else state.quantities + (id to next))
    }
}

@Composable
fun CartScreen(viewModel: CartViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CartComponent(state, onAdd = viewModel::add, onRemove = viewModel::remove)
}

@Composable
fun CartComponent(state: CartUiState, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    val lines = remember(state) { state.lines }
    Column {
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f)) {
            items(state.products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    quantity = state.quantities[product.id] ?: 0,
                    onAdd = { onAdd(product.id) },
                    modifier = Modifier.testTag("add-${product.id}"),
                )
            }
        }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(lines, key = { it.product.id }) { line ->
                CartLineRow(line, onAdd = { onAdd(line.product.id) }, onRemove = { onRemove(line.product.id) })
            }
        }
    }
}
```

O que mudou: os produtos vêm do repositório e têm identidade estável; as quantidades são indexadas por id; o estado é um valor imutável num `StateFlow`; cada item recebe a quantidade como **parâmetro**, então só recompõe o cartão cuja quantidade mudou; as listas têm `key` e as tags são únicas. A ordenação fica em `remember(state)`: é um cálculo que depende de um parâmetro, o caso de `remember(chave)` da pergunta 10. A persistência do carrinho (banco ou `SavedStateHandle` com os ids e as quantidades) ficou de fora do trecho. `@Immutable` em `CartUiState` é uma promessa: as coleções são sempre substituídas por cópias (`+`, `-`), nunca alteradas. Se o time preferir que o compilador verifique isso pelo tipo, a alternativa é `ImmutableList`/`ImmutableMap` de kotlinx.collections.immutable, que precisaria ser adicionada ao projeto.

🛠️ Exemplo: `CartComponent` e `CartComponentPreview` em [`SnapshotStateMap.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/snapshot/presentation/component/SnapshotStateMap.kt) (Home → State → Snapshot → Cart Component).

---

**Pergunta-síntese para treinar em voz alta:** *"Você herdou um fluxo de cadastro em quatro passos, com campos de texto, um seletor de endereço num mapa e upload de documento. Usuários reclamam que perdem tudo quando atendem uma ligação no meio do passo 3, e o time reclama que a tela 'trava ao digitar'. Diga onde mora cada estado (composição, `rememberSaveable`, `ViewModel`, `SavedStateHandle`, banco), o que entra no estado salvo e o que não entra, como você reproduz e testa a morte de processo, como localiza a recomposição em excesso na digitação e que métricas de produção mostram que o problema acabou."*
