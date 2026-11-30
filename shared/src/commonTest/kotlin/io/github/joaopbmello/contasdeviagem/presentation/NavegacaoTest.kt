package io.github.joaopbmello.contasdeviagem.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import io.github.joaopbmello.contasdeviagem.di.ModuloDoApp
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.github.joaopbmello.contasdeviagem.presentation.navegacao.GrafoDoApp
import io.github.joaopbmello.contasdeviagem.presentation.tema.ContasDeViagemTema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class NavegacaoTest {
    private val viagem = Viagem(id = 1, destino = "Seridó", saida = "Natal/RN", inicio = "01/12", fim = "03/12")

    @BeforeTest
    fun trocarAThreadPrincipal() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun devolverAThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test
    fun tocarEmNovaViagemAbreOFormulario() =
        runComposeUiTest {
            val modulo = ModuloDoApp(repositorio = RepositorioFalso(viagens = listOf(viagem)))
            val viagensViewModel = modulo.viagensViewModel()
            val dono = DonoDeTeste()
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides dono,
                    LocalViewModelStoreOwner provides dono,
                ) {
                    ContasDeViagemTema {
                        GrafoDoApp(viagensViewModel = viagensViewModel, modulo = modulo, largo = false)
                    }
                }
            }

            onNodeWithText("Seridó").assertExists()
            onNodeWithText("Nova viagem").performClick()
            onNodeWithText("Salvar viagem").assertExists()
        }

    @Test
    fun tocarNumaViagemAbreAsDespesas() =
        runComposeUiTest {
            val modulo = ModuloDoApp(repositorio = RepositorioFalso(viagens = listOf(viagem)))
            val viagensViewModel = modulo.viagensViewModel()
            val dono = DonoDeTeste()
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides dono,
                    LocalViewModelStoreOwner provides dono,
                ) {
                    ContasDeViagemTema {
                        GrafoDoApp(viagensViewModel = viagensViewModel, modulo = modulo, largo = false)
                    }
                }
            }

            onNodeWithText("Seridó").performClick()
            onNodeWithText("Nenhuma despesa lançada").assertExists()
        }
}

private class DonoDeTeste :
    LifecycleOwner,
    ViewModelStoreOwner {
    private val registro = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registro
    override val viewModelStore = ViewModelStore()

    init {
        registro.currentState = Lifecycle.State.RESUMED
    }
}
