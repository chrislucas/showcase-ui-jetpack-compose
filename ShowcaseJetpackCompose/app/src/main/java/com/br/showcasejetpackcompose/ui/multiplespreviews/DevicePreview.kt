package com.br.justcomposelabs.tutorial.medium.multiplespreviews

import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

private const val DEVICES = "DEVICES"

@Preview(
    name = "Phone_PIXEL_2",
    group = DEVICES,
    device = Devices.PIXEL_2,
    showSystemUi = true,
)
@Preview(
    name = "Tablet_PIXEL_C",
    group = DEVICES,
    device = Devices.PIXEL_C,
    showSystemUi = true,
)

@Preview(
    name = "PIXEL_TABLET",
    group = DEVICES,
    device = Devices.PIXEL_TABLET,
    showSystemUi = true,
)
annotation class DevicePreview
