package io.github.joaopbmello.contasdeviagem.data

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.github.joaopbmello.contasdeviagem.domain.comDespesa
import io.github.joaopbmello.contasdeviagem.domain.comNovaViagem
import io.github.joaopbmello.contasdeviagem.domain.proximoId

class RepositorioEmMemoria(
    viagensIniciais: List<Viagem> = emptyList(),
) {
    private var viagens = viagensIniciais

    suspend fun listar(): List<Viagem> = viagens

    suspend fun criarViagem(viagem: Viagem): Viagem {
        val criada = viagem.copy(id = viagens.proximoId())
        viagens = viagens.comNovaViagem(criada)
        return criada
    }

    suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa {
        val quantidade = viagens.find { it.id == viagemId }?.despesas?.size ?: 0
        val criada = despesa.copy(id = "$viagemId-${quantidade + 1}")
        viagens = viagens.comDespesa(viagemId, criada)
        return criada
    }
}
