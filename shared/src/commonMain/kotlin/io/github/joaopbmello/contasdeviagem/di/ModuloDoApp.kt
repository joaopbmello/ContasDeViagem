package io.github.joaopbmello.contasdeviagem.di

import io.github.joaopbmello.contasdeviagem.data.RepositorioEmMemoria
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.viagem.NovaDespesaViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagensDeExemplo

class ModuloDoApp(
    val repositorio: RepositorioDeViagens = RepositorioEmMemoria(viagensDeExemplo),
) {
    fun viagensViewModel(): ViagensViewModel = ViagensViewModel(repositorio)

    fun novaViagemViewModel(): NovaViagemViewModel = NovaViagemViewModel(repositorio)

    fun novaDespesaViewModel(viagemId: Int): NovaDespesaViewModel = NovaDespesaViewModel(repositorio, viagemId)
}
