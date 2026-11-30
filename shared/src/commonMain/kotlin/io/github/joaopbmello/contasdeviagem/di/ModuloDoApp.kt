package io.github.joaopbmello.contasdeviagem.di

import io.github.joaopbmello.contasdeviagem.data.remoto.RepositorioRemoto
import io.github.joaopbmello.contasdeviagem.data.remoto.criarClienteHttp
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.viagem.NovaDespesaViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensViewModel

class ModuloDoApp(
    val repositorio: RepositorioDeViagens = RepositorioRemoto(criarClienteHttp()),
) {
    fun viagensViewModel(): ViagensViewModel = ViagensViewModel(repositorio)

    fun novaViagemViewModel(): NovaViagemViewModel = NovaViagemViewModel(repositorio)

    fun novaDespesaViewModel(viagemId: Int): NovaDespesaViewModel = NovaDespesaViewModel(repositorio, viagemId)
}
