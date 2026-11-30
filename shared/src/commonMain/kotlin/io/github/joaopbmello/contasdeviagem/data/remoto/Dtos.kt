package io.github.joaopbmello.contasdeviagem.data.remoto

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.TipoComprovante
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
data class ViagemDto(
    val id: Long,
    val destino: String,
    val saida: String,
    val inicio: String,
    val fim: String,
    val despesas: List<DespesaDto> = emptyList(),
)

@Serializable
data class DespesaDto(
    val id: Long,
    @SerialName("viagem_id") val viagemId: Long,
    val data: String,
    val cidade: String,
    val descricao: String,
    @SerialName("tipo_comprovante") val tipoComprovante: String,
    @SerialName("valor_em_centavos") val valorEmCentavos: Long,
)

@Serializable
data class NovaViagemDto(
    val destino: String,
    val saida: String,
    val inicio: String,
    val fim: String,
)

@Serializable
data class NovaDespesaDto(
    @SerialName("viagem_id") val viagemId: Long,
    val data: String,
    val cidade: String,
    val descricao: String,
    @SerialName("tipo_comprovante") val tipoComprovante: String,
    @SerialName("valor_em_centavos") val valorEmCentavos: Long,
)

fun ViagemDto.paraDominio(): Viagem =
    Viagem(
        id = id.toInt(),
        destino = destino,
        saida = saida,
        inicio = inicio,
        fim = fim,
        despesas = despesas.map { it.paraDominio() },
    )

fun DespesaDto.paraDominio(): Despesa =
    Despesa(
        id = id.toString(),
        data = data,
        cidade = cidade,
        descricao = descricao,
        tipoComprovante =
            TipoComprovante.entries.find { it.name == tipoComprovante }
                ?: throw SerializationException("Tipo de comprovante desconhecido: $tipoComprovante"),
        valorEmCentavos = valorEmCentavos,
    )

fun Viagem.paraDto(): ViagemDto =
    ViagemDto(
        id = id.toLong(),
        destino = destino,
        saida = saida,
        inicio = inicio,
        fim = fim,
        despesas = despesas.map { it.paraDto(viagemId = id) },
    )

fun Despesa.paraDto(viagemId: Int): DespesaDto =
    DespesaDto(
        id = id.toLongOrNull() ?: 0,
        viagemId = viagemId.toLong(),
        data = data,
        cidade = cidade,
        descricao = descricao,
        tipoComprovante = tipoComprovante.name,
        valorEmCentavos = valorEmCentavos,
    )

fun Viagem.paraNovaViagemDto(): NovaViagemDto = NovaViagemDto(destino, saida, inicio, fim)

fun Despesa.paraNovaDespesaDto(viagemId: Int): NovaDespesaDto =
    NovaDespesaDto(
        viagemId = viagemId.toLong(),
        data = data,
        cidade = cidade,
        descricao = descricao,
        tipoComprovante = tipoComprovante.name,
        valorEmCentavos = valorEmCentavos,
    )
