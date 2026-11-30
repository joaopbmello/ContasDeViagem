package io.github.joaopbmello.contasdeviagem.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.joaopbmello.contasdeviagem.data.remoto.ViagemDto
import io.github.joaopbmello.contasdeviagem.data.remoto.jsonDoBackend
import io.github.joaopbmello.contasdeviagem.data.remoto.paraDominio
import io.github.joaopbmello.contasdeviagem.data.remoto.paraDto
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import kotlinx.coroutines.flow.first
import okio.Path.Companion.toPath

private const val NOME_DO_ARQUIVO = "viagens.preferences_pb"
private val chaveDasViagens = stringPreferencesKey("viagens")
private val dataStoresAbertos = mutableMapOf<String, DataStore<Preferences>>()

interface CacheDeViagens {
    suspend fun guardar(viagens: List<Viagem>)

    suspend fun ler(): List<Viagem>?
}

class CacheEmDataStore(
    private val dataStore: DataStore<Preferences>,
) : CacheDeViagens {
    override suspend fun guardar(viagens: List<Viagem>) {
        val json = jsonDoBackend.encodeToString(viagens.map { it.paraDto() })
        dataStore.edit { it[chaveDasViagens] = json }
    }

    override suspend fun ler(): List<Viagem>? {
        val json = dataStore.data.first()[chaveDasViagens] ?: return null
        return runCatching {
            jsonDoBackend.decodeFromString<List<ViagemDto>>(json).map { it.paraDominio() }
        }.getOrNull()
    }
}

fun abrirDataStore(pastaDeArquivos: String): DataStore<Preferences> =
    dataStoresAbertos.getOrPut(pastaDeArquivos) {
        PreferenceDataStoreFactory.createWithPath(
            produceFile = { "$pastaDeArquivos/$NOME_DO_ARQUIVO".toPath() },
        )
    }
