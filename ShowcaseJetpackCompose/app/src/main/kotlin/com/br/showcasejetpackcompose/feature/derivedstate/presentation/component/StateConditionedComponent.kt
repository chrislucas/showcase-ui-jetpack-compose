package com.br.showcasejetpackcompose.feature.derivedstate.presentation.component

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.br.showcasejetpackcompose.core.common.ComponentLifecycleAware

@Preview(showBackground = true, showSystemUi = false)
@Composable
internal fun StateConditionedComponent(state: Lifecycle.State = Lifecycle.State.STARTED) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentState by lifecycleOwner.lifecycle.currentStateAsState()
    val ctx = LocalContext.current
    ComponentLifecycleAware(minActiveState = state, onStateActive = {
        Toast.makeText(
            ctx,
            "State is $currentState",
            Toast.LENGTH_SHORT
        ).show()
    }) {
        val content = if (currentState.isAtLeast(state)) {
            "Estado atual ativo: $currentState"
        } else {
            "Estado atual inativo: $currentState"
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Current state is $content",
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.None
                    )
                )
            )
        }
    }
}
