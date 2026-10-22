package com.br.showcasejetpackcompose.ui.examples.input.text.basicsecuritytextfield

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/*
    https://developer.android.com/develop/ui/compose/quick-guides/content/show-hide-password?hl=pt-br

    - Essa implementacao exige que o minSdk esteja na api 21+

    - A função PasswordTextField desse link oficial da documentação é Stateful.
 */

@Preview(showBackground = true)
@Composable
fun StateBasedStatefulBasicSecurityTextField() {
    val textFieldState = rememberTextFieldState() // remember { TextFieldState() }
    var showPassword by remember { mutableStateOf(false) }

    BasicSecureTextField(
        state = textFieldState,
        textObfuscationMode = if (showPassword) {
            TextObfuscationMode.Visible
        } else {
            TextObfuscationMode.RevealLastTyped
        },
        modifier = Modifier.fillMaxWidth()
            .padding(6.dp)
            .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
            .padding(6.dp),
        decorator = { innerTextField ->
            innerTextField()
        }
    )
}
