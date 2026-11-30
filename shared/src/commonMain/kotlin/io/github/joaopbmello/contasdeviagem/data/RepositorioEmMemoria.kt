package io.github.joaopbmello.contasdeviagem.data

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.ListaDeViagens
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.github.joaopbmello.contasdeviagem.domain.comDespesa
import io.github.joaopbmello.contasdeviagem.domain.comNovaViagem
import io.github.joaopbmello.contasdeviagem.domain.proximoId
import kotlinx.coroutines.delay

private const val DEMORA_PADRAO_MS = 800L

class RepositorioEmMemoria(
    viagensIniciais: List<Viagem> = emptyList(),
    private val demoraMs: Long = DEMORA_PADRAO_MS,
) : RepositorioDeViagens {
    private var viagens = viagensIniciais

    override suspend fun listar(): ListaDeViagens {
        delay(demoraMs)
        return ListaDeViagens(viagens)
    }

    override suspend fun criarViagem(viagem: Viagem): Viagem {
        val criada = viagem.copy(id = viagens.proximoId())
        viagens = viagens.comNovaViagem(criada)
        return criada
    }

    override suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa {
        val quantidade = viagens.find { it.id == viagemId }?.despesas?.size ?: 0
        val criada = despesa.copy(id = "$viagemId-${quantidade + 1}")
        viagens = viagens.comDespesa(viagemId, criada)
        return criada
    }
}
