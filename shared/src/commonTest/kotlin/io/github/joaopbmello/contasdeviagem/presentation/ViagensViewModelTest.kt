package io.github.joaopbmello.contasdeviagem.presentation

import app.cash.turbine.test
import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ViagensViewModelTest {
    private val viagem = Viagem(id = 1, destino = "Seridó", saida = "Natal/RN", inicio = "01/12", fim = "03/12")

    @AfterTest
    fun devolverAThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test
    fun comecaCarregandoEDepoisMostraAsViagens() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = ViagensViewModel(RepositorioFalso(viagens = listOf(viagem), demoraMs = 2_000))

            viewModel.estado.test {
                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Sucesso(listOf(viagem)), awaitItem().tela)
            }
            assertEquals(2_000, testScheduler.currentTime)
        }

    @Test
    fun semViagensMostraOEstadoVazio() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = ViagensViewModel(RepositorioFalso(viagens = emptyList()))

            viewModel.estado.test {
                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Vazio, awaitItem().tela)
            }
        }

    @Test
    fun tentarDeNovoDepoisDoErroCarregaAsViagens() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val repositorio = RepositorioFalso(viagens = listOf(viagem), falha = FalhaDoBackend.SemConexao())
            val viewModel = ViagensViewModel(repositorio)

            viewModel.estado.test {
                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Erro.SemConexao, awaitItem().tela)

                repositorio.falha = null
                viewModel.tentarDeNovo()

                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Sucesso(listOf(viagem)), awaitItem().tela)
            }
            assertEquals(2, repositorio.chamadasDeListar)
        }

    @Test
    fun dadosGuardadosAparecemMarcadosComoDesatualizados() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = ViagensViewModel(RepositorioFalso(viagens = listOf(viagem), desatualizada = true))

            viewModel.estado.test {
                assertEquals(EstadoTela.Carregando, awaitItem().tela)
                assertEquals(EstadoTela.Sucesso(listOf(viagem), desatualizada = true), awaitItem().tela)
            }
        }

    @Test
    fun selecionarUmaViagemGuardaQualEstaAberta() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = ViagensViewModel(RepositorioFalso(viagens = listOf(viagem)))

            viewModel.selecionar(1)

            assertEquals(1, viewModel.estado.value.selecionada)
        }
}
