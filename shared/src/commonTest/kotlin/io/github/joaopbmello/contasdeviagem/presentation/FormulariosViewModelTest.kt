package io.github.joaopbmello.contasdeviagem.presentation

import app.cash.turbine.test
import io.github.joaopbmello.contasdeviagem.presentation.viagem.NovaDespesaViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemViewModel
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormulariosViewModelTest {
    @AfterTest
    fun devolverAThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test
    fun salvarViagemValidaAvisaOIdCriado() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val repositorio = RepositorioFalso()
            val viewModel = NovaViagemViewModel(repositorio)
            viewModel.alterar(FormularioViagem(destino = "Seridó", inicio = "0112", fim = "0312"))

            viewModel.estado.test {
                awaitItem()
                viewModel.salvar()
                advanceUntilIdle()

                assertEquals(1, expectMostRecentItem().idCriado)
            }
            assertEquals("Seridó", repositorio.viagens.single().destino)
        }

    @Test
    fun formularioInvalidoNaoSalva() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val repositorio = RepositorioFalso()
            val viewModel = NovaViagemViewModel(repositorio)
            viewModel.alterar(FormularioViagem(destino = "", inicio = "3213", fim = "0312"))

            viewModel.salvar()
            advanceUntilIdle()

            assertNull(viewModel.estado.value.idCriado)
            assertTrue(repositorio.viagens.isEmpty())
        }

    @Test
    fun salvarDespesaValidaAvisaQueFoiSalva() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val viewModel = NovaDespesaViewModel(RepositorioFalso(), viagemId = 1)
            val formulario =
                FormularioDespesa(descricao = "Almoço", data = "0112", cidade = "Caicó/RN", valor = "42,00")
            viewModel.alterar(formulario)

            viewModel.estado.test {
                awaitItem()
                viewModel.salvar()
                advanceUntilIdle()

                assertTrue(expectMostRecentItem().salva)
            }
        }
}
