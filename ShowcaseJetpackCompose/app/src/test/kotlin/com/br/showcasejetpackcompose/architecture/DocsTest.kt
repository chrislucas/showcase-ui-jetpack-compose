package com.br.showcasejetpackcompose.architecture

import com.br.showcasejetpackcompose.core.navigation.catalog
import com.br.showcasejetpackcompose.core.navigation.findCategory
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** O que o Konsist não lê: a documentação que acompanha cada categoria e cada lab. */
class DocsTest {

    private val docs = File("../docs")

    @Test
    fun everyCategoryHasReadmeAndQuestions() {
        val missing = catalog.flatMap { category ->
            listOf("README.md", "02_perguntas_e_respostas.md")
                .map { File(docs, "${category.id}/$it") }
                .filterNot { it.isFile }
        }

        assertEquals(emptyList<File>(), missing)
    }

    @Test
    fun everyLabHasItsOwnDocsFolder() {
        val missing = findCategory("labs")!!.topics
            .map { File(docs, "labs/${it.id}/README.md") }
            .filterNot { it.isFile }

        assertEquals(emptyList<File>(), missing)
    }
}
