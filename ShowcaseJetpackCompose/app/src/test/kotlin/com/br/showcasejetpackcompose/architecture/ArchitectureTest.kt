package com.br.showcasejetpackcompose.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.core.exception.KoAssertionFailedException
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Cada regra roda duas vezes: no código de produção (tem de passar) e nos contraexemplos de
 * `app/src/test/antipatterns` (tem de falhar). Regra que não pega o próprio contraexemplo não protege nada.
 */
class ArchitectureTest {

    private val production: KoScope = Konsist.scopeFromDirectory("app/src/main/kotlin")
    private val antipatterns: KoScope = Konsist.scopeFromDirectory("app/src/test/antipatterns")

    private fun assertCatches(offender: String, rule: (KoScope) -> Unit) {
        try {
            rule(antipatterns)
        } catch (e: KoAssertionFailedException) {
            assertTrue("a regra falhou, mas não por causa de $offender:\n${e.message}", offender in e.message.orEmpty())
            return
        }
        fail("a regra não pegou o contraexemplo $offender")
    }

    @Test fun featureFilesLiveInAKnownLayer() = ArchitectureRules.featureFilesLiveInAKnownLayer(production)
    @Test fun featureFilesLiveInAKnownLayer_catchesAntipattern() =
        assertCatches("WrongLayer.kt", ArchitectureRules::featureFilesLiveInAKnownLayer)

    @Test fun packageMatchesFolder() = ArchitectureRules.packageMatchesFolder(production)
    @Test fun packageMatchesFolder_catchesAntipattern() =
        assertCatches("PackageMismatch.kt", ArchitectureRules::packageMatchesFolder)

    @Test fun featuresDoNotImportOtherFeatures() = ArchitectureRules.featuresDoNotImportOtherFeatures(production)
    @Test fun featuresDoNotImportOtherFeatures_catchesAntipattern() =
        assertCatches("ImportsOtherFeature.kt", ArchitectureRules::featuresDoNotImportOtherFeatures)

    @Test fun coreDoesNotImportFeatures() = ArchitectureRules.coreDoesNotImportFeatures(production)
    @Test fun coreDoesNotImportFeatures_catchesAntipattern() =
        assertCatches("CoreImportsFeature.kt", ArchitectureRules::coreDoesNotImportFeatures)

    @Test fun layersPointInward() = ArchitectureRules.layersPointInward(production)
    @Test fun layersPointInward_catchesAntipattern() =
        assertCatches("DomainImportsPresentation.kt", ArchitectureRules::layersPointInward)

    @Test fun viewModelsAndActivitiesLiveInTheirFolders() =
        ArchitectureRules.viewModelsAndActivitiesLiveInTheirFolders(production)
    @Test fun viewModelsAndActivitiesLiveInTheirFolders_catchesAntipattern() =
        assertCatches("StrayViewModel.kt", ArchitectureRules::viewModelsAndActivitiesLiveInTheirFolders)

    @Test fun themeLivesOnlyInDesignSystem() = ArchitectureRules.themeLivesOnlyInDesignSystem(production)
    @Test fun themeLivesOnlyInDesignSystem_catchesAntipattern() =
        assertCatches("Theme.kt", ArchitectureRules::themeLivesOnlyInDesignSystem)

    @Test fun catalogFilesDeclareOneTopic() = ArchitectureRules.catalogFilesDeclareOneTopic(production)
    @Test fun catalogFilesDeclareOneTopic_catchesAntipattern() =
        assertCatches("Registry.kt", ArchitectureRules::catalogFilesDeclareOneTopic)

    @Test fun labsLiveUnderFeatureLabs() = ArchitectureRules.labsLiveUnderFeatureLabs(production)
    @Test fun labsLiveUnderFeatureLabs_catchesAntipattern() =
        assertCatches("LabOutsideFeatureLabs.kt", ArchitectureRules::labsLiveUnderFeatureLabs)

    @Test fun domainIsPureKotlin() = ArchitectureRules.domainIsPureKotlin(production)
    @Test fun domainIsPureKotlin_catchesAntipattern() =
        assertCatches("DomainImportsCompose.kt", ArchitectureRules::domainIsPureKotlin)
}
