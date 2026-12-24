package com.br.showcasejetpackcompose.feature.clickable.presentation.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.br.showcasejetpackcompose.feature.clickable.presentation.component.CustomScaleClickableBox
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CustomScaleClickableBoxUITest {

    @get:Rule
    val composeRule = createComposeRule()


    @Test
    fun test() {
        composeRule.setContent {
            CustomScaleClickableBox()
        }
    }
}