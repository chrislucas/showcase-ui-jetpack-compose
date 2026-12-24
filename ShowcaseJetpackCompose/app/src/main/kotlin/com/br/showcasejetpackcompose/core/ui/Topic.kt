package com.br.showcasejetpackcompose.core.ui

import android.app.Activity
import kotlin.reflect.KClass

/** Uma categoria da Home: agrupa tópicos (features) do mesmo assunto. */
data class Category(
    val id: String,
    val title: String,
    val description: String,
    val topics: List<Topic>,
)

/**
 * Um tópico = uma feature em `feature/<id>/`.
 *
 * @param examples composables mostrados na galeria do tópico.
 * @param activities exemplos que são uma Activity própria (abertos pela navegação).
 * @param notes arquivos do tópico que ainda são só anotações, sem exemplo executável.
 */
data class Topic(
    val id: String,
    val title: String,
    val examples: List<ExampleModel> = emptyList(),
    val activities: List<TopicActivity> = emptyList(),
    val notes: List<String> = emptyList(),
)

data class TopicActivity(
    val title: String,
    val activity: KClass<out Activity>,
)
