package com.br.showcasejetpackcompose.ui.multiplespreviews

import androidx.compose.ui.tooling.preview.Preview

@Preview(
    showBackground = true,
    name = "Portrait",
    device = "spec:width=360dp,height=640dp,dpi=480,orientation=portrait"
)
@Preview(
    showBackground = true,
    name = "Landscape",
    device = "spec:width=360dp,height=640dp,dpi=480,orientation=landscape"
)
annotation class DeviceOrientationPreview
