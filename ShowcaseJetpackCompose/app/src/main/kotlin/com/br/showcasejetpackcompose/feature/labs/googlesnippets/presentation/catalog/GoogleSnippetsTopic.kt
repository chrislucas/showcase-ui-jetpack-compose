package com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.catalog

import com.br.showcasejetpackcompose.core.ui.ExampleModel
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.core.ui.TopicActivity
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.DirectionalMotionBlurImageComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.HorizontalProgressiveBlurImageComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.RectangleImagemComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.RoundedCornerShapeImagemComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.SongListTopBottomBlurComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.UnboundedImagemComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.UniformBlurImageComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.UsingBlurScopeComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.component.VerticalProgressiveBlurImageComponent
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.screen.DirectionalMotionBlurImageActivity
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.screen.GoogleSnippetsStudiesActivity
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.screen.ProgressiveBlurImageComponentActivity
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.screen.UniformBlurActivity

/** Registro do tópico no catálogo da Home ([com.br.showcasejetpackcompose.core.navigation.catalog]). */
val googleSnippetsTopic = Topic(
    id = "googlesnippets",
    title = "Google snippets",
    examples = listOf(
        ExampleModel(
            title = "Directional Motion Blur Image",
            description = "DirectionalMotionBlur.kt",
            fullScreenSlide = true,
            content = { DirectionalMotionBlurImageComponent() },
        ),
        ExampleModel(
            title = "Rounded Corner Shape Imagem",
            description = "ProgressiveBlurControlEdgeClipping.kt",
            fullScreenSlide = true,
            content = { RoundedCornerShapeImagemComponent() },
        ),
        ExampleModel(
            title = "Rectangle Imagem",
            description = "ProgressiveBlurControlEdgeClipping.kt",
            fullScreenSlide = true,
            content = { RectangleImagemComponent() },
        ),
        ExampleModel(
            title = "Unbounded Imagem",
            description = "ProgressiveBlurControlEdgeClipping.kt",
            fullScreenSlide = true,
            content = { UnboundedImagemComponent() },
        ),
        ExampleModel(
            title = "Vertical Progressive Blur Image",
            description = "ProgressiveBlurImageComponent.kt",
            fullScreenSlide = true,
            content = { VerticalProgressiveBlurImageComponent() },
        ),
        ExampleModel(
            title = "Horizontal Progressive Blur Image",
            description = "ProgressiveBlurImageComponent.kt",
            fullScreenSlide = true,
            content = { HorizontalProgressiveBlurImageComponent() },
        ),
        ExampleModel(
            title = "Song List Top Bottom Blur",
            description = "SongListTopBottomBlurExample.kt",
            fullScreenSlide = true,
            content = { SongListTopBottomBlurComponent() },
        ),
        ExampleModel(
            title = "Uniform Blur Image",
            description = "UniformBlur.kt",
            fullScreenSlide = true,
            content = { UniformBlurImageComponent() },
        ),
        ExampleModel(
            title = "Using Blur Scope",
            description = "UsingBlurScopeComponent.kt",
            fullScreenSlide = true,
            content = { UsingBlurScopeComponent() },
        ),
    ),
    activities = listOf(
        TopicActivity(title = "Directional Motion Blur Image", activity = DirectionalMotionBlurImageActivity::class),
        TopicActivity(title = "Google Snippets Studies", activity = GoogleSnippetsStudiesActivity::class),
        TopicActivity(title = "Progressive Blur Image", activity = ProgressiveBlurImageComponentActivity::class),
        TopicActivity(title = "Uniform Blur", activity = UniformBlurActivity::class),
    ),
    notes = listOf("PolygonShapesAndMorphing.kt", "ProgressiveBlur.kt"),
)
