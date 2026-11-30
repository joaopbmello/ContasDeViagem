package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.joaopbmello.contasdeviagem.data.RepositorioEmMemoria
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoViagens(
    val viagens: List<Viagem> = emptyList(),
    val selecionada: Int? = null,
)

class ViagensViewModel(
    private val repositorio: RepositorioEmMemoria,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoViagens())
    val estado: StateFlow<EstadoViagens> = _estado.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            val viagens = repositorio.listar()
            _estado.update { it.copy(viagens = viagens) }
        }
    }

    fun selecionar(id: Int) {
        _estado.update { it.copy(selecionada = id) }
    }
}
