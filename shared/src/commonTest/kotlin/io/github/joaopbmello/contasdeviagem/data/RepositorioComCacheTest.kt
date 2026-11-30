package io.github.joaopbmello.contasdeviagem.data

import io.github.joaopbmello.contasdeviagem.data.local.CacheDeViagens
import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.domain.ListaDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.github.joaopbmello.contasdeviagem.presentation.RepositorioFalso
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RepositorioComCacheTest {
    private val viagem = Viagem(id = 1, destino = "Seridó", saida = "Natal/RN", inicio = "01/12", fim = "03/12")

    @Test
    fun comConexaoGuardaAsViagensRecebidas() =
        runTest {
            val cache = CacheEmMemoria()
            val repositorio = RepositorioComCache(RepositorioFalso(viagens = listOf(viagem)), cache)

            val lista = repositorio.listar()

            assertEquals(ListaDeViagens(listOf(viagem)), lista)
            assertEquals(listOf(viagem), cache.guardadas)
        }

    @Test
    fun semConexaoDevolveAsGuardadasMarcadasComoDesatualizadas() =
        runTest {
            val cache = CacheEmMemoria(guardadas = listOf(viagem))
            val remoto = RepositorioFalso(falha = FalhaDoBackend.SemConexao())
            val repositorio = RepositorioComCache(remoto, cache)

            val lista = repositorio.listar()

            assertEquals(ListaDeViagens(listOf(viagem), desatualizada = true), lista)
        }

    @Test
    fun semConexaoESemNadaGuardadoContinuaComOErro() =
        runTest {
            val remoto = RepositorioFalso(falha = FalhaDoBackend.SemConexao())
            val repositorio = RepositorioComCache(remoto, CacheEmMemoria())

            assertFailsWith<FalhaDoBackend.SemConexao> { repositorio.listar() }
        }

    @Test
    fun respostaInvalidaNaoUsaOQueEstaGuardado() =
        runTest {
            val remoto = RepositorioFalso(falha = FalhaDoBackend.RespostaInvalida())
            val repositorio = RepositorioComCache(remoto, CacheEmMemoria(guardadas = listOf(viagem)))

            assertFailsWith<FalhaDoBackend.RespostaInvalida> { repositorio.listar() }
        }
}

private class CacheEmMemoria(
    var guardadas: List<Viagem>? = null,
) : CacheDeViagens {
    override suspend fun guardar(viagens: List<Viagem>) {
        guardadas = viagens
    }

    override suspend fun ler(): List<Viagem>? = guardadas
}
