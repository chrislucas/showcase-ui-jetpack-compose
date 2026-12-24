package com.br.showcasejetpackcompose.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * O catálogo é a única porta de entrada dos exemplos. Estes testes impedem que um tópico, um lab
 * ou uma Activity volte a ficar órfão (existir no código e não aparecer na Home).
 */
class CatalogTest {

    private val featureDir = File("src/main/kotlin/com/br/showcasejetpackcompose/feature")
    private val topics = catalog.flatMap { it.topics }

    @Test
    fun everyFeatureFolderIsRegisteredInTheCatalog() {
        val infrastructure = setOf("home", "settings", "labs")
        val folders = featureDir.listFiles { f -> f.isDirectory && f.name !in infrastructure }!!.map { it.name } +
            File(featureDir, "labs").listFiles { f -> f.isDirectory }!!.map { it.name }

        assertEquals(folders.sorted(), topics.map { it.id }.sorted())
    }

    @Test
    fun labsCategoryListsExactlyTheLabFolders() {
        val labFolders = File(featureDir, "labs").listFiles { f -> f.isDirectory }!!.map { it.name }.sorted()

        assertEquals(labFolders, findCategory("labs")!!.topics.map { it.id }.sorted())
    }

    @Test
    fun topicAndCategoryIdsAreUnique() {
        assertEquals(topics.size, topics.map { it.id }.toSet().size)
        assertEquals(catalog.size, catalog.map { it.id }.toSet().size)
    }

    @Test
    fun everyActivityOfTheManifestIsReachableFromATopic() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        val declared = Regex("""<activity\s+android:name="(\.[\w.]+)"""").findAll(manifest)
            .map { "com.br.showcasejetpackcompose" + it.groupValues[1] }
            .filterNot { it.endsWith(".MainActivity") }
            .toList()
        val reachable = topics.flatMap { it.activities }.map { it.activity.java.name }

        assertTrue("manifesto sem Activities?", declared.isNotEmpty())
        assertEquals(declared.sorted(), reachable.sorted())
    }

    @Test
    fun everyTopicHasSomethingToShow() {
        val empty = topics.filter { it.examples.isEmpty() && it.activities.isEmpty() && it.notes.isEmpty() }

        assertEquals(emptyList<String>(), empty.map { it.id })
    }
}
