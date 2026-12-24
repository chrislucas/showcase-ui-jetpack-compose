package com.br.showcasejetpackcompose.feature.switchcomponent.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.designsystem.ShowcaseJetpackComposeTheme

@Composable
fun SwitchExample() {
    var notifications by remember { mutableStateOf(true) }
    var darkRoom by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription =
                        "Notificações push, ${if (notifications) "activadas. Interruptor ligado." else "desactivadas. Interruptor desligado."}"
                },
        ) {
            Text(
                text = "Notificações push",
                style = MaterialTheme.typography.bodyLarge,
            )
            Switch(
                checked = notifications,
                onCheckedChange = { notifications = it },
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "Modo sala escura",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics {
                    contentDescription =
                        if (darkRoom) {
                            "Modo sala escura, interruptor ligado"
                        } else {
                            "Modo sala escura, interruptor desligado"
                        }
                },
            )
            Switch(
                checked = darkRoom,
                onCheckedChange = { darkRoom = it },
                modifier = Modifier.semantics {
                    contentDescription =
                        if (darkRoom) {
                            "Ligado."
                        } else {
                            "Desligado."
                        }
                },
            )
        }
        Switch(
            checked = false,
            onCheckedChange = null,
            enabled = false,
            modifier = Modifier.semantics {
                contentDescription = "Definições bloqueadas, interruptor só leitura, desactivado."
            },
        )
        Text(
            "Último interruptor apenas leitura (desabilitado)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { contentDescription = "Definições bloqueadas" },
        )
    }
}

@Preview(showBackground = true, name = "Switches")
@Composable
private fun SwitchExamplePreview() {
    ShowcaseJetpackComposeTheme(dynamicColor = false) {
        SwitchExample()
    }
}
