package com.br.showcasejetpackcompose.feature.flowlayout.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.br.showcasejetpackcompose.core.common.MaterialColors

@Composable
fun BoxItemsDifferentHeight(modifier: Modifier = Modifier) {
    BoxItem(
        modifier = modifier
            .width(50.dp)
            .height(48.dp),
        color = MaterialColors.Amber300
    )
    BoxItem(
        modifier = modifier
            .width(70.dp)
            .height(100.dp),
        color = MaterialColors.Blue300
    )
    BoxItem(
        modifier = modifier
            .width(96.dp)
            .height(120.dp),
        color = MaterialColors.Cyan300
    )
    BoxItem(
        modifier = modifier
            .width(40.dp)
            .height(110.dp),
        color = MaterialColors.DeepPurple300
    )

    BoxItem(
        modifier = modifier
            .width(150.dp)
            .height(90.dp),
        color = MaterialColors.Green300
    )
    BoxItem(
        modifier = modifier
            .width(60.dp)
            .height(70.dp),
        color = MaterialColors.Red300
    )
    BoxItem(
        modifier = modifier
            .width(102.dp)
            .height(30.dp),
        color = MaterialColors.Purple300
    )
    BoxItem(
        modifier = modifier
            .width(42.dp)
            .height(90.dp),
        color = MaterialColors.Teal300
    )

    BoxItem(
        modifier = modifier
            .width(50.dp)
            .height(40.dp),
        color = MaterialColors.Pink300
    )
    BoxItem(
        modifier = modifier
            .width(120.dp)
            .height(30.dp),
        color = MaterialColors.Lime300
    )
    BoxItem(
        modifier = modifier
            .width(110.dp)
            .height(50.dp),
        color = MaterialColors.Yellow300
    )
    BoxItem(
        modifier = modifier
            .width(90.dp)
            .height(120.dp),
        color = MaterialColors.DeepPurple300
    )
}

@Composable
fun BoxItems() {
    BoxItem(
        modifier = Modifier.width(50.dp),
        color = MaterialColors.Amber300
    )
    BoxItem(
        modifier = Modifier.width(70.dp),
        color = MaterialColors.Blue300
    )
    BoxItem(
        modifier = Modifier.width(96.dp),
        color = MaterialColors.Cyan300
    )
    BoxItem(
        modifier = Modifier.width(40.dp),
        color = MaterialColors.DeepPurple300
    )

    BoxItem(
        modifier = Modifier.width(150.dp),
        color = MaterialColors.Green300
    )
    BoxItem(
        modifier = Modifier.width(60.dp),
        color = MaterialColors.Red300
    )
    BoxItem(
        modifier = Modifier.width(102.dp),
        color = MaterialColors.Purple300
    )
    BoxItem(
        modifier = Modifier.width(42.dp),
        color = MaterialColors.Teal300
    )

    BoxItem(
        modifier = Modifier.width(50.dp),
        color = MaterialColors.Pink300
    )
    BoxItem(
        modifier = Modifier.width(120.dp),
        color = MaterialColors.Lime300
    )
    BoxItem(
        modifier = Modifier.width(110.dp),
        color = MaterialColors.Yellow300
    )
    BoxItem(
        modifier = Modifier.width(90.dp),
        color = MaterialColors.DeepPurple300
    )
}

@Composable
fun BoxItem(modifier: Modifier = Modifier, color: Color) {
    Box(
        modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .height(48.dp)
    )
}
