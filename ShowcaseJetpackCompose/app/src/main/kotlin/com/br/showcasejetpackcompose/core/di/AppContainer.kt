package com.br.showcasejetpackcompose.core.di

import android.content.Context
import com.br.showcasejetpackcompose.core.datastore.SettingsStore

/**
 * DI manual: o grafo do app é pequeno (um singleton). Criado no [android.app.Application] e lido
 * só na raiz da navegação; as telas recebem o que precisam por parâmetro.
 */
class AppContainer(private val appContext: Context) {
    val settingsStore: SettingsStore by lazy { SettingsStore(appContext) }
}
