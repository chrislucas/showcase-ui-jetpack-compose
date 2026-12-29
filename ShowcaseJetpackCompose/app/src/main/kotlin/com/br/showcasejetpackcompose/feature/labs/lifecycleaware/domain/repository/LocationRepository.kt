package com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.repository

import com.br.showcasejetpackcompose.feature.labs.lifecycleaware.domain.model.LocationUpdate
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    /** Fluxo frio: liga a localização ao ser coletado e desliga quando a coleta é cancelada. */
    fun updates(): Flow<LocationUpdate>
}
