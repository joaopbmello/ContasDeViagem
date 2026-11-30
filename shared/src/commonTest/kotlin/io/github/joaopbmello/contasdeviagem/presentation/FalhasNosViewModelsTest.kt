package io.github.joaopbmello.contasdeviagem.presentation

import app.cash.turbine.test
import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class FalhasNosViewModelsTest {
    @AfterTest
    fun devolverAThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test
    fun semConexaoLevaAoEstadoSemConexao() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = ViagensViewModel(RepositorioFalso(falha = FalhaDoBackend.SemConexao()))

            viewModel.estado.test {
                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Erro.SemConexao, awaitItem().tela)
            }
        }

    @Test
    fun respostaInvalidaLevaAoEstadoRespostaInvalida() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = ViagensViewModel(RepositorioFalso(falha = FalhaDoBackend.RespostaInvalida()))

            viewModel.estado.test {
                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Erro.RespostaInvalida, awaitItem().tela)
            }
        }

    @Test
    fun salvarSemConexaoMantemOFormularioEMostraUmAviso() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = NovaViagemViewModel(RepositorioFalso(falha = FalhaDoBackend.SemConexao()))
            val formulario = FormularioViagem(destino = "Seridó", inicio = "0112", fim = "0312")
            viewModel.alterar(formulario)

            viewModel.estado.test {
                awaitItem()
                viewModel.salvar()
                advanceUntilIdle()

                val depois = expectMostRecentItem()
                assertEquals(formulario, depois.formulario)
                assertNotNull(depois.aviso)
                assertNull(depois.idCriado)
                assertFalse(depois.salvando)
            }
        }
}
