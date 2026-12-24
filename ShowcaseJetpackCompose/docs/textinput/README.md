# Text input

TextFieldState, transformações de entrada e saída, campos seguros.

> No app: **Home → Text input** → tópico → galeria de exemplos.
> Perguntas e respostas (sênior → staff): [`02_perguntas_e_respostas.md`](02_perguntas_e_respostas.md).
> Arquitetura do projeto e como adicionar um tópico: [`../../ARQUITETURA.md`](../../ARQUITETURA.md).

## Tópicos

| Tópico | Feature | Exemplos | Activities | Só anotações |
|---|---|---|---|---|
| [TextFieldState](#textfieldstate) | `feature/textfieldstate/` | 4 | 0 | 1 |
| [InputTransformation](#inputtransformation) | `feature/inputtransformation/` | 3 | 0 | 0 |
| [OutputTransformation](#outputtransformation) | `feature/outputtransformation/` | 2 | 0 | 0 |
| [VisualTransformation](#visualtransformation) | `feature/visualtransformation/` | 3 | 0 | 0 |
| [Secure text field](#secure-text-field) | `feature/securetextfield/` | 2 | 2 | 0 |
| [Keyboard options](#keyboard-options) | `feature/keyboardoptions/` | 1 | 0 | 0 |

## Exemplos por tópico

### TextFieldState

Pasta: [`feature/textfieldstate/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Basic Text Input Search | `BasicTextInputSearch` | [`BasicObserverTextState.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicObserverTextState.kt) |
| Simple Text Field State | `SimpleTextFieldState` | [`BasicTextFieldState.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicTextFieldState.kt) |
| Basic Text Field State | `BasicTextFieldState` | [`BasicTextFieldStateSample.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/BasicTextFieldStateSample.kt) |
| Form | `FormScreen` | [`FormScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/screen/FormScreen.kt) |

Só anotações (sem exemplo executável ainda): [`ConfigureTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/textfieldstate/presentation/component/ConfigureTextField.kt).

### InputTransformation

Pasta: [`feature/inputtransformation/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Input Text Only Numbers | `InputTextOnlyNumbersPreview` | [`InputTextOnlyNumbers.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/presentation/component/InputTextOnlyNumbers.kt) |
| Input Transformation Only Number Max Length | `InputTransformationOnlyNumberMaxLength` | [`InputTransformationOnlyNumberMaxLength.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/presentation/component/InputTransformationOnlyNumberMaxLength.kt) |
| Input Text Only Digit | `InputTextOnlyDigit` | [`InputTransformationOnlyNumberMaxLength.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/inputtransformation/presentation/component/InputTransformationOnlyNumberMaxLength.kt) |

### OutputTransformation

Pasta: [`feature/outputtransformation/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Phone mask (BR) | `PhoneScreen` | [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt) |
| Phone mask (US) | `PhoneScreen` | [`PhoneScreen.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/outputtransformation/presentation/component/PhoneScreen.kt) |

### VisualTransformation

Pasta: [`feature/visualtransformation/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| Brazilian Cellphone Mask State Based | `BrazilianCellphoneMaskStateBased` | [`BrazilianCellphoneMaskStateBased.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/presentation/component/BrazilianCellphoneMaskStateBased.kt) |
| Brazilian Cellphone Mask Value Based | `BrazilianCellphoneMaskValueBased` | [`BrazilianCellphoneMaskValueBased.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/presentation/component/BrazilianCellphoneMaskValueBased.kt) |
| Brazilian Cellphone Text Field | `BrazilianCellphoneTextField` | [`BrazillianCellphoneTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/visualtransformation/presentation/component/BrazillianCellphoneTextField.kt) |

### Secure text field

Pasta: [`feature/securetextfield/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| State Based Stateful Basic Security Text Field | `StateBasedStatefulBasicSecurityTextField` | [`StateBasedStatefulBasicSecurityTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatefulBasicSecurityTextField.kt) |
| State Based Stateless Basic Secure Text Field Route | `StateBasedStatelessBasicSecureTextFieldRoute` | [`StateBasedStatelessBasicSecureTextField.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/component/StateBasedStatelessBasicSecureTextField.kt) |

| Activity (aberta por `ActivityDestination`) | Arquivo |
|---|---|
| `StateBasedStatefulBasicSecurityTextFieldActivity` | [`StateBasedStatefulBasicSecurityTextFieldActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/screen/StateBasedStatefulBasicSecurityTextFieldActivity.kt) |
| `StateBasedStatelessBasicSecureTextFieldActivity` | [`StateBasedStatelessBasicSecureTextFieldActivity.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/securetextfield/presentation/screen/StateBasedStatelessBasicSecureTextFieldActivity.kt) |

### Keyboard options

Pasta: [`feature/keyboardoptions/`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/keyboardoptions/)

| Exemplo na galeria | Composable | Arquivo |
|---|---|---|
| All Key Board Options | `AllKeyBoardOptions` | [`OutlinedTextFieldKeyboardOptions.kt`](../../app/src/main/kotlin/com/br/showcasejetpackcompose/feature/keyboardoptions/presentation/component/OutlinedTextFieldKeyboardOptions.kt) |

## Notas de estudo desta categoria

- [`saved_state_handle_textfieldstate_approaches.md`](saved_state_handle_textfieldstate_approaches.md)
