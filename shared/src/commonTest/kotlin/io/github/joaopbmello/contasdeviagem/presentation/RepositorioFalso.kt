package io.github.joaopbmello.contasdeviagem.presentation

import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.ListaDeViagens
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import kotlinx.coroutines.delay

class RepositorioFalso(
    var viagens: List<Viagem> = emptyList(),
    var falha: Exception? = null,
    var desatualizada: Boolean = false,
    private val demoraMs: Long = 0,
) : RepositorioDeViagens {
    var chamadasDeListar = 0
        private set

    override suspend fun listar(): ListaDeViagens {
        chamadasDeListar++
        delay(demoraMs)
        falha?.let { throw it }
        return ListaDeViagens(viagens, desatualizada)
    }

    override suspend fun criarViagem(viagem: Viagem): Viagem {
        falha?.let { throw it }
        val criada = viagem.copy(id = viagens.size + 1)
        viagens = listOf(criada) + viagens
        return criada
    }

    override suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa {
        falha?.let { throw it }
        return despesa.copy(id = "$viagemId-1")
    }
}
