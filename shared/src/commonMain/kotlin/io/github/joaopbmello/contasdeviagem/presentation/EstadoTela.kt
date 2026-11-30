package io.github.joaopbmello.contasdeviagem.presentation

import io.github.joaopbmello.contasdeviagem.domain.Viagem

sealed interface EstadoTela {
    data object Carregando : EstadoTela

    data object Vazio : EstadoTela

    data class Sucesso(
        val viagens: List<Viagem>,
    ) : EstadoTela

    data class Erro(
        val mensagem: String,
    ) : EstadoTela
}

val EstadoTela.viagensOuVazio: List<Viagem>
    get() = (this as? EstadoTela.Sucesso)?.viagens.orEmpty()
