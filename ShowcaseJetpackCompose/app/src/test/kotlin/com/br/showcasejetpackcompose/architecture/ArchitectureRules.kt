package com.br.showcasejetpackcompose.architecture

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue

/**
 * As regras de ARQUITETURA.md, uma função por regra. Cada uma recebe o escopo para rodar tanto no
 * código de produção quanto no pacote de contraexemplos (`src/test/antipatterns`).
 */
object ArchitectureRules {

    const val BASE = "com.br.showcasejetpackcompose"
    private const val FEATURE = "$BASE.feature"

    private const val LAYERS =
        """(presentation\.(component|screen|viewmodel|state|event|effect|catalog)""" +
            """|domain\.(model|repository|engine|usecase)""" +
            """|data\.(remote|local|repository|mapper|platform|work|source|sdk|sensor))"""

    /** `feature.<topico>.<camada>` ou `feature.labs.<lab>.<camada>`; nada solto na raiz da feature. */
    private val featurePackage = Regex("""^${Regex.escape(FEATURE)}\.(labs\.)?[a-z][a-z0-9]*\.$LAYERS$""")

    private val KoFileDeclaration.pkg: String get() = packagee?.name.orEmpty()

    private val KoFileDeclaration.isFeature: Boolean get() = pkg.startsWith("$FEATURE.")

    /** "button" ou "labs.clockview": o dono do arquivo. */
    private val KoFileDeclaration.featureId: String?
        get() = Regex("""^${Regex.escape(FEATURE)}\.((?:labs\.)?[a-z][a-z0-9]*)""").find(pkg)?.groupValues?.get(1)

    private fun KoFileDeclaration.importsOf(prefix: String) = imports.map { it.name }.filter { it.startsWith(prefix) }

    private fun KoScope.featureFiles() = files.filter { it.isFeature }

    /** 1. Todo arquivo de feature mora numa camada conhecida. */
    fun featureFilesLiveInAKnownLayer(scope: KoScope) {
        scope.featureFiles().assertTrue(strict = true) { featurePackage.matches(it.pkg) }
    }

    /** 2. O `package` do arquivo é o da pasta (16 arquivos não seguiam isso antes da reorganização). */
    fun packageMatchesFolder(scope: KoScope) {
        scope.files.assertTrue(strict = true) {
            it.path.substringBeforeLast('/').endsWith(it.pkg.replace('.', '/'))
        }
    }

    /** 3. Feature não importa outra feature: o que é compartilhado sobe para `core/`. */
    fun featuresDoNotImportOtherFeatures(scope: KoScope) {
        scope.featureFiles().assertTrue(strict = true) { file ->
            val own = "$FEATURE.${file.featureId}."
            file.importsOf("$FEATURE.").all { it.startsWith(own) }
        }
    }

    /** 4. `core` não conhece features. Exceção: `core.navigation`, que monta o catálogo e a navegação. */
    fun coreDoesNotImportFeatures(scope: KoScope) {
        scope.files
            .filter { it.pkg.startsWith("$BASE.core.") && !it.pkg.startsWith("$BASE.core.navigation") }
            .assertFalse(strict = true) { file -> file.hasImport { it.name.startsWith("$FEATURE.") } }
    }

    /** 5. `presentation → domain ← data`: domain não importa as outras; data não importa presentation. */
    fun layersPointInward(scope: KoScope) {
        scope.featureFiles().assertTrue(strict = true) { file ->
            val own = "$FEATURE.${file.featureId}."
            val layer = file.pkg.removePrefix(own).substringBefore('.')
            val forbidden = when (layer) {
                "domain" -> listOf("presentation", "data")
                "data" -> listOf("presentation")
                else -> emptyList()
            }
            forbidden.none { other -> file.importsOf("$own$other.").isNotEmpty() }
        }
    }

    /** 6. `*ViewModel` em `presentation.viewmodel`; `*Activity` em `presentation.screen` (ou na raiz do app). */
    fun viewModelsAndActivitiesLiveInTheirFolders(scope: KoScope) {
        scope.classes().filter { it.name.endsWith("ViewModel") }
            .assertTrue(strict = true) { it.resideInPackage("..presentation.viewmodel") }
        scope.classes().filter { it.name.endsWith("Activity") }
            .assertTrue(strict = true) { it.resideInPackage("..presentation.screen") || it.resideInPackage(BASE) }
    }

    /** 7. Um tema só: nada de Theme.kt/Color.kt/Type.kt fora de `core.designsystem`. */
    fun themeLivesOnlyInDesignSystem(scope: KoScope) {
        scope.files
            .filter { it.name in setOf("Theme", "Color", "Type") }
            .assertTrue(strict = true) { it.pkg == "$BASE.core.designsystem" }
    }

    /** 8. `presentation/catalog` tem um arquivo `<Topico>Topic.kt` com uma propriedade `<topico>Topic`. */
    fun catalogFilesDeclareOneTopic(scope: KoScope) {
        scope.files
            .filter { it.pkg.endsWith(".presentation.catalog") }
            .assertTrue(strict = true) { file ->
                file.name.endsWith("Topic") && file.properties(includeNested = false).count { it.name.endsWith("Topic") } == 1
            }
    }

    /** 9. Lab só existe em `feature.labs.<lab>` (nunca `labs` como camada ou fora de feature). */
    fun labsLiveUnderFeatureLabs(scope: KoScope) {
        scope.files
            .filter { ".labs" in it.pkg || it.pkg.endsWith(".lab") || ".lab." in it.pkg }
            .assertTrue(strict = true) { featurePackage.matches(it.pkg) && it.pkg.startsWith("$FEATURE.labs.") }
    }

    private val androidPrefixes = listOf("android.", "androidx.", "com.google.android.")

    /** 10. `domain` é Kotlin puro: não importa Android, AndroidX (Compose incluso) nem Google Play Services. */
    fun domainIsPureKotlin(scope: KoScope) {
        // Percorre todas as features, e não só `domain`: com strict, uma lista vazia reprovaria a regra.
        scope.featureFiles().assertTrue(strict = true) { file ->
            val layer = file.pkg.removePrefix("$FEATURE.${file.featureId}.").substringBefore('.')
            layer != "domain" || androidPrefixes.all { file.importsOf(it).isEmpty() }
        }
    }
}
