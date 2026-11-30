package io.github.joaopbmello.contasdeviagem.presentation

import io.github.joaopbmello.contasdeviagem.domain.FalhaDoBackend
import io.github.joaopbmello.contasdeviagem.domain.Viagem

sealed interface EstadoTela {
    data object Carregando : EstadoTela

    data object Vazio : EstadoTela

    data class Sucesso(
        val viagens: List<Viagem>,
        val desatualizada: Boolean = false,
    ) : EstadoTela

    sealed interface Erro : EstadoTela {
        val titulo: String
        val mensagem: String

        data object SemConexao : Erro {
            override val titulo = "Sem conexão"
            override val mensagem = "Não foi possível falar com o servidor. Confira a internet e tente de novo."
        }

        data object RespostaInvalida : Erro {
            override val titulo = "Problema no servidor"
            override val mensagem = "O servidor respondeu de um jeito inesperado. Tente de novo daqui a pouco."
        }
    }
}

val EstadoTela.viagensOuVazio: List<Viagem>
    get() = (this as? EstadoTela.Sucesso)?.viagens.orEmpty()

fun Throwable.paraEstadoDeErro(): EstadoTela.Erro =
    when (this) {
        is FalhaDoBackend.SemConexao -> EstadoTela.Erro.SemConexao
        else -> EstadoTela.Erro.RespostaInvalida
    }

fun Throwable.avisoAoSalvar(): String =
    when (this) {
        is FalhaDoBackend.SemConexao -> "Sem conexão: nada foi salvo. Seus dados continuam aqui; tente de novo."
        else -> "O servidor não aceitou o envio. Seus dados continuam aqui; tente de novo."
    }
