package io.github.joaopbmello.contasdeviagem.data.remoto

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val TEMPO_LIMITE_MS = 15_000L

internal val jsonDoBackend = Json { ignoreUnknownKeys = true }

fun criarClienteHttp(motor: HttpClientEngine? = null): HttpClient {
    val configuracao: HttpClientConfig<*>.() -> Unit = {
        expectSuccess = true
        install(ContentNegotiation) { json(jsonDoBackend) }
        install(HttpTimeout) { requestTimeoutMillis = TEMPO_LIMITE_MS }
        defaultRequest {
            url(Backend.URL_BASE)
            header("apikey", Backend.CHAVE_PUBLICA)
        }
    }
    return if (motor == null) HttpClient(configuracao) else HttpClient(motor, configuracao)
}
