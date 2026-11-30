package io.github.joaopbmello.contasdeviagem.domain

interface RepositorioDeViagens {
    suspend fun listar(): List<Viagem>

    suspend fun criarViagem(viagem: Viagem): Viagem

    suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa
}
