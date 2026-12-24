package com.br.showcasejetpackcompose.ui.examples.input.modifier.clickable

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.br.showcasejetpackcompose.ui.examples.input.modifler.clickable.CustomScaleClickableBox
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