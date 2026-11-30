package io.github.joaopbmello.contasdeviagem.domain

data class ListaDeViagens(
    val viagens: List<Viagem>,
    val desatualizada: Boolean = false,
)

interface RepositorioDeViagens {
    suspend fun listar(): ListaDeViagens

    suspend fun criarViagem(viagem: Viagem): Viagem

    suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa
}
