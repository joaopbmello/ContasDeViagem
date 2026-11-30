package io.github.joaopbmello.contasdeviagem.data.remoto

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.domain.ListaDeViagens
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

class RepositorioRemoto(
    private val cliente: HttpClient,
) : RepositorioDeViagens {
    override suspend fun listar(): ListaDeViagens =
        traduzindoFalhas {
            val viagens =
                cliente
                    .get("viagens") {
                        parameter("select", "*,despesas(*)")
                        parameter("order", "id.desc")
                        parameter("despesas.order", "id.asc")
                    }.body<List<ViagemDto>>()
                    .map { it.paraDominio() }
            ListaDeViagens(viagens)
        }

    override suspend fun criarViagem(viagem: Viagem): Viagem =
        traduzindoFalhas {
            cliente
                .post("viagens") {
                    contentType(ContentType.Application.Json)
                    header("Prefer", "return=representation")
                    setBody(viagem.paraNovaViagemDto())
                }.body<List<ViagemDto>>()
                .single()
                .paraDominio()
        }

    override suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa =
        traduzindoFalhas {
            cliente
                .post("despesas") {
                    contentType(ContentType.Application.Json)
                    header("Prefer", "return=representation")
                    setBody(despesa.paraNovaDespesaDto(viagemId))
                }.body<List<DespesaDto>>()
                .single()
                .paraDominio()
        }
}

@Suppress("TooGenericExceptionCaught")
internal suspend fun <T> traduzindoFalhas(chamada: suspend () -> T): T =
    try {
        chamada()
    } catch (cancelamento: CancellationException) {
        throw cancelamento
    } catch (erro: Exception) {
        throw paraFalhaDoBackend(erro)
    }

internal fun paraFalhaDoBackend(erro: Exception): FalhaDoBackend =
    when (erro) {
        is FalhaDoBackend -> erro
        is ResponseException,
        is ContentConvertException,
        is NoTransformationFoundException,
        is SerializationException,
        is NoSuchElementException,
        -> FalhaDoBackend.RespostaInvalida(erro)
        else -> FalhaDoBackend.SemConexao(erro)
    }
