package io.github.joaopbmello.contasdeviagem.data

import io.github.joaopbmello.contasdeviagem.data.local.CacheDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.domain.ListaDeViagens
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem

class RepositorioComCache(
    private val remoto: RepositorioDeViagens,
    private val cache: CacheDeViagens,
) : RepositorioDeViagens {
    override suspend fun listar(): ListaDeViagens =
        try {
            remoto.listar().also { cache.guardar(it.viagens) }
        } catch (semConexao: FalhaDoBackend.SemConexao) {
            val guardadas = cache.ler() ?: throw semConexao
            ListaDeViagens(guardadas, desatualizada = true)
        }

    override suspend fun criarViagem(viagem: Viagem): Viagem = remoto.criarViagem(viagem)

    override suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa = remoto.criarDespesa(viagemId, despesa)
}
