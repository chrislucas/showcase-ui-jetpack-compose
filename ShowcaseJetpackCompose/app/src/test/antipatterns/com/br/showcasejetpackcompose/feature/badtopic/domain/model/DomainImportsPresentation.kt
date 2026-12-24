package com.br.showcasejetpackcompose.feature.badtopic.domain.model

import com.br.showcasejetpackcompose.feature.badtopic.presentation.state.BadUiState

// Regra 5: domain apontando para presentation.
class DomainImportsPresentation(val state: BadUiState)
