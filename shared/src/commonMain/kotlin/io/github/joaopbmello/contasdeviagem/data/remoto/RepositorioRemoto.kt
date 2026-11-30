package io.github.joaopbmello.contasdeviagem.data.remoto

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class RepositorioRemoto(
    private val cliente: HttpClient,
) : RepositorioDeViagens {
    override suspend fun listar(): List<Viagem> =
        cliente
            .get("viagens") {
                parameter("select", "*,despesas(*)")
                parameter("order", "id.desc")
                parameter("despesas.order", "id.asc")
            }.body<List<ViagemDto>>()
            .map { it.paraDominio() }

    override suspend fun criarViagem(viagem: Viagem): Viagem =
        cliente
            .post("viagens") {
                contentType(ContentType.Application.Json)
                header("Prefer", "return=representation")
                setBody(viagem.paraNovaViagemDto())
            }.body<List<ViagemDto>>()
            .single()
            .paraDominio()

    override suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa =
        cliente
            .post("despesas") {
                contentType(ContentType.Application.Json)
                header("Prefer", "return=representation")
                setBody(despesa.paraNovaDespesaDto(viagemId))
            }.body<List<DespesaDto>>()
            .single()
            .paraDominio()
}
