package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.EstadoTela
import io.github.joaopbmello.contasdeviagem.presentation.paraEstadoDeErro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoViagens(
    val tela: EstadoTela = EstadoTela.Carregando,
    val selecionada: Int? = null,
)

class ViagensViewModel(
    private val repositorio: RepositorioDeViagens,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoViagens())
    val estado: StateFlow<EstadoViagens> = _estado.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        if (_estado.value.tela !is EstadoTela.Sucesso) {
            _estado.update { it.copy(tela = EstadoTela.Carregando) }
        }
        viewModelScope.launch {
            val tela =
                try {
                    val lista = repositorio.listar()
                    if (lista.viagens.isEmpty()) {
                        EstadoTela.Vazio
                    } else {
                        EstadoTela.Sucesso(lista.viagens, lista.desatualizada)
                    }
                } catch (cancelamento: CancellationException) {
                    throw cancelamento
                } catch (
                    @Suppress("TooGenericExceptionCaught") erro: Exception,
                ) {
                    erro.paraEstadoDeErro()
                }
            _estado.update { it.copy(tela = tela) }
        }
    }

    fun tentarDeNovo() = carregar()

    fun selecionar(id: Int) {
        _estado.update { it.copy(selecionada = id) }
    }
}
