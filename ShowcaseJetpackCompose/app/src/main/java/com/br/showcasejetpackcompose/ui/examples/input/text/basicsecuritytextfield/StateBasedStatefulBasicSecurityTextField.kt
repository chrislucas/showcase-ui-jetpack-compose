package com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.ui.examples.google.snippets.ui.theme.ShowcaseJetpackComposeTheme

/*
    https://developer.android.com/develop/ui/compose/quick-guides/content/show-hide-password?hl=pt-br

    - Essa implementacao exige que o minSdk esteja na api 21+

    - A função PasswordTextField desse link oficial da documentação é Stateful.
 */

@Composable
fun StateBasedStatefulBasicSecurityTextField(
    modifier: Modifier = Modifier
) {
    val textFieldState = rememberTextFieldState("")
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize().testTag("StateBasedStatefulBasicSecurityTextField"),
        contentAlignment = Alignment.Center,
    ) {
        BasicSecureTextField(
            state = textFieldState,
            textObfuscationMode = if (showPassword) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.RevealLastTyped
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .border(
                    1.dp,
                    Color.LightGray,
                    RoundedCornerShape(4.dp)
                ).padding(6.dp)
                .testTag("BasicSecureTextField"),
            decorator = { innerTextField ->

                /*
                    Serve para organizar os ícones e o campo de texto lado a lado
                 */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(6.dp)
                            .testTag("BasicSecureRealTextField")
                    ) {
                        // O campo de texto real ocupa o espaço restante
                        innerTextField()
                    }

                    if (textFieldState.text.isNotEmpty()) {
                        ClearTextButton(
                            modifier = Modifier
                                .requiredSize(20.dp)
                                .padding(2.dp)
                                .testTag("ClearTextButton"),
                            enabled = true,
                            onClick = {
                                textFieldState.edit {
                                    replace(0, length, "")
                                }
                            }
                        )
                    }

                    // O ícone para mostrar/ocultar a senha, ao lado do botão de limpar
                    ToggleIconLockPassword(
                        modifier = Modifier
                            .requiredSize(20.dp)
                            .padding(2.dp),
                        isPasswordVisible = showPassword,
                        onClick = { showPassword = !showPassword }
                    )
                }
            }
        )
    }
}

@Composable
internal fun ToggleIconLockPassword(
    modifier: Modifier,
    isPasswordVisible: Boolean,
    icon: (Boolean) -> ImageVector = { isTextVisible ->
        if (isTextVisible) {
            Icons.Filled.LockOpen
        } else {
            Icons.Filled.Lock
        }
    },
    // A descrição deve dizer o que o clique FAZ (ação), não o estado atual:
    // senha visível -> o clique oculta; senha oculta -> o clique mostra.
    contentDescription: (Boolean) -> String = { isTextVisible ->
        if (isTextVisible) {
            "Hide password"
        } else {
            "Show password"
        }
    },
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = icon(isPasswordVisible),
            contentDescription = contentDescription(isPasswordVisible)
        )
    }
}

@Composable
internal fun ClearTextButton(
    modifier: Modifier,
    enabled: Boolean,
    contentDescription: (Boolean) -> String = {
        if (it) {
            "Clear text"
        } else {
            "No text to clear"
        }
    },
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = contentDescription(enabled),
            modifier = Modifier
                .background(
                    color = Color.LightGray,
                    shape = RoundedCornerShape(50)
                )
                .padding(4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StateBasedStatefulBasicSecurityTextFieldPreview() {
    ShowcaseJetpackComposeTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            StateBasedStatefulBasicSecurityTextField()
        }
    }
}
