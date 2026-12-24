package com.br.showcasejetpackcompose.feature.easing.presentation.component

import androidx.compose.animation.core.Easing

/*
    Set a custom easing function
    https://developer.android.com/develop/ui/compose/animation/customize#easing
 */
val CustomEasing = Easing { fraction -> fraction * fraction }
