# Text input — Perguntas e respostas (sênior → staff)

> Leia o [`README.md`](README.md) da categoria antes: ele lista cada exemplo e o arquivo. Nota de estudo relacionada: [`saved_state_handle_textfieldstate_approaches.md`](saved_state_handle_textfieldstate_approaches.md). Pratique no app (**Home → Text input**): cada pergunta indica o exemplo que a demonstra.
> Etiquetas: **[Sênior]** domínio da API e das armadilhas · **[Staff]** design, escala (milhões de usuários), migração, observabilidade, influência na organização.
> Versões do projeto: Compose BOM 2026.11 (Compose 1.13), Kotlin 2.4. Este documento não traz medições. Vários exemplos têm defeitos reais, apontados nas perguntas com o arquivo: eles são material de entrevista.

Dois termos usados no documento inteiro:

- **Campo baseado em valor** (*value-based*): a API antiga, `TextField(value = …, onValueChange = …)`. O texto mora fora do campo e volta para ele a cada tecla.
- **Campo baseado em estado** (*state-based*): a API nova, `TextField(state = TextFieldState)`. O campo e o teclado escrevem direto num objeto de estado.

## Índice

| # | Pergunta | Nível | Exemplo |
|---|---|---|---|
| 1 | `TextFieldState` × `value`/`onValueChange` | Sênior | `SimpleTextFieldState` |
| 2 | Como alterar o texto pelo código? | Sênior | `FormViewModel.cleanFieldName` |
| 3 | Como reagir ao texto digitado (busca)? | Sênior | `BasicTextInputSearch` |
| 4 | Toast e Snackbar em `LaunchedEffect`; `SnackbarHostState` e `rememberSaveable` | Sênior | `BasicTextInputSearch` |
| 5 | `TextFieldState` dentro do ViewModel: certo ou errado? | Staff | `FormScreen` |
| 6 | O texto sobrevive à morte do processo? | Staff | `FormScreen`, Route stateless |
| 7 | Validação: `snapshotFlow` × `derivedStateOf`, e o `isError` invertido | Sênior | `FormScreen` |
| 8 | Como testar um ViewModel que tem `TextFieldState`? | Staff | `FormViewModelTest` |
| 9 | O que é `InputTransformation` e quando ela roda? | Sênior | `InputTextOnlyDigit` |
| 10 | Encadear filtros com `then`; `maxLength` e colar texto | Sênior | `InputTransformationOnlyNumberMaxLength` |
| 11 | `KeyboardType.Number` garante só números? | Sênior | `AllKeyBoardOptions` |
| 12 | Filtro no `onValueChange`: o que quebra neste exemplo? | Sênior | `InputTextOnlyNumbers` |
| 13 | O que é `OutputTransformation`? | Sênior | `PhoneScreen` |
| 14 | Máscara e cursor: `insert` × trocar o texto inteiro | Staff | `PhoneScreen` |
| 15 | `VisualTransformation` e `OffsetMapping` | Sênior | `BrazilianCellphoneTextField` |
| 16 | Migrar campos de valor para estado num app grande | Staff | `BrazilianCellphoneMask…` (vazios) |
| 17 | O que `BasicSecureTextField` faz além de esconder o texto? | Sênior | Stateful secure field |
| 18 | Senha salva no `SavedStateHandle`: você aprovaria? | Staff | Route stateless |
| 19 | Stateful × stateless, e um `UiState` com `TextFieldState` | Sênior | Route stateless |
| 20 | Acessibilidade do campo de senha | Sênior | Stateful secure field |
| 21 | Como testar que a senha está mascarada? | Staff | testes de `securetextfield` |
| 22 | `KeyboardOptions`, `ImeAction` e a ação do teclado | Sênior | `AllKeyBoardOptions` |
| 23 | O teclado cobre o botão. O que fazer? | Sênior | `FormScreen` |
| 24 | Preenchimento automático e gerenciadores de senha | Staff | sem exemplo no app ainda |
| 25 | Um campo de formulário padrão para 40 times | Staff | todos |
| 26 | Code review: campo de senha | Staff | Secure text field |

---

### 1. [Sênior] Qual a diferença entre `TextFieldState` e o par `value`/`onValueChange`?

**Resposta curta:** no par `value`/`onValueChange`, cada tecla sai do campo, passa pelo seu código e só aparece na tela se você devolver o valor na recomposição seguinte. Com `TextFieldState`, o campo e o teclado escrevem direto no estado, e o seu código **observa**. Isso elimina a classe de bugs em que o valor devolvido chega atrasado ou diferente do que o teclado acredita.

**Explicação aprofundada:** o teclado virtual (IME, *input method editor*) mantém sua própria cópia do texto e do cursor. No modelo de valor, se o `onValueChange` atualiza um `StateFlow`, troca de thread ou filtra o texto, o campo recebe por um instante um valor antigo: o resultado conhecido é cursor que pula e caractere perdido ou duplicado. No modelo de estado, `rememberTextFieldState(initialText = …)` cria o objeto (`SimpleTextFieldState`, `BasicTextFieldState`), e a tela lê `state.text` onde precisa (`Text("Typing: ${stateText.text}")`). `state.text` é `CharSequence`, e `state.selection` dá o cursor/seleção. A API de estado também troca outros parâmetros: `lineLimits` no lugar de `singleLine`/`maxLines`, `inputTransformation`/`outputTransformation` no lugar de filtrar no callback e de `VisualTransformation`, e `onKeyboardAction` no lugar de `keyboardActions`.

**Follow-ups prováveis:**
- *O modelo de valor está errado, então?* → não. Funciona bem se o estado é local e atualizado de forma síncrona (`mutableStateOf` no próprio composable ou no ViewModel). O problema é a volta assíncrona.
- *`rememberTextFieldState` sobrevive à rotação?* → sim: ele usa `rememberSaveable` com `TextFieldState.Saver` (pergunta 6).
- *E `TextFieldValue`?* → é a versão do modelo de valor que carrega texto, seleção e composição; continua sujeita à mesma volta.

**O que diferencia uma resposta staff:** explicar o porquê (duas cópias do texto, a do app e a do teclado, precisam concordar) em vez de repetir "a API nova é melhor", e saber dizer em que casos a migração não paga o custo.

🛠️ Exemplo: `SimpleTextFieldState` em [`BasicTextFieldState.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicTextFieldState.kt) e `BasicTextFieldState` em [`BasicTextFieldStateSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicTextFieldStateSample.kt). No app: Home → Text input → TextFieldState.

---

### 2. [Sênior] Com `TextFieldState`, como você altera o texto pelo código?

**Resposta curta:** com `state.edit { … }`. O bloco recebe um `TextFieldBuffer`, um texto editável com `replace`, `insert`, `append`, `delete` e a propriedade `selection`. Para os casos comuns há atalhos: `setTextAndPlaceCursorAtEnd(…)`, `setTextAndSelectAll(…)` e `clearText()`.

**Explicação aprofundada:** o projeto limpa o campo de dois jeitos equivalentes: `nameState.edit { delete(0, length) }` em `FormViewModel.cleanFieldName()` e `textFieldState.edit { replace(0, length, "") }` no campo seguro. `clearText()` diz a mesma coisa em uma chamada. Toda a edição dentro de um `edit` é aplicada de uma vez. Um detalhe que cai em entrevista: edição feita pelo código **não** passa pela `InputTransformation` do campo (pergunta 9); o filtro é só para a entrada do usuário.

**Follow-ups prováveis:**
- *Posso chamar `edit` de qualquer thread?* → trate `TextFieldState` como estado de UI e edite na thread principal. Ele é estado de snapshot (o sistema de estados observáveis do Compose), e edições concorrentes ao teclado são fonte de erro.
- *E desfazer/refazer?* → `state.undoState` expõe `undo()`/`redo()`; confira o status da API (experimental ou não) na versão em uso.

**O que diferencia uma resposta staff:** padronizar: o time usa os atalhos (`clearText`, `setTextAndPlaceCursorAtEnd`) e reserva `edit { }` para edições que mexem em seleção ou em parte do texto.

🛠️ Exemplo: `FormViewModel.cleanFieldName` em [`FormViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/viewmodel/FormViewModel.kt). No app: Home → Text input → TextFieldState → Form (botão "Limpar").

---

### 3. [Sênior] Como reagir ao texto digitado, por exemplo para uma busca?

**Resposta curta:** convertendo a leitura do estado num `Flow` com `snapshotFlow { state.text.toString() }` e aplicando os operadores de sempre: `debounce` (espera o usuário parar de digitar), `distinctUntilChanged` e `mapLatest`/`collectLatest` (cancela a busca anterior).

**Explicação aprofundada:** `snapshotFlow` reexecuta o bloco quando um estado lido nele muda e emite se o resultado for diferente do anterior. O exemplo `BasicTextInputSearch` faz `LaunchedEffect(searchState) { snapshotFlow { searchState.text }.collect { … } }`. A estrutura está certa (a chave do efeito é o estado, então a coleta não reinicia a cada tecla), mas há pontos a melhorar:

1. `searchState.text` é `CharSequence`. Converta para `String` dentro do bloco, para comparar por conteúdo e não carregar uma referência interna para fora.
2. Não há `debounce`: cada tecla acima de 3 caracteres dispara um `Toast`. Numa busca real, seria uma chamada de rede por tecla.
3. `collect` com trabalho demorado enfileira; para busca, `collectLatest` ou `mapLatest`.

```kotlin
LaunchedEffect(searchState) {
    snapshotFlow { searchState.text.toString() }
        .debounce(300)
        .distinctUntilChanged()
        .collectLatest { query -> onQueryChange(query) }
}
```

**Follow-ups prováveis:**
- *Isso fica na tela ou no ViewModel?* → a regra de negócio (buscar, cancelar, tratar erro) fica no ViewModel. Ou o estado mora lá (pergunta 5), ou a tela entrega a consulta já tratada por um callback.
- *Por que não ler `state.text` direto no corpo do composable?* → para exibir, pode. Para disparar efeito, não: o corpo roda a cada recomposição, sem garantia de quantas vezes.

**O que diferencia uma resposta staff:** pensar no servidor: `debounce`, cancelamento, tamanho mínimo da consulta e cache definem a carga de uma busca usada por milhões de pessoas, e deveriam estar num componente de busca compartilhado.

🛠️ Exemplo: `BasicTextInputSearch` em [`BasicObserverTextState.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicObserverTextState.kt). No app: Home → Text input → TextFieldState.

---

### 4. [Sênior] `LaunchedEffect` é o lugar certo para mostrar Toast ou Snackbar? E por que `rememberSaveable` falha com `SnackbarHostState`?

**Resposta curta:** sim: mostrar um aviso é efeito colateral e não pode acontecer no corpo do composable. `showSnackbar` é função `suspend`, então roda numa corrotina: `LaunchedEffect` quando o gatilho é um estado, `rememberCoroutineScope().launch` quando é um clique. `SnackbarHostState` usa `remember` simples: ele não é dado para salvar.

**Explicação aprofundada:** essas duas dúvidas estão nos comentários de `BasicObserverTextState.kt`. `rememberSaveable` só guarda o que cabe num `Bundle` ou tem um `Saver`; `SnackbarHostState` é um controlador com fila interna, por isso a `IllegalArgumentException` copiada no arquivo. E não há o que restaurar: se uma mensagem precisa sobreviver à rotação, ela é **estado da tela** (no ViewModel), e a tela chama `showSnackbar` ao observá-la.

Sobre o exemplo: dentro do `collect` ele faz `scope.launch { snackBarHostState.showSnackbar(…) }`. O `launch` separado é necessário ali porque `showSnackbar` suspende até a mensagem sair, e chamá-la direto travaria a coleta. Mas o efeito colateral é uma **fila**: `SnackbarHostState` mostra uma mensagem por vez, e cada tecla digitada com o texto entre 10 e 15 caracteres enfileira mais uma. O usuário para de digitar e continua vendo snackbars. Além disso, o `scope` vem de `rememberCoroutineScope()` quando o próprio `LaunchedEffect` já oferece um escopo (`launch { }` direto). Com `collectLatest`, a mensagem anterior é cancelada quando chega um texto novo.

**Follow-ups prováveis:**
- *Evento único ("mostrar erro") deve ser `SharedFlow` ou estado?* → a recomendação atual do Android é modelar como estado e avisar o ViewModel quando a mensagem foi exibida; assim o evento não se perde se a tela não estiver coletando.
- *`Toast` em Compose?* → funciona, mas não segue o tema, não tem ação e o sistema pode limitar; para aviso dentro do app, Snackbar.

**O que diferencia uma resposta staff:** definir um único caminho de mensagens para o app (estado → host de snackbar na raiz da tela), em vez de cada tela inventar o seu.

🛠️ Exemplo: `BasicTextInputSearch` em [`BasicObserverTextState.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicObserverTextState.kt). No app: Home → Text input → TextFieldState.

---

### 5. [Staff] Colocar `TextFieldState` dentro do ViewModel: certo ou errado?

**Resposta curta:** é uma opção legítima e, para formulários com regra de negócio, costuma ser a melhor: o ViewModel lê e edita o texto sem a volta assíncrona do `StateFlow<String>`. O preço é o ViewModel depender de uma classe do `compose.foundation` e o estado deixar de ser salvo automaticamente (pergunta 6).

**Explicação aprofundada:** `FormViewModel` tem `val nameState = TextFieldState()` e a tela faz `OutlinedTextField(state = viewModel.nameState)`. O comentário do arquivo lista os ganhos: sem cursor pulando, sem `onNameChanged(String)`, acesso a cursor e seleção por `edit { }`. O que o comentário não diz:

- **Dependência**: `TextFieldState` é do módulo `foundation`. Um ViewModel em módulo de Kotlin puro ou compartilhado com outra interface não pode usá-lo. Alternativa: manter o `TextFieldState` na tela e entregar ao ViewModel só eventos de negócio (enviar, validar ao sair do campo).
- **Estado mutável exposto**: qualquer composable que receba `nameState` pode editá-lo. Não há o canal único de mudança que `StateFlow` + função dá.
- **Persistência**: `rememberTextFieldState` salva sozinho; `TextFieldState()` num ViewModel, não.
- **Modelo misto**: o resto do estado da tela provavelmente é `StateFlow<UiState>`. Os dois convivem, mas o time precisa de uma regra para não ter a mesma informação nos dois.

**Follow-ups prováveis:**
- *Qual regra você daria?* → texto em edição é `TextFieldState` (na tela ou no ViewModel de apresentação); o resto é `UiState` imutável. Validação e envio leem `state.text` no momento do evento.
- *E se o campo precisa de um valor inicial vindo do servidor?* → `setTextAndPlaceCursorAtEnd` quando o dado chega, com cuidado para não sobrescrever o que o usuário já digitou.

**O que diferencia uma resposta staff:** tratar como decisão de arquitetura com custos explícitos, escrita num registro de decisão, e não como "a documentação mandou".

🛠️ Exemplo: `FormScreen` em [`FormScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/screen/FormScreen.kt) e [`FormViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/viewmodel/FormViewModel.kt). No app: Home → Text input → TextFieldState → Form.

---

### 6. [Staff] O usuário digita, vai para outro app, o sistema mata o processo e ele volta. O texto está lá?

**Resposta curta:** depende de onde o estado mora. Com `rememberTextFieldState`, sim (texto e cursor são salvos pelo `rememberSaveable`). Com `TextFieldState()` num ViewModel sem `SavedStateHandle`, como em `FormViewModel`, **não**: o ViewModel sobrevive à rotação, mas não à morte do processo. Ou seja, levar o estado para o ViewModel sem cuidado piora esse cenário.

**Explicação aprofundada:** a nota de estudo da categoria compara duas formas de corrigir:

1. Ler o valor inicial do `SavedStateHandle` e gravar a cada mudança com `snapshotFlow { state.text.toString() }.onEach { handle[key] = it }.launchIn(viewModelScope)`. Salva só o texto, grava a cada tecla e permite `debounce`.
2. `savedStateHandle.saveable(saver = TextFieldState.Saver) { TextFieldState() }`. Salva texto, seleção e o histórico de desfazer, só quando o sistema pede o estado. Exige `@OptIn(SavedStateHandleSaveableApi::class)`.

`BasicSecureTextFieldViewModel` usa a segunda, e o teste `givenSavedText_whenViewModelIsRecreated_…` simula a morte do processo salvando o estado do handle num `Bundle` e recriando o ViewModel. Pontos de atenção: o estado salvo tem limite de tamanho (a transação com o sistema é limitada; um campo de texto longo, como um editor, não deve ir para lá, e sim para um rascunho em disco); e dado sensível não deveria ser salvo (pergunta 18).

**Follow-ups prováveis:**
- *Como reproduzir morte de processo?* → opção de desenvolvedor "Não manter atividades" cobre a recriação da Activity; para o processo, coloque o app em segundo plano e encerre o processo pelo Android Studio ou `adb shell am kill <pacote>`.
- *Por que não DataStore/Room?* → é o certo para rascunho que deve durar dias ou sobreviver ao usuário fechar o app. Estado salvo é para "voltei do outro app".

**O que diferencia uma resposta staff:** separar três durações (recomposição, mudança de configuração, morte de processo, mais o rascunho persistente), definir qual cada campo do produto precisa, e ter teste automatizado para o caso de restauração dos formulários críticos.

🛠️ Exemplo: `FormViewModel` em [`FormViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/viewmodel/FormViewModel.kt) (não salva) e `BasicSecureTextFieldViewModel` em [`BasicSecureTextFieldViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/viewmodel/BasicSecureTextFieldViewModel.kt) (salva). No app: Home → Text input → TextFieldState → Form, e Secure text field.

---

### 7. [Sênior] Como você calcula "o nome é válido" a partir de um `TextFieldState`? O que havia de errado no `FormScreen`?

**Resposta curta:** validação que depende só do texto é estado derivado: `derivedStateOf { … }` ou uma propriedade calculada que lê `state.text`. Não precisa de corrotina. O `FormScreen` tinha um bug direto, já corrigido: `isError = viewModel.isValidName`, invertido.

**Explicação aprofundada:** `FormViewModel` coleta `snapshotFlow { nameState.text }` em `viewModelScope` e escreve em `isValidName`. Funciona, mas o valor é atualizado de forma assíncrona (por um instante, texto e validade discordam) e o teste precisa de ajuda para enxergar a mudança (pergunta 8). A versão síncrona:

```kotlin
val isValidName: Boolean by derivedStateOf {
    nameState.text.trim().length >= 3
}
```

Defeitos do exemplo, do mais grave ao menor (o 1 já foi corrigido e tem teste em `FormScreenTest`; os demais continuam):

1. `isError = viewModel.isValidName`: o campo ficava em estado de erro quando o nome era **válido** e normal quando era inválido. O `supportingText` usava a condição certa (`!viewModel.isValidName`), então as duas indicações se contradiziam. A correção: `isError = !viewModel.isValidName`.
2. A mensagem "Nome inválido" aparece antes de o usuário digitar qualquer coisa. O usual é validar depois da primeira interação (ao perder o foco ou ao enviar).
3. `value.isNotBlank() && value.length >= 3` aceita dois espaços e uma letra. Use `trim()`.
4. `@Preview` num composable cujo parâmetro padrão é `viewModel()`: o preview depende de criar um ViewModel. Separe uma versão sem ViewModel (recebe `TextFieldState`, `isValid` e callbacks) para preview e teste.
5. O botão "Enviar" não consulta a validade.

**Follow-ups prováveis:**
- *Quando `snapshotFlow` é a escolha certa?* → quando a reação é assíncrona: validar no servidor (e-mail já cadastrado), salvar rascunho, buscar.
- *Validação cruzada entre campos (senha e confirmação)?* → mesma ideia: um `derivedStateOf` que lê os dois estados.

**O que diferencia uma resposta staff:** além de corrigir a linha, perguntar por que o teste não pegou: `FormViewModelTest` testa só o ViewModel, e o erro está na ligação com a tela. Falta um teste de UI que verifique a semântica de erro do campo.

🛠️ Exemplo: `FormScreen` em [`FormScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/screen/FormScreen.kt). No app: Home → Text input → TextFieldState → Form.

---

### 8. [Staff] Como testar um ViewModel que usa `TextFieldState` e `snapshotFlow`?

**Resposta curta:** em teste de JVM puro, sem tela: troca-se `Dispatchers.Main` por um dispatcher de teste, edita-se o estado como o usuário faria (`setTextAndPlaceCursorAtEnd`) e, antes de verificar, chama-se `Snapshot.sendApplyNotifications()` seguido de `advanceUntilIdle()`.

**Explicação aprofundada:** é o que `FormViewModelTest` faz. O motivo do `Snapshot.sendApplyNotifications()`: `snapshotFlow` só reavalia quando o sistema de snapshots **avisa** que um estado mudou. Numa tela, o Compose envia esse aviso periodicamente; num teste sem composição, ninguém envia, e a escrita no `TextFieldState` fica sem observador notificado. A chamada força o aviso; `advanceUntilIdle()` então executa a corrotina que estava esperando. O `StandardTestDispatcher` instalado em `Dispatchers.Main` é o que `viewModelScope` usa, e o `runTest` compartilha o agendador com ele.

O que esse arranjo revela sobre o design: se a validade fosse `derivedStateOf` (pergunta 7), o teste seria `viewModel.nameState.setTextAndPlaceCursorAtEnd("Abc"); assertTrue(viewModel.isValidName)`, sem dispatcher nem notificação. Teste difícil de escrever costuma indicar assincronia desnecessária.

**Follow-ups prováveis:**
- *Esse teste precisa de Robolectric?* → não: `TextFieldState` e snapshots rodam na JVM pura. Robolectric entra quando há composição (`createComposeRule`).
- *E a `InputTransformation`? É testada aqui?* → não: edição pelo código não passa pelo filtro. Filtro se testa na tela (`performTextInput`) ou isolando a transformação.

**O que diferencia uma resposta staff:** usar a dificuldade do teste como sinal de design, e definir a pirâmide: regra de validação em teste de JVM, ligação tela–ViewModel em teste de UI na JVM, fluxo completo em poucos testes instrumentados.

🛠️ Exemplo: [`FormViewModelTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/viewmodel/FormViewModelTest.kt), que testa [`FormViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/viewmodel/FormViewModel.kt).

---

### 9. [Sênior] O que é `InputTransformation` e em que momento ela roda?

**Resposta curta:** é um filtro aplicado às mudanças que o **usuário** faz, antes de elas entrarem no `TextFieldState`. Recebe um `TextFieldBuffer` com o texto proposto e pode alterá-lo ou desfazer tudo com `revertAllChanges()`. Diferente de uma máscara, ela muda o que fica guardado.

**Explicação aprofundada:** o projeto define um filtro reutilizável como propriedade de extensão:

```kotlin
val InputTransformation.Companion.onlyDigits: InputTransformation
    get() = InputTransformation {
        if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
    }
```

"Usuário" aqui inclui teclado virtual e físico, colar, arrastar texto, serviços de acessibilidade e ações de teste. **Não** inclui `state.edit { }` nem o texto inicial: um `TextFieldState("abc")` com filtro de dígitos começa com "abc". Além do filtro em si, a interface permite informar `keyboardOptions` padrão e semântica (`applySemantics`), e há prontos como `allCaps` e os de tamanho máximo (pergunta 10).

Pontos de revisão no exemplo:

- `revertAllChanges()` rejeita a edição **inteira**: colar "12a" não insere nada. Às vezes é o desejado; se a intenção é aproveitar os dígitos, remova os caracteres inválidos do buffer em vez de reverter.
- `Char.isDigit()` aceita dígitos de outros sistemas de escrita (árabe-índico, por exemplo), não só `0`–`9`. Se o servidor espera ASCII, compare com `it in '0'..'9'`.
- A propriedade tem `get()`: cada acesso cria um objeto novo. Como `AllKeyBoardOptions` e `InputTextOnlyDigit` a leem no corpo do composable, isso acontece a cada recomposição. Um `object`/`val` de nível superior resolve.

**Follow-ups prováveis:**
- *O usuário percebe quando a entrada é rejeitada?* → não há aviso automático. Rejeição silenciosa confunde; combine com texto de apoio ou erro.
- *Posso mexer no cursor dentro do filtro?* → sim, `selection` do buffer pode ser alterada.

**O que diferencia uma resposta staff:** lembrar que filtro de entrada é conveniência, não validação: o valor ainda pode chegar inválido por código ou restauração, e o servidor valida de novo.

🛠️ Exemplo: `InputTextOnlyDigit` em [`InputTransformationOnlyNumberMaxLength.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/presentation/component/InputTransformationOnlyNumberMaxLength.kt). No app: Home → Text input → InputTransformation.

---

### 10. [Sênior] Como encadear filtros? E o que acontece ao colar um texto maior que o `maxLength`?

**Resposta curta:** com `then`: `filtroA.then(filtroB)` aplica A e depois B sobre o resultado. Com `maxLength`, colar um texto que ultrapassa o limite rejeita a edição inteira; nada é inserido, nem a parte que caberia.

**Explicação aprofundada:** o exemplo usa `InputTransformation { … }.then(InputTransformation.maxLength(3))`. Dois fatos do Compose 1.13, conferidos no código-fonte da versão do projeto:

- `maxLength` está **deprecado**. A mensagem pede para escolher entre `maxLengthReject(n)` (rejeita a edição que ultrapassa; é o comportamento do `maxLength` antigo) e `maxLengthTrim(n)` (corta o excesso do que foi inserido). O projeto usa `maxLength` em três lugares e o compilador avisa.
- Esses filtros também publicam o limite na semântica do campo (`maxTextLength`), o que um filtro escrito à mão não faz.

A ordem importa quando um filtro altera o texto: em "só dígitos" seguido de "cortar em 3", colar "12345" com corte dá "123"; com rejeição, não insere nada. Outro detalhe do exemplo: `InputTransformationOnlyNumberMaxLength` monta a cadeia dentro do corpo do composable, sem `remember`, e repete o lambda que já existe em `onlyDigits`; `InputTextOnlyDigit`, no mesmo arquivo, reaproveita a extensão.

**Follow-ups prováveis:**
- *Qual dos dois você usaria para um código de 6 dígitos recebido por SMS?* → o de corte, com filtro que remove não dígitos: quem cola "Seu código é 123456" ou "123 456" espera que funcione.
- *Contador "3/11"?* → leia `state.text.length` na tela; o limite na semântica já ajuda o leitor de tela.

**O que diferencia uma resposta staff:** tratar aviso de depreciação como item de trabalho com dono (trocar e decidir, campo a campo, entre rejeitar e cortar), em vez de suprimir.

🛠️ Exemplo: `InputTransformationOnlyNumberMaxLength` em [`InputTransformationOnlyNumberMaxLength.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/presentation/component/InputTransformationOnlyNumberMaxLength.kt). No app: Home → Text input → InputTransformation.

---

### 11. [Sênior] `KeyboardOptions(keyboardType = KeyboardType.Number)` garante que só entram números?

**Resposta curta:** não. `KeyboardType` é um **pedido** ao teclado sobre qual layout mostrar. Não filtra nada: colar texto, teclado físico, um teclado de terceiros ou o próprio teclado numérico (que pode ter vírgula, ponto e sinal) inserem outros caracteres. Quem garante é a `InputTransformation`, e por fim a validação.

**Explicação aprofundada:** `AllKeyBoardOptions` mostra oito campos, um por tipo (`Number`, `Password`, `Phone`, `Uri`, `Email`, `Text`, `Decimal`). O primeiro campo "Numbers" tem teclado numérico e limite de 3 caracteres, mas nenhum filtro de dígito: aceita letras coladas. O último ("Number") acrescenta `InputTransformation.onlyDigits`. A comparação entre os dois é a resposta da pergunta. Outros pontos:

- O campo "Password" usa `KeyboardType.Password` num `OutlinedTextField` comum: o teclado muda, mas o texto fica **visível**. Tipo de teclado não mascara; para isso existe o campo seguro (pergunta 17).
- `Decimal` com separador: vírgula ou ponto dependem do idioma do usuário; a conversão para número precisa considerar o `Locale`.
- A coluna não tem rolagem nem `imePadding()`: com o teclado aberto, os campos de baixo podem ficar cobertos (pergunta 23).

**Follow-ups prováveis:**
- *Que outras opções existem em `KeyboardOptions`?* → `capitalization`, `autoCorrectEnabled`, `imeAction`, `hintLocales`, `showKeyboardOnFocus`, `platformImeOptions`.
- *E-mail: `KeyboardType.Email` basta?* → dá o teclado com `@`; desligue a correção automática e a capitalização, e valide o formato fora.

**O que diferencia uma resposta staff:** três camadas com papéis distintos: teclado (conforto), filtro (evita erro óbvio), validação no cliente e no servidor (garantia). Confundir a primeira com a terceira é falha de segurança clássica.

🛠️ Exemplo: `AllKeyBoardOptions` em [`OutlinedTextFieldKeyboardOptions.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/keyboardoptions/presentation/component/OutlinedTextFieldKeyboardOptions.kt). No app: Home → Text input → Keyboard options.

---

### 12. [Sênior] Este campo de valor filtra números no `onValueChange`. O que quebra?

```kotlin
@Composable
fun InputTextOnlyNumbers(content: String) {
    var number by remember { mutableStateOf(1.toBigInteger()) }
    OutlinedTextField(
        value = content,
        onValueChange = { newNumber ->
            if (newNumber.all { it.isDigit() }) number = newNumber.toBigInteger()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
```

> Esta é a versão **antiga** do exemplo. A atual corrige os itens 1 a 4, com testes em `InputTextOnlyNumbersTest`.

**Resposta curta:** o campo nunca muda na tela e pode derrubar o app. `value` é o parâmetro `content`, que ninguém atualiza; e selecionar tudo e apagar chama `"".toBigInteger()`, que lança `NumberFormatException`.

**Explicação aprofundada:**

1. **Campo congelado**: no modelo de valor, o que aparece é o que você passa em `value`. O callback grava em `number`, que não é lido em lugar nenhum; `content` continua "12345". O usuário digita e nada acontece.
2. **Crash**: `all { }` numa string vazia é verdadeiro, então `""` passa pelo teste e `toBigInteger()` falha. Use `toBigIntegerOrNull()` e trate o vazio.
3. **Estado no tipo errado**: guardar o `BigInteger` perde o que o usuário digitou (zeros à esquerda, campo vazio). O estado do campo é o **texto**; o número é derivado na hora de usar.
4. **Estado local com `remember`**: não sobrevive à rotação.
5. O catálogo registra como exemplo a função de preview (`InputTextOnlyNumbersPreview`), que aplica o tema e um contêiner por conta própria; exemplo de galeria deveria ser o composable, com o tema vindo de fora.

Versão de estado, que elimina 1 a 4:

```kotlin
@Composable
fun OnlyNumbersField(state: TextFieldState, modifier: Modifier = Modifier) {
    OutlinedTextField(
        state = state,
        modifier = modifier,
        inputTransformation = InputTransformation.onlyDigits,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}
// quem usa: val amount = state.text.toString().toBigIntegerOrNull()
```

**Follow-ups prováveis:**
- *E se eu só corrigir o `value`?* → funciona enquanto o estado for local e síncrono; o filtro no callback continua sendo o ponto frágil se o estado for para um `StateFlow`.

**O que diferencia uma resposta staff:** reconhecer o padrão (estado guardado no tipo de domínio em vez do texto) e que o crash só aparece num caminho que teste manual raramente percorre: selecionar tudo e apagar. É caso para teste automatizado.

🛠️ Exemplo: `InputTextOnlyNumbers` em [`InputTextOnlyNumbers.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/presentation/component/InputTextOnlyNumbers.kt). No app: Home → Text input → InputTransformation → Input Text Only Numbers.

---

### 13. [Sênior] O que é `OutputTransformation` e o que fica guardado no estado?

**Resposta curta:** é uma transformação aplicada só na **exibição**. O `TextFieldState` guarda o texto cru (os dígitos); a transformação recebe uma cópia num `TextFieldBuffer` e a altera para mostrar (parênteses, traço). Nada do que ela faz volta para o estado.

**Explicação aprofundada:** `PhoneScreen` guarda `"11987654321"` e mostra `(11) 98765-4321` com `PhoneOutputTransformation(mask = "(##) #####-####")`; a galeria tem a variante dos EUA só trocando a máscara. A consequência prática é a separação de papéis: quem envia ao servidor lê `state.text` e recebe os dígitos, sem precisar "desmascarar". A transformação roda toda vez que o texto precisa ser exibido e também define o que a semântica (leitor de tela, teste) enxerga. Dá para aplicar estilo a trechos (`addStyle` no buffer).

Compare os três mecanismos:

| | Roda quando | Muda o estado? | API |
|---|---|---|---|
| `InputTransformation` | o usuário edita | sim | campo de estado |
| `OutputTransformation` | o texto é exibido | não | campo de estado |
| `VisualTransformation` | o texto é exibido | não | campo de valor |

**Follow-ups prováveis:**
- *Quem limita a 11 dígitos?* → a máscara não limita nem filtra. Isso é papel de uma `InputTransformation` junto (o exemplo não tem; ver pergunta 14).
- *Posso usar `OutputTransformation` para esconder senha?* → existe campo próprio para isso (pergunta 17), que também cuida de teclado, cópia e semântica.

**O que diferencia uma resposta staff:** a separação "valor cru no estado, formato na borda" como princípio: o mesmo valor serve para rede, banco e análise, e o formato pode variar por país sem tocar em dados.

🛠️ Exemplo: `PhoneScreen` e `PhoneOutputTransformation` em [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt). No app: Home → Text input → OutputTransformation.

---

### 14. [Staff] Na máscara de telefone do exemplo, o cursor se comporta bem? Como você escreveria a transformação?

**Resposta curta:** não como está. O exemplo monta a string formatada e troca o texto inteiro com `replace(0, length, formatted)`. O campo calcula a posição do cursor a partir das edições feitas no buffer, e uma troca total não diz onde cada dígito foi parar. O jeito certo é **inserir** os separadores com `insert`, mantendo os dígitos onde estão.

**Explicação aprofundada:** a documentação de `OutputTransformation` descreve a regra: seleção e cursor são geridos pelo campo, e o cursor nunca fica dentro de um trecho inserido pela transformação. Com inserções pontuais, cada separador é um trecho pequeno e o cursor anda dígito a dígito. Com a troca total, o texto exibido inteiro é um único trecho substituído; a expectativa é o cursor só conseguir parar nas pontas. Verifique no aparelho: digite alguns dígitos e tente tocar no meio do número.

```kotlin
object BrPhoneOutputTransformation : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        // do fim para o começo, para os índices anteriores não mudarem
        if (length > 7) insert(7, "-")
        if (length > 2) insert(2, ") ")
        if (length > 0) insert(0, "(")
    }
}
```

Outros defeitos reais de `PhoneScreen.kt`:

1. **Marcadores `_`**: posições ainda não digitadas viram `_`. Eles fazem parte do texto exibido, então o leitor de tela e os testes de texto passam a ver `(11) 9____-____`. Dica de formato fica melhor em `placeholder` ou texto de apoio.
2. **Sem filtro de entrada**: letras são aceitas e exibidas dentro da máscara; dígitos além dos 11 ficam no estado, mas **não aparecem** (o laço só percorre a máscara). O usuário digita e não vê; o servidor recebe mais do que a tela mostrou.
3. **Sem `keyboardOptions`**: abre o teclado de texto para um telefone.
4. `PhoneOutputTransformation(mask = mask)` é criada a cada recomposição, e a classe não define `equals`. Use `remember(mask) { … }`, `data class` ou `object`.
5. Campo vazio retorna cedo e não mostra nada; aceitável, mas diferente do resto do comportamento (marcadores).

**Follow-ups prováveis:**
- *Máscara genérica por string (`"(##) #####-####"`) é boa ideia?* → é prática, e dá para implementá-la com `insert` percorrendo a máscara. O que não escala é telefone internacional: comprimento e formato variam por país; aí a formatação vem de uma biblioteca de números de telefone, não de máscara fixa.
- *Como testar o cursor?* → teste de UI que digita, move a seleção (`performTextInputSelection`) e digita de novo, verificando `state.text`; e teste manual com TalkBack.

**O que diferencia uma resposta staff:** máscara é componente de design system, com filtro, teclado, semântica e testes juntos. Cada time escrevendo a sua é como nascem os bugs de cursor que só aparecem em produção.

🛠️ Exemplo: `PhoneOutputTransformation` em [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt). No app: Home → Text input → OutputTransformation → Phone mask (BR).

---

### 15. [Sênior] No campo de valor, como funciona `VisualTransformation`? Quais são as regras do `OffsetMapping`?

**Resposta curta:** `VisualTransformation.filter` recebe o texto original e devolve `TransformedText`: o texto a exibir e um `OffsetMapping`, que converte posições de cursor nos dois sentidos (`originalToTransformed` e `transformedToOriginal`). O mapeamento precisa ser consistente: resultados dentro dos limites de cada texto e crescentes. Mapeamento errado dá cursor em lugar estranho ou exceção em tempo de execução.

**Explicação aprofundada:** `BrazilianCellphoneVisualTransformation` transforma `11987654321` em `(11) 98765-4321` e escreve o mapeamento à mão, por faixas. A ida está coerente. A volta tem um erro, verificável só lendo o código:

```kotlin
if (offset <= 3) return (offset - 1)…   // 3 → 2
if (offset <= 10) return (offset - 3)…  // 4 → 1, 5 → 2
```

A posição 4 do texto exibido (entre `)` e o espaço) devolve 1, **menor** que o resultado da posição 3. Tocar ali coloca o cursor depois do primeiro dígito, não depois do segundo. As posições 4 e 5 ficam dentro do separador `") "` e deveriam devolver 2. Outros pontos:

- O limite `coerceAtMost(15)` é aplicado também na volta, cujo teto correto é o tamanho do texto original (11), não o do exibido.
- O campo não filtra dígitos nem pede teclado de telefone: letras entram e são mascaradas como se fossem número.
- `BrazilianCellphoneVisualTransformation()` é instanciada a cada recomposição; como a classe não tem estado, um `object` ou `remember` evita recriar.
- O limite de 11 fica no `onValueChange` (`if (it.length <= MAX) …`): colar um texto maior é ignorado por inteiro.

É exatamente esse trabalho manual que a `OutputTransformation` elimina: lá o mapeamento sai das inserções (pergunta 14).

**Follow-ups prováveis:**
- *Como testar um `OffsetMapping`?* → teste de JVM puro: para cada posição do original, `transformedToOriginal(originalToTransformed(i)) == i`; e os resultados da volta devem ser crescentes e limitados ao tamanho do original, para textos de 0 a 11 caracteres.
- *`PasswordVisualTransformation` precisa de mapeamento?* → troca cada caractere por um, então o mapeamento é a identidade.

**O que diferencia uma resposta staff:** não confiar em revisão visual para esse tipo de código: teste de propriedade (ida e volta, monotonia) para todo `OffsetMapping` do app, ou migração para a API que não exige escrevê-lo.

🛠️ Exemplo: `BrazilianCellphoneTextField` em [`BrazillianCellphoneTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/presentation/component/BrazillianCellphoneTextField.kt). No app: Home → Text input → VisualTransformation → Brazilian Cellphone Text Field.

---

### 16. [Staff] Como você migraria centenas de campos de valor para a API de estado?

**Resposta curta:** de dentro para fora e sem "virada geral": primeiro os componentes de campo do design system ganham a variante de estado; depois as telas migram por prioridade (onde há bug de cursor, máscara ou formulário crítico); as duas APIs convivem durante a transição, com uma regra que impede novos usos da antiga.

**Explicação aprofundada:** o tópico VisualTransformation do app tem dois exemplos registrados e vazios, `BrazilianCellphoneMaskStateBased` e `BrazilianCellphoneMaskValueBased`: a comparação lado a lado ainda não foi escrita. É o exercício de migração em miniatura: a versão de valor é a da pergunta 15; a de estado junta `onlyDigits`, limite de tamanho e a `OutputTransformation` com `insert`. Tabela de conversão para a migração:

| Valor | Estado |
|---|---|
| `value`, `onValueChange` | `state: TextFieldState` |
| filtro no `onValueChange` | `inputTransformation` |
| `visualTransformation` | `outputTransformation` (ou campo seguro, para senha) |
| `singleLine`, `maxLines`, `minLines` | `lineLimits` |
| `keyboardActions` | `onKeyboardAction` |
| `StateFlow<String>` no ViewModel | `TextFieldState` (na tela ou no ViewModel, pergunta 5) |

Riscos a planejar: persistência (pergunta 6), ViewModels que hoje reagem a cada `onValueChange` (análise, validação) e passam a precisar de `snapshotFlow`, e testes de UI que dependem do texto exibido.

**Follow-ups prováveis:**
- *Dá para adaptar em vez de migrar?* → um adaptador que sincroniza `TextFieldState` com um `String` externo recria a volta assíncrona que a API nova elimina. Serve como ponte curta, não como destino.
- *Como medir que valeu?* → queda nos relatos e nos erros ligados a campos (cursor, caractere perdido), e conclusão de formulário (taxa de envio) nas telas migradas, comparadas com as não migradas.

**O que diferencia uma resposta staff:** plano com ordem, critério de prioridade, regra automatizada contra regressão, métrica de sucesso e data para remover a API antiga do design system.

🛠️ Exemplo: `BrazilianCellphoneMaskStateBased` em [`BrazilianCellphoneMaskStateBased.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/presentation/component/BrazilianCellphoneMaskStateBased.kt) e `BrazilianCellphoneMaskValueBased` em [`BrazilianCellphoneMaskValueBased.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/presentation/component/BrazilianCellphoneMaskValueBased.kt): os dois estão vazios (a galeria abre uma tela em branco). No app: Home → Text input → VisualTransformation.

---

### 17. [Sênior] O que `BasicSecureTextField` faz além de trocar as letras por bolinhas?

**Resposta curta:** é um campo de estado pré-configurado para senha: uma linha só, teclado de senha com correção automática desligada, ações de cortar, copiar e arrastar desativadas, semântica de senha para o leitor de tela, e o modo de ocultação (`textObfuscationMode`) como parâmetro.

**Explicação aprofundada:** os modos são `Visible` (mostra tudo), `RevealLastTyped` (mostra o último caractere digitado por um instante), `Hidden` (esconde tudo) e `System` (segue a configuração "mostrar senhas" do aparelho). Os exemplos alternam entre `Visible` e `RevealLastTyped` com um botão. Dois detalhes da documentação da própria API que os exemplos ignoram:

- `RevealLastTyped` **força** a revelação mesmo que o usuário tenha desligado "mostrar senhas" no sistema. Para respeitar a preferência, o modo é `System` (é o padrão das versões Material, `SecureTextField` e `OutlinedSecureTextField`).
- Com `Visible`, a recomendação é passar `KeyboardType.PasswordVisible` nas `keyboardOptions`, para o teclado saber que o conteúdo está visível.

Os exemplos usam a versão `Basic` com um `decorator` que desenha borda, botão de limpar e botão de mostrar/ocultar à mão. Num app com Material, `OutlinedSecureTextField` já traz rótulo, erro, ícones e cores do tema.

**Follow-ups prováveis:**
- *Dá para colar numa senha?* → sim; colar continua permitido (gerenciadores de senha dependem disso). O que sai é copiar e cortar.
- *A revelação do último caractere vale ao colar?* → não: o teste do projeto mostra que inserir vários caracteres de uma vez não revela nenhum; só a digitação de um caractere por vez.
- *E `PasswordVisualTransformation`?* → é o equivalente no campo de valor.

**O que diferencia uma resposta staff:** conhecer os padrões e por que existem (preferência do sistema, sinalização ao teclado), e escolher o componente Material em vez de redesenhar o campo, a menos que o design system exija.

🛠️ Exemplo: `StateBasedStatefulBasicSecurityTextField` em [`StateBasedStatefulBasicSecurityTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatefulBasicSecurityTextField.kt). No app: Home → Text input → Secure text field.

---

### 18. [Staff] O exemplo salva o estado do campo de senha no `SavedStateHandle`. Você aprovaria?

**Resposta curta:** não como padrão. O estado salvo sai do processo do app: vai num `Bundle` entregue ao sistema para sobreviver à morte do processo. Para senha, o padrão seguro é **não** salvar e pedir de novo. E o `TextFieldState.Saver` guarda mais que o texto: guarda também a seleção e o histórico de desfazer.

**Explicação aprofundada:** `BasicSecureTextFieldViewModel` faz `savedStateHandle.saveable(key = "secure_text_field_state", saver = TextFieldState.Saver) { TextFieldState() }`. O comentário diz que a **visibilidade** não é persistida por segurança (correto), mas a senha em si é; o teste `givenSavedText_whenViewModelIsRecreated_…` confirma que `"segredo"` volta do `Bundle`. A versão stateful tem o mesmo comportamento sem parecer: `rememberTextFieldState("")` usa `rememberSaveable` por baixo. Para não salvar: `remember { TextFieldState() }` na tela, ou `TextFieldState()` simples no ViewModel.

É uma troca entre conveniência (o usuário não redigita) e exposição. O que pesa na decisão: o tipo de segredo (senha de conta, PIN de cartão e código de segurança têm regras diferentes; dados de cartão têm norma própria do setor), o tempo que o segredo fica em memória e a política de segurança da empresa. Cuidados do mesmo grupo:

- nunca registrar o texto em log, análise ou relatório de falha (o exemplo de busca mostra `"Typing: ${state.text}"`: o mesmo padrão num campo de senha seria um vazamento);
- `FLAG_SECURE` na janela das telas sensíveis, para bloquear captura de tela e a miniatura na lista de apps recentes;
- limpar o campo depois do envio (`clearText()`); lembrar que `String` é imutável e fica na memória até ser coletada;
- enviar só por canal cifrado e não guardar localmente; para manter a sessão, usa-se token, não a senha.

**Follow-ups prováveis:**
- *E um formulário de cadastro longo, com senha no meio?* → salve os outros campos e deixe a senha de fora; ao restaurar, o usuário redigita só ela.
- *Como garantir que ninguém salve senha sem querer?* → o campo de senha do design system recebe o estado de um tipo próprio, criado só por uma função que não salva; e revisão de segurança para exceções.

**O que diferencia uma resposta staff:** não responder "nunca" nem "tanto faz": nomear o risco, o padrão seguro, quem decide as exceções (segurança) e como o padrão vira o caminho mais fácil para os outros times.

🛠️ Exemplo: `BasicSecureTextFieldViewModel` em [`BasicSecureTextFieldViewModel.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/viewmodel/BasicSecureTextFieldViewModel.kt) e o teste em [`StateBasedStatelessBasicSecureTextFieldTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatelessBasicSecureTextFieldTest.kt). No app: Home → Text input → Secure text field.

---

### 19. [Sênior] Qual a diferença entre as versões stateful e stateless do campo seguro? O `UiState` do exemplo é imutável?

**Resposta curta:** a stateful cria e guarda o próprio estado (`rememberTextFieldState`, `remember { mutableStateOf(false) }`); é fácil de usar e difícil de controlar de fora. A stateless recebe o estado e devolve eventos (`onTogglePasswordVisibility`, `onClearText`); um composable "Route" a liga ao ViewModel. O `UiState` do exemplo **não** é imutável, apesar do comentário: ele carrega um `TextFieldState`, que é mutável.

**Explicação aprofundada:** a separação Route/stateless é a que facilita preview e teste: o preview monta `BasicSecureTextFieldUiState(textFieldState = TextFieldState())` com callbacks vazios, e o teste injeta um ViewModel criado à mão. Sobre o `data class BasicSecureTextFieldUiState(val textFieldState: TextFieldState, val isPasswordVisible: Boolean)`:

- `copy(isPasswordVisible = …)` cria outro `UiState` que aponta para o **mesmo** `TextFieldState`. Digitar não gera emissão no `StateFlow`: a tela se atualiza porque lê o `TextFieldState` direto (estado de snapshot). Funciona, mas há dois mecanismos de observação dentro de um objeto que se apresenta como fotografia imutável.
- Comparar dois `UiState` (`equals`) compara o `TextFieldState` por identidade; um teste que guarda um `UiState` "antigo" vê o texto novo.
- `textObfuscationMode` como propriedade derivada de `isPasswordVisible` é boa decisão: não há como os dois divergirem.

Alternativa mais clara: o ViewModel expõe `val passwordState: TextFieldState` separado e um `StateFlow<UiState>` só com dados imutáveis (`isPasswordVisible`, erro, carregando).

Dois detalhes do Route: o parâmetro `modifier` é repassado ao campo interno, enquanto a `Box` de fora usa `Modifier.fillMaxSize()` fixo (o modifier recebido deveria ir no elemento mais externo); e os botões só são internos ao módulo por estarem no arquivo da versão stateful, que a stateless reaproveita.

**Follow-ups prováveis:**
- *Quando stateful é a escolha certa?* → componente pequeno cujo estado ninguém de fora precisa conhecer. O padrão comum é oferecer as duas formas: a stateless e uma stateful que a envolve.
- *`viewModel::togglePasswordVisibility` causa recomposição extra?* → a referência é estável enquanto a instância do ViewModel for a mesma; com o compilador atual, isso não costuma ser problema.

**O que diferencia uma resposta staff:** dizer com precisão o que "imutável" garante e apontar onde a garantia é só nominal; em revisão, é o tipo de comentário que evita um bug de estado meses depois.

🛠️ Exemplo: `StateBasedStatelessBasicSecureTextFieldRoute` em [`StateBasedStatelessBasicSecureTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatelessBasicSecureTextField.kt). No app: Home → Text input → Secure text field (e a Activity `StateBasedStatelessBasicSecureTextFieldActivity`).

---

### 20. [Sênior] O que você revisaria na acessibilidade do campo de senha do exemplo?

**Resposta curta:** quatro coisas: o tamanho da área de toque dos botões, o que o leitor de tela anuncia (rótulo do campo, ação dos botões, erro), o idioma dos textos, e o contraste em tema escuro.

**Explicação aprofundada:**

1. **Área de toque**: os dois botões recebem `Modifier.requiredSize(20.dp).padding(2.dp)`. O `IconButton` do Material reserva sozinho uma área mínima interativa de 48 dp, e `requiredSize(20.dp)` aplicado por fora força 20 dp, abaixo do mínimo recomendado. Confirme o alvo efetivo no aparelho (Scanner de acessibilidade) ou em teste (`assertTouchHeightIsEqualTo`). Para ícone pequeno com alvo grande, reduza o ícone e deixe o botão no tamanho padrão.
2. **Descrição dos botões**: o exemplo acerta ao descrever a **ação** ("Show password" / "Hide password"), e o comentário explica por quê. Mas os textos estão fixos em inglês no código; deveriam vir de `stringResource`. O botão de limpar tem um parâmetro `enabled` que é sempre `true` e uma descrição "No text to clear" que nunca é usada: código morto.
3. **Rótulo do campo**: a versão `Basic` não tem rótulo. O leitor de tela anuncia um campo de senha sem dizer qual. Dê um rótulo visível ou `contentDescription` na semântica; a versão Material resolve com `label`.
4. **Senha falada**: a propriedade de semântica de senha (o teste `…thenFieldIsMarkedAsPassword` verifica que ela existe) é o que faz o leitor de tela não soletrar o conteúdo. Ao mostrar a senha, o conteúdo passa a poder ser lido em voz alta: comportamento esperado, e motivo para o botão anunciar claramente o que vai fazer.
5. **Cores fixas**: `Color.LightGray` na borda e no fundo do botão de limpar não acompanham o tema.

**Follow-ups prováveis:**
- *Como anunciar erro de validação?* → `isError` nos campos Material marca o erro na semântica; para `Basic`, `Modifier.semantics { error("mensagem") }`. A mensagem visível deve ser a mesma.
- *Ordem de foco com teclado físico?* → campo, limpar, mostrar/ocultar; verifique com Tab.

**O que diferencia uma resposta staff:** acessibilidade como contrato do componente, com testes de semântica e de tamanho de alvo no CI, e não como uma revisão manual antes do lançamento.

🛠️ Exemplo: `ToggleIconLockPassword` e `ClearTextButton` em [`StateBasedStatefulBasicSecurityTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatefulBasicSecurityTextField.kt). No app: Home → Text input → Secure text field.

---

### 21. [Staff] Como você testa que a senha está realmente mascarada na tela?

**Resposta curta:** não pela semântica de texto: o nó do campo expõe o texto **cru** (`EditableText`), com ou sem máscara. O que prova a máscara é o texto que foi para o layout, lido do `TextLayoutResult`, e o tempo de revelação é controlado pelo relógio do teste.

**Explicação aprofundada:** os testes do projeto mostram as duas técnicas, rodando na JVM com Robolectric:

- `StateBasedStatefulBasicSecurityTextFieldTest.displayedText()` chama a ação de semântica `GetTextLayoutResult` e lê `layoutInput.text`: é o texto realmente desenhado. Com isso, verifica que inserir a senha inteira mostra só `•`, e que digitar letra a letra mostra `a`, depois `•b`, e, após `mainClock.advanceTimeBy(…)`, `••`.
- `StateBasedStatelessBasicSecureTextFieldTest` verifica o que o Route **entrega** ao campo (`textObfuscationMode` no `UiState`), a presença da propriedade de senha, e a restauração do estado.

Pontos fracos a apontar numa revisão:

1. Quatro testes da classe stateful são só roteiro: `givenTextField_whenRendered_…`, `givenEmptyField_whenTextIsTyped_…`, `givenShowPasswordTrue_…` e `givenMultipleRecompositions_…` não têm nenhuma verificação e **passam**. Teste vazio verde infla a contagem e esconde falta de cobertura; marque com `@Ignore("motivo")` ou implemente.
2. Um desses comentários diz que o componente "ainda não possui testTag", mas ele já tem: comentário desatualizado.
3. A constante de 2 000 ms é "tempo suficiente", não o tempo real da revelação; o teste não deve afirmar a duração exata, e não afirma.
4. O teste stateless verifica o modo no ViewModel, não o que foi desenhado; combinar com `displayedText()` fecharia a ponta.

**Follow-ups prováveis:**
- *Por que `@Config(application = Application::class)`?* → a `Application` real do app inicializa uma biblioteca com código nativo, que não roda na JVM; o teste usa uma vazia.
- *Vale teste de captura de tela para senha?* → para aparência do componente, sim; para a garantia de segurança, o teste de texto desenhado é mais direto e não depende de pixel.

**O que diferencia uma resposta staff:** separar "o que configurei" de "o que o usuário vê", cobrar os dois, e tratar teste vazio que passa como defeito, com regra no CI (por exemplo, falhar teste sem verificação).

🛠️ Exemplo: [`StateBasedStatefulBasicSecurityTextFieldTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatefulBasicSecurityTextFieldTest.kt) e [`StateBasedStatelessBasicSecureTextFieldTest.kt`](../../app/src/test/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatelessBasicSecureTextFieldTest.kt).

---

### 22. [Sênior] Como configurar o botão de ação do teclado e passar o foco para o próximo campo?

**Resposta curta:** `KeyboardOptions(imeAction = ImeAction.Next)` nos campos intermediários e `ImeAction.Done` (ou `Send`, `Search`) no último. Na API de estado, a reação fica em `onKeyboardAction`; sem ele, vale o comportamento padrão: `Next` move o foco, `Done` fecha o teclado.

**Explicação aprofundada:** `AllKeyBoardOptions` define só `keyboardType` em oito campos empilhados; nenhum define `imeAction`, então a ação fica a critério do teclado. Para um formulário, o esperado é "Próximo" até o último campo e "Concluir"/"Enviar" nele. `onKeyboardAction` recebe uma função `performDefaultAction`: você executa a sua lógica (validar, enviar) e decide se chama o padrão.

```kotlin
OutlinedTextField(
    state = emailState,
    keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Email,
        imeAction = ImeAction.Done,
        autoCorrectEnabled = false,
    ),
    onKeyboardAction = { performDefaultAction ->
        onSubmit()
        performDefaultAction() // fecha o teclado
    },
    lineLimits = TextFieldLineLimits.SingleLine,
)
```

Para foco manual: `FocusRequester` para focar um campo específico (por exemplo, o primeiro com erro) e `LocalFocusManager.current.moveFocus(FocusDirection.Down)`/`clearFocus()`. Para abrir ou fechar o teclado sem mexer no foco, `LocalSoftwareKeyboardController`.

**Follow-ups prováveis:**
- *Campo de várias linhas com `ImeAction.Done`?* → em campo de várias linhas, a tecla Enter insere quebra de linha; a ação do teclado pode não aparecer. Defina `lineLimits` conforme a intenção.
- *No campo de valor?* → `keyboardActions = KeyboardActions(onNext = { … }, onDone = { … })`.

**O que diferencia uma resposta staff:** conclusão de formulário é métrica de produto; teclado certo, ação certa e foco no campo com erro são ajustes pequenos com efeito mensurável, e devem vir prontos no componente de formulário.

🛠️ Exemplo: `AllKeyBoardOptions` em [`OutlinedTextFieldKeyboardOptions.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/keyboardoptions/presentation/component/OutlinedTextFieldKeyboardOptions.kt). No app: Home → Text input → Keyboard options.

---

### 23. [Sênior] O teclado abre e cobre o botão de enviar. Como resolver em Compose?

**Resposta curta:** a tela precisa reagir ao espaço ocupado pelo teclado. Com a tela de ponta a ponta (edge-to-edge), isso é feito com insets (as áreas ocupadas por barras do sistema e teclado): `Modifier.imePadding()` no contêiner, ou um `Scaffold` que repassa os insets, mais rolagem para o conteúdo que não couber.

**Explicação aprofundada:** `FormScreen` aplica `.imePadding().navigationBarsPadding()` na `Column`, e as Activities do projeto declaram `windowSoftInputMode="adjustResize"` no manifesto. Os modifiers de inset consomem o que aplicam, então os dois juntos não somam espaço em dobro quando o teclado está aberto. O que falta no exemplo: rolagem. Em tela pequena, com fonte grande ou em paisagem, o conteúdo pode não caber acima do teclado; `verticalScroll(rememberScrollState())` antes do `imePadding` resolve, e o campo em foco é trazido para a área visível. `AllKeyBoardOptions`, com oito campos numa `Column` sem rolagem nem inset, é o caso em que o problema aparece.

**Follow-ups prováveis:**
- *Botão fixo no rodapé, acima do teclado?* → o botão fica fora da área rolável (por exemplo, `bottomBar` do `Scaffold`) com `imePadding()`.
- *Fechar o teclado ao rolar?* → `Modifier.imeNestedScroll()` liga a rolagem ao teclado; confira o status da API na versão em uso.
- *Em lista (`LazyColumn`)?* → `contentPadding` com os insets, para o último item não ficar atrás do teclado.

**O que diferencia uma resposta staff:** padronizar um esqueleto de tela de formulário (insets, rolagem, botão de ação) no design system e testar em tela pequena, paisagem, fonte máxima e dobrável, em vez de cada tela redescobrir.

🛠️ Exemplo: `FormScreen` em [`FormScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/screen/FormScreen.kt). No app: Home → Text input → TextFieldState → Form.

---

### 24. [Staff] Como fazer os campos de login funcionarem com preenchimento automático e gerenciadores de senha?

**Resposta curta:** dizendo ao sistema o que cada campo é. Em Compose, pela semântica: `Modifier.semantics { contentType = ContentType.Username }` no campo de usuário e `ContentType.Password` (ou `NewPassword` no cadastro) no de senha. O serviço de preenchimento automático usa isso para sugerir e para oferecer salvar.

**Explicação aprofundada:** os campos de senha do projeto não declaram tipo de conteúdo, então um gerenciador de senha depende de adivinhar. Além do tipo de conteúdo:

- não bloquear colar no campo de senha (o campo seguro já permite) e não usar filtros que rejeitem a senha preenchida (um limite de tamanho com rejeição, por exemplo, descarta uma senha longa inteira);
- o preenchimento chega como entrada do usuário: passa pela `InputTransformation` e não revela o último caractere;
- para login moderno, a API de credenciais do Android (Credential Manager) reúne senha salva, chave de acesso (*passkey*) e login federado numa única folha; o formulário passa a ser o caminho alternativo.

Não há exemplo no app; a API de preenchimento automático do Compose mudou entre versões, então confira os nomes na versão em uso antes de escrever o exemplo.

**Follow-ups prováveis:**
- *Como testar?* → manualmente com o gerenciador do sistema e um de terceiros; em teste de UI, verificando a propriedade de semântica de tipo de conteúdo no nó.
- *Código de verificação por SMS?* → há tipo de conteúdo próprio para código de uso único; e a API de leitura de SMS com consentimento evita pedir permissão de SMS.

**O que diferencia uma resposta staff:** ligar ao funil: login que funciona com gerenciador de senha e chave de acesso reduz abandono e chamados de suporte; é decisão de plataforma (um componente de login para o app todo), não de tela.

🛠️ Exemplo: sem exemplo no app ainda (bom candidato para o tópico Secure text field).

---

### 25. [Staff] Como você desenharia o componente de campo de formulário padrão para 40 times?

**Resposta curta:** uma família pequena de componentes sobre a API de estado, cada um com um papel (texto, número, telefone, senha, busca), que já traz o que as perguntas anteriores mostraram ser fácil de errar: filtro, formato de exibição, teclado, ação, semântica, erro e teste. A tela escolhe o papel e fornece o `TextFieldState`; não monta transformação à mão.

**Explicação aprofundada:** os exemplos desta categoria são, somados, a lista do que o componente precisa resolver:

- **Estado**: recebe `TextFieldState`; regra escrita para onde ele mora e o que é salvo (perguntas 5, 6 e 18).
- **Entrada**: filtros reutilizáveis como objetos estáveis (`onlyDigits` sem `get()` que recria), com a escolha entre rejeitar e cortar explícita (perguntas 9 e 10).
- **Exibição**: `OutputTransformation` com `insert`, testada para cursor (pergunta 14); nenhum `OffsetMapping` manual novo (pergunta 15).
- **Teclado**: tipo, ação e correção automática definidos pelo papel (perguntas 11 e 22).
- **Validação**: estado de erro que só aparece depois da interação, com mensagem visível e na semântica (perguntas 7 e 20).
- **Segurança**: campo de senha que não salva, não registra em log e declara o tipo de conteúdo (perguntas 18 e 24).
- **Teste**: cada componente com teste de UI na JVM (digitar, colar, limite, máscara, semântica) e capturas de tela por tema e escala de fonte (perguntas 8 e 21).

Para a adoção: migração incremental (pergunta 16), regra automatizada que restringe o uso direto de `BasicTextField` e de `VisualTransformation` fora do design system, documentação com exemplos executáveis (a própria galeria do app) e um canal para os times pedirem papéis novos em vez de criarem variantes locais.

**Follow-ups prováveis:**
- *Como evitar que o componente vire um monstro de 40 parâmetros?* → papéis separados em vez de um campo configurável, e espaços (slots) para o que varia de verdade (ícones, texto de apoio).
- *Como saber que está funcionando?* → adoção (porcentagem de campos pelo design system), defeitos de campo por versão, e taxa de conclusão dos formulários principais.

**O que diferencia uma resposta staff:** falar de dono, de migração, de métrica e de como tornar o caminho certo o mais fácil, não só da API do componente.

🛠️ Exemplo: todos os tópicos da categoria; os mais próximos de um componente reutilizável são `InputTransformation.onlyDigits` em [`InputTransformations.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/core/common/InputTransformations.kt) e `PhoneOutputTransformation` em [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt). No app: Home → Text input.

---

### 26. [Staff] Code review: o que está errado?

```kotlin
class LoginViewModel : ViewModel() {
    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    fun onPasswordChange(value: String) {
        viewModelScope.launch(Dispatchers.Default) {
            _password.value = value.filter { !it.isWhitespace() }.take(32)
        }
    }
}

@Composable
fun PasswordField(viewModel: LoginViewModel) {
    val password by viewModel.password.collectAsState()
    var visible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = password,
        onValueChange = viewModel::onPasswordChange,
        label = { Text("Senha") },
        visualTransformation =
            if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        trailingIcon = {
            Icon(
                Icons.Filled.Lock,
                contentDescription = "Cadeado",
                modifier = Modifier.size(20.dp).clickable { visible = !visible },
            )
        },
    )
    Log.d("Login", "senha: $password")
}
```

**Problemas:**
1. **Volta assíncrona**: cada tecla vai para outra thread, é filtrada e só então volta pelo `StateFlow`. O campo recebe valores atrasados e diferentes do que o teclado enviou: cursor que pula e caracteres perdidos (pergunta 1).
2. **Teclado errado**: `KeyboardType.Text` num campo de senha deixa o teclado tratar o conteúdo como texto comum (sugestões, correção, aprendizado de palavras). Senha pede teclado de senha (perguntas 11 e 17).
3. **Visibilidade salva**: `rememberSaveable` restaura `visible = true` depois da morte do processo; a senha volta exposta. O projeto acerta isso de propósito na versão stateless (pergunta 18).
4. **Senha no log**, e ainda no corpo do composable: é escrita a cada recomposição (pergunta 18).
5. **Botão de mostrar/ocultar**: alvo de 20 dp, `clickable` sem papel de botão, descrição do objeto ("Cadeado") em vez da ação, e ícone que não muda com o estado (pergunta 20).
6. **Filtro com corte silencioso** (`take(32)`): uma senha colada de um gerenciador é truncada sem aviso, e o login falha sem explicação (perguntas 10 e 24).
7. O composable recebe o ViewModel inteiro e não tem `modifier`: difícil de testar, de ver em preview e de posicionar (pergunta 19).

**Versão corrigida:**

```kotlin
class LoginViewModel : ViewModel() {
    // Sem SavedStateHandle de propósito: a senha não é salva.
    val passwordState = TextFieldState()

    fun submit() {
        val password = passwordState.text.toString()
        // autenticar; ao terminar: passwordState.clearText()
    }
}

private object NoWhitespace : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (asCharSequence().any { it.isWhitespace() }) revertAllChanges()
    }
}

@Composable
fun PasswordField(
    state: TextFieldState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedSecureTextField(
        state = state,
        modifier = modifier.semantics { contentType = ContentType.Password },
        label = { Text(stringResource(R.string.password_label)) },
        inputTransformation = NoWhitespace,
        textObfuscationMode =
            if (visible) TextObfuscationMode.Visible else TextObfuscationMode.System,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (visible) KeyboardType.PasswordVisible else KeyboardType.Password,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done,
        ),
        onKeyboardAction = { performDefaultAction ->
            onSubmit()
            performDefaultAction()
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector =
                        if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(
                        if (visible) R.string.hide_password else R.string.show_password,
                    ),
                )
            }
        },
    )
}
```

O texto mora num `TextFieldState` (sem volta assíncrona); a visibilidade é `remember` simples; o limite de tamanho saiu do campo (quem valida o tamanho é a regra de senha, com mensagem); o botão tem o alvo padrão do `IconButton` e descreve a ação. Os recursos de texto (`R.string.…`) são ilustrativos. 🛠️ Exemplo: compare com `StateBasedStatelessBasicSecureTextField` em [`StateBasedStatelessBasicSecureTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatelessBasicSecureTextField.kt). No app: Home → Text input → Secure text field.

---

**Pergunta-síntese para treinar em voz alta:** *"Desenhe a tela de cadastro de um app financeiro usado por milhões de pessoas: nome, CPF e celular com máscara, e-mail, senha e confirmação. Onde mora o estado de cada campo e o que sobrevive à rotação e à morte do processo? Que filtros de entrada e formatos de exibição você usa, e por que não `VisualTransformation`? Como ficam teclado, ação e foco entre os campos, o comportamento com o teclado aberto, o leitor de tela e o gerenciador de senhas? O que nunca é salvo nem registrado? E que testes rodam no PR para garantir cursor, máscara, validação e restauração?"*
