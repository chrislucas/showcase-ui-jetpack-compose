package com.br.showcasejetpackcompose.ui.examples.components.animation.easing

import androidx.compose.animation.core.Easing

/*
    Set a custom easing function
    https://developer.android.com/develop/ui/compose/animation/customize#easing
 */
val CustomEasing = Easing { fraction -> fraction * fraction }
