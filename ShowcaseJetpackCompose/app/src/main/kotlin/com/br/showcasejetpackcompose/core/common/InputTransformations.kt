package com.br.showcasejetpackcompose.core.common

import androidx.compose.foundation.text.input.InputTransformation

// Filtro customizado reutilizável para aceitar apenas números
val InputTransformation.Companion.onlyDigits: InputTransformation
    get() = InputTransformation {
        // Se o novo texto proposto não for composto apenas por dígitos, rejeita a mudança
        if (!asCharSequence().all { it.isDigit() }) {
            revertAllChanges()
        }
    }
