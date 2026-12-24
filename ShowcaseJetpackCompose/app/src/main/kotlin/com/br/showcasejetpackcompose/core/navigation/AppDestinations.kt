package com.br.showcasejetpackcompose.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Chaves de navegação. `@Serializable` permite que o back stack sobreviva à morte do processo. */
@Serializable
data object HomeDestination : NavKey

/** Lista de tópicos de uma categoria do [catalog]. */
@Serializable
data class CategoryDestination(val categoryId: String) : NavKey

/** Galeria de exemplos de um tópico (uma feature). */
@Serializable
data class TopicDestination(val topicId: String) : NavKey

/**
 * Exemplo que é uma Activity própria. A entrada desta chave dispara o `Intent` e sai da pilha,
 * então o "voltar" da Activity cai de novo no tópico.
 */
@Serializable
data class ActivityDestination(val className: String) : NavKey

@Serializable
data object SettingsDestination : NavKey
