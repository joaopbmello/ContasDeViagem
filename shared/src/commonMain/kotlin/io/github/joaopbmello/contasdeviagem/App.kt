package io.github.joaopbmello.contasdeviagem

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import io.github.joaopbmello.contasdeviagem.di.ModuloDoApp
import io.github.joaopbmello.contasdeviagem.presentation.navegacao.GrafoDoApp
import io.github.joaopbmello.contasdeviagem.presentation.tema.ContasDeViagemTema

@Composable
fun App(pastaDeArquivos: String) {
    ContasDeViagemTema {
        val modulo = remember(pastaDeArquivos) { ModuloDoApp(pastaDeArquivos) }
        val viagensViewModel = viewModel { modulo.viagensViewModel() }
        val largo =
            currentWindowAdaptiveInfo()
                .windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
        GrafoDoApp(viagensViewModel = viagensViewModel, modulo = modulo, largo = largo)
    }
}
