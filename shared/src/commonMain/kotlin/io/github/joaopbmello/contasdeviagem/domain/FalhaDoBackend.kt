package io.github.joaopbmello.contasdeviagem.domain

sealed class FalhaDoBackend(
    mensagem: String,
    causa: Throwable?,
) : Exception(mensagem, causa) {
    class SemConexao(
        causa: Throwable? = null,
    ) : FalhaDoBackend("Sem conexão com o servidor", causa)

    class RespostaInvalida(
        causa: Throwable? = null,
    ) : FalhaDoBackend("Resposta inválida do servidor", causa)
}
