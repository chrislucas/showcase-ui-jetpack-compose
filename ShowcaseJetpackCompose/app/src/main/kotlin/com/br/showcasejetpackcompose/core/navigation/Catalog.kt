package com.br.showcasejetpackcompose.core.navigation

import com.br.showcasejetpackcompose.core.ui.Category
import com.br.showcasejetpackcompose.core.ui.Topic
import com.br.showcasejetpackcompose.feature.adaptive.presentation.catalog.adaptiveTopic
import com.br.showcasejetpackcompose.feature.alignmentlines.presentation.catalog.alignmentLinesTopic
import com.br.showcasejetpackcompose.feature.animatedvector.presentation.catalog.animatedVectorTopic
import com.br.showcasejetpackcompose.feature.autosize.presentation.catalog.autoSizeTopic
import com.br.showcasejetpackcompose.feature.blur.presentation.catalog.blurTopic
import com.br.showcasejetpackcompose.feature.bottomnavigation.presentation.catalog.bottomNavigationTopic
import com.br.showcasejetpackcompose.feature.bottomsheet.presentation.catalog.bottomSheetTopic
import com.br.showcasejetpackcompose.feature.box.presentation.catalog.boxTopic
import com.br.showcasejetpackcompose.feature.button.presentation.catalog.buttonTopic
import com.br.showcasejetpackcompose.feature.card.presentation.catalog.cardTopic
import com.br.showcasejetpackcompose.feature.carousel.presentation.catalog.carouselTopic
import com.br.showcasejetpackcompose.feature.checkbox.presentation.catalog.checkboxTopic
import com.br.showcasejetpackcompose.feature.chip.presentation.catalog.chipTopic
import com.br.showcasejetpackcompose.feature.clickable.presentation.catalog.clickableTopic
import com.br.showcasejetpackcompose.feature.column.presentation.catalog.columnTopic
import com.br.showcasejetpackcompose.feature.constraints.presentation.catalog.constraintsTopic
import com.br.showcasejetpackcompose.feature.customlayout.presentation.catalog.customLayoutTopic
import com.br.showcasejetpackcompose.feature.custommodifier.presentation.catalog.customModifierTopic
import com.br.showcasejetpackcompose.feature.datepicker.presentation.catalog.datePickerTopic
import com.br.showcasejetpackcompose.feature.derivedstate.presentation.catalog.derivedStateOfTopic
import com.br.showcasejetpackcompose.feature.dialog.presentation.catalog.dialogTopic
import com.br.showcasejetpackcompose.feature.divider.presentation.catalog.dividerTopic
import com.br.showcasejetpackcompose.feature.easing.presentation.catalog.easingTopic
import com.br.showcasejetpackcompose.feature.fabmenu.presentation.catalog.fabMenuTopic
import com.br.showcasejetpackcompose.feature.flexbox.presentation.catalog.flexBoxTopic
import com.br.showcasejetpackcompose.feature.flowlayout.presentation.catalog.flowLayoutTopic
import com.br.showcasejetpackcompose.feature.gestures.presentation.catalog.gesturesTopic
import com.br.showcasejetpackcompose.feature.grid.presentation.catalog.gridTopic
import com.br.showcasejetpackcompose.feature.haptics.presentation.catalog.hapticsTopic
import com.br.showcasejetpackcompose.feature.imageloading.presentation.catalog.imageLoadingTopic
import com.br.showcasejetpackcompose.feature.imagevector.presentation.catalog.imageVectorTopic
import com.br.showcasejetpackcompose.feature.indication.presentation.catalog.indicationTopic
import com.br.showcasejetpackcompose.feature.inputtransformation.presentation.catalog.inputTransformationTopic
import com.br.showcasejetpackcompose.feature.intrinsics.presentation.catalog.intrinsicsTopic
import com.br.showcasejetpackcompose.feature.keyboardoptions.presentation.catalog.keyboardOptionsTopic
import com.br.showcasejetpackcompose.feature.labs.clockview.presentation.catalog.clockViewTopic
import com.br.showcasejetpackcompose.feature.labs.composetestcheatsheet.presentation.catalog.composeTestCheatsheetTopic
import com.br.showcasejetpackcompose.feature.labs.coroutines.stateflow.lifecyclelab.presentation.catalog.stateFlowLifecycleTopic
import com.br.showcasejetpackcompose.feature.labs.googlesnippets.presentation.catalog.googleSnippetsTopic
import com.br.showcasejetpackcompose.feature.labs.liquidbackdrops.presentation.catalog.liquidBackdropsTopic
import com.br.showcasejetpackcompose.feature.labs.neonindication.presentation.catalog.neonIndicationTopic
import com.br.showcasejetpackcompose.feature.labs.sonarindication.presentation.catalog.sonarIndicationTopic
import com.br.showcasejetpackcompose.feature.linebreak.presentation.catalog.lineBreakTopic
import com.br.showcasejetpackcompose.feature.lists.presentation.catalog.listsTopic
import com.br.showcasejetpackcompose.feature.lowlevelanimation.presentation.catalog.lowLevelAnimationTopic
import com.br.showcasejetpackcompose.feature.maplibre.presentation.catalog.mapLibreTopic
import com.br.showcasejetpackcompose.feature.menu.presentation.catalog.menuTopic
import com.br.showcasejetpackcompose.feature.meshgradient.presentation.catalog.meshGradientTopic
import com.br.showcasejetpackcompose.feature.modifierorder.presentation.catalog.modifierOrderTopic
import com.br.showcasejetpackcompose.feature.modifierweight.presentation.catalog.modifierweightTopic
import com.br.showcasejetpackcompose.feature.multipreview.presentation.catalog.multipreviewTopic
import com.br.showcasejetpackcompose.feature.navigationdrawer.presentation.catalog.navigationDrawerTopic
import com.br.showcasejetpackcompose.feature.navigationrail.presentation.catalog.navigationRailTopic
import com.br.showcasejetpackcompose.feature.outputtransformation.presentation.catalog.outputTransformationTopic
import com.br.showcasejetpackcompose.feature.progressindicator.presentation.catalog.progressIndicatorTopic
import com.br.showcasejetpackcompose.feature.radiobutton.presentation.catalog.radioButtonTopic
import com.br.showcasejetpackcompose.feature.remember.presentation.catalog.rememberTopic
import com.br.showcasejetpackcompose.feature.rememberserializable.presentation.catalog.rememberSerializableTopic
import com.br.showcasejetpackcompose.feature.resources.presentation.catalog.resourcesTopic
import com.br.showcasejetpackcompose.feature.row.presentation.catalog.rowTopic
import com.br.showcasejetpackcompose.feature.securetextfield.presentation.catalog.secureTextFieldTopic
import com.br.showcasejetpackcompose.feature.shapes.presentation.catalog.shapesTopic
import com.br.showcasejetpackcompose.feature.slider.presentation.catalog.sliderTopic
import com.br.showcasejetpackcompose.feature.snapshot.presentation.catalog.snapshotTopic
import com.br.showcasejetpackcompose.feature.spacer.presentation.catalog.spacerTopic
import com.br.showcasejetpackcompose.feature.spring.presentation.catalog.springTopic
import com.br.showcasejetpackcompose.feature.switchcomponent.presentation.catalog.switchTopic
import com.br.showcasejetpackcompose.feature.tapandpress.presentation.catalog.tapAndPressTopic
import com.br.showcasejetpackcompose.feature.textfieldstate.presentation.catalog.textFieldStateTopic
import com.br.showcasejetpackcompose.feature.textstyle.presentation.catalog.textStyleTopic
import com.br.showcasejetpackcompose.feature.timepicker.presentation.catalog.timePickerTopic
import com.br.showcasejetpackcompose.feature.tooltip.presentation.catalog.tooltipTopic
import com.br.showcasejetpackcompose.feature.visibilitytracking.presentation.catalog.visibilityTrackingTopic
import com.br.showcasejetpackcompose.feature.visualtransformation.presentation.catalog.visualTransformationTopic

/**
 * Catálogo da Home: categoria → tópicos. Cada tópico é uma feature (`feature/<topico>/`) e declara
 * seus exemplos em `presentation/catalog/<Topico>Topic.kt`. Tópico novo: acrescente-o aqui.
 * O teste `CatalogTest` falha se um tópico existir e não estiver nesta lista.
 */
val catalog: List<Category> = listOf(
    Category(
        id = "foundation",
        title = "Foundation",
        description = "Blocos básicos de layout: Box, Column, Row, Spacer e Grid",
        topics = listOf(
            boxTopic,
            columnTopic,
            rowTopic,
            spacerTopic,
            gridTopic,
        ),
    ),
    Category(
        id = "layouts",
        title = "Layouts",
        description = "Listas, fluxo, layouts adaptativos, medidas intrínsecas e layouts customizados",
        topics = listOf(
            listsTopic,
            flowLayoutTopic,
            flexBoxTopic,
            adaptiveTopic,
            intrinsicsTopic,
            customLayoutTopic,
            constraintsTopic,
            alignmentLinesTopic,
            visibilityTrackingTopic,
            modifierOrderTopic,
            modifierweightTopic,
        ),
    ),
    Category(
        id = "components",
        title = "Components",
        description = "Componentes do Material 3",
        topics = listOf(
            buttonTopic,
            cardTopic,
            chipTopic,
            checkboxTopic,
            radioButtonTopic,
            switchTopic,
            sliderTopic,
            dividerTopic,
            progressIndicatorTopic,
            tooltipTopic,
            carouselTopic,
            datePickerTopic,
            timePickerTopic,
            dialogTopic,
            menuTopic,
            fabMenuTopic,
            bottomSheetTopic,
            bottomNavigationTopic,
            navigationDrawerTopic,
            navigationRailTopic,
            resourcesTopic,
        ),
    ),
    Category(
        id = "text",
        title = "Text",
        description = "Estilo, tamanho automático e quebra de linha",
        topics = listOf(
            textStyleTopic,
            autoSizeTopic,
            lineBreakTopic,
        ),
    ),
    Category(
        id = "textinput",
        title = "Text input",
        description = "TextFieldState, transformações de entrada e saída, campos seguros",
        topics = listOf(
            textFieldStateTopic,
            inputTransformationTopic,
            outputTransformationTopic,
            visualTransformationTopic,
            secureTextFieldTopic,
            keyboardOptionsTopic,
        ),
    ),
    Category(
        id = "gestures",
        title = "Gestures",
        description = "Toque, clique, pressionar e resposta háptica",
        topics = listOf(
            gesturesTopic,
            clickableTopic,
            tapAndPressTopic,
            hapticsTopic,
        ),
    ),
    Category(
        id = "modifiers",
        title = "Modifiers",
        description = "Modifiers customizados e Indication com Modifier.Node",
        topics = listOf(
            customModifierTopic,
            indicationTopic,
        ),
    ),
    Category(
        id = "animation",
        title = "Animation",
        description = "Spring, easing, APIs de baixo nível e vetores animados",
        topics = listOf(
            springTopic,
            easingTopic,
            lowLevelAnimationTopic,
            animatedVectorTopic,
        ),
    ),
    Category(
        id = "graphics",
        title = "Graphics",
        description = "Formas, gradientes em malha e blur",
        topics = listOf(
            shapesTopic,
            meshGradientTopic,
            blurTopic,
        ),
    ),
    Category(
        id = "images",
        title = "Images",
        description = "Carregamento de imagens e ImageVector × painterResource",
        topics = listOf(
            imageLoadingTopic,
            imageVectorTopic,
        ),
    ),
    Category(
        id = "state",
        title = "State",
        description = "remember, rememberSerializable, derivedStateOf e o sistema de snapshots",
        topics = listOf(
            rememberTopic,
            rememberSerializableTopic,
            derivedStateOfTopic,
            snapshotTopic,
        ),
    ),
    Category(
        id = "maps",
        title = "Maps",
        description = "Mapas com MapLibre",
        topics = listOf(
            mapLibreTopic,
        ),
    ),
    Category(
        id = "previews",
        title = "Previews",
        description = "Anotações de multi-preview",
        topics = listOf(
            multipreviewTopic,
        ),
    ),
    Category(
        id = "labs",
        title = "Laboratório",
        description = "Estudos livres: ideias e testes de coisas da documentação",
        topics = listOf(
            clockViewTopic,
            composeTestCheatsheetTopic,
            googleSnippetsTopic,
            liquidBackdropsTopic,
            neonIndicationTopic,
            sonarIndicationTopic,
            stateFlowLifecycleTopic
        ),
    ),
)

fun findCategory(id: String): Category? = catalog.firstOrNull { it.id == id }

fun findTopic(id: String): Topic? = catalog.firstNotNullOfOrNull { c -> c.topics.firstOrNull { it.id == id } }
