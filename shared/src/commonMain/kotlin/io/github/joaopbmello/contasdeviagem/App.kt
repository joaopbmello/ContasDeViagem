package io.github.joaopbmello.contasdeviagem

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import io.github.joaopbmello.contasdeviagem.data.RepositorioEmMemoria
import io.github.joaopbmello.contasdeviagem.presentation.navegacao.GrafoDoApp
import io.github.joaopbmello.contasdeviagem.presentation.tema.ContasDeViagemTema
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagensDeExemplo

@Composable
fun App() {
    ContasDeViagemTema {
        val repositorio = remember { RepositorioEmMemoria(viagensDeExemplo) }
        val viagensViewModel = viewModel { ViagensViewModel(repositorio) }
        val largo =
            currentWindowAdaptiveInfo()
                .windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
        GrafoDoApp(viagensViewModel = viagensViewModel, repositorio = repositorio, largo = largo)
    }
}
