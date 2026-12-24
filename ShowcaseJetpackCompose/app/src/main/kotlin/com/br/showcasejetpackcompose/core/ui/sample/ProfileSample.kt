package com.br.showcasejetpackcompose.core.ui.sample

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val name: String,
    val age: Int?,
)

@Composable
fun NameComponent(name: String) {
    Text(
        text = "Name: ${name.takeIf { it.isNotBlank() } ?: "..."}",
        modifier = Modifier.padding(top = 16.dp),
        style = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineBreak = LineBreak.Simple
        ),
    )
}

@Composable
fun AgeComponent(age: String) {
    Text(
        text = "Age: ${age.takeIf { it.isNotBlank() } ?: "..."}",
        modifier = Modifier.padding(top = 16.dp),
        style = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    )
}
