package io.github.joaopbmello.contasdeviagem.data.remoto

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.domain.TipoComprovante
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RepositorioRemotoTest {
    private val cabecalhoJson = headersOf(HttpHeaders.ContentType, "application/json")
    private val pedidos = mutableListOf<HttpRequestData>()

    private fun repositorio(resposta: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        RepositorioRemoto(
            criarClienteHttp(
                MockEngine { pedido ->
                    pedidos += pedido
                    resposta(pedido)
                },
            ),
        )

    @Test
    fun listarConverteAsViagensEAsDespesasParaODominio() =
        runTest {
            val json =
                """
                [{"id": 7, "destino": "Seridó", "saida": "Natal/RN", "inicio": "01/12", "fim": "03/12",
                  "criada_em": "2026-11-30T12:00:00Z",
                  "despesas": [{"id": 70, "viagem_id": 7, "data": "01/12", "cidade": "Caicó/RN",
                    "descricao": "Almoço", "tipo_comprovante": "RECIBO", "valor_em_centavos": 4200}]}]
                """.trimIndent()
            val repositorio = repositorio { respond(json, HttpStatusCode.OK, cabecalhoJson) }

            val viagens = repositorio.listar().viagens

            val esperada =
                Viagem(
                    id = 7,
                    destino = "Seridó",
                    saida = "Natal/RN",
                    inicio = "01/12",
                    fim = "03/12",
                    despesas = listOf(Despesa("70", "01/12", "Caicó/RN", "Almoço", TipoComprovante.RECIBO, 4_200)),
                )
            assertEquals(listOf(esperada), viagens)
        }

    @Test
    fun listarPedeAsViagensComAsDespesasEAChavePublica() =
        runTest {
            val repositorio = repositorio { respond("[]", HttpStatusCode.OK, cabecalhoJson) }

            repositorio.listar()

            val pedido = pedidos.single()
            assertEquals(HttpMethod.Get, pedido.method)
            assertEquals("/rest/v1/viagens", pedido.url.encodedPath)
            assertEquals("*,despesas(*)", pedido.url.parameters["select"])
            assertEquals(Backend.CHAVE_PUBLICA, pedido.headers["apikey"])
        }

    @Test
    fun criarViagemDevolveAViagemComOIdDoBanco() =
        runTest {
            val json = """[{"id": 12, "destino": "Mossoró", "saida": "Natal/RN", "inicio": "05/12", "fim": "06/12"}]"""
            val repositorio = repositorio { respond(json, HttpStatusCode.Created, cabecalhoJson) }

            val criada = repositorio.criarViagem(Viagem(0, "Mossoró", "Natal/RN", "05/12", "06/12"))

            assertEquals(12, criada.id)
            assertEquals(HttpMethod.Post, pedidos.single().method)
            assertEquals("/rest/v1/viagens", pedidos.single().url.encodedPath)
        }

    @Test
    fun erro500ViraRespostaInvalida() =
        runTest {
            val repositorio = repositorio { respondError(HttpStatusCode.InternalServerError) }

            assertFailsWith<FalhaDoBackend.RespostaInvalida> { repositorio.listar() }
        }

    @Test
    fun jsonForaDoFormatoViraRespostaInvalida() =
        runTest {
            val json = """{"mensagem": "não é uma lista"}"""
            val repositorio = repositorio { respond(json, HttpStatusCode.OK, cabecalhoJson) }

            assertFailsWith<FalhaDoBackend.RespostaInvalida> { repositorio.listar() }
        }

    @Test
    fun servidorInalcancavelViraSemConexao() =
        runTest {
            val repositorio = repositorio { throw FalhaDeSocket() }

            assertFailsWith<FalhaDoBackend.SemConexao> { repositorio.listar() }
        }

    @Test
    fun salvarComErroDoServidorViraRespostaInvalida() =
        runTest {
            val repositorio = repositorio { respondError(HttpStatusCode.BadRequest) }

            assertFailsWith<FalhaDoBackend.RespostaInvalida> {
                repositorio.criarViagem(Viagem(0, "Mossoró", "Natal/RN", "05/12", "06/12"))
            }
        }
}

private class FalhaDeSocket : Exception("Connection refused")
