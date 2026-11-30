package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.FormularioViagem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoNovaViagem(
    val formulario: FormularioViagem = FormularioViagem(),
    val idCriado: Int? = null,
)

class NovaViagemViewModel(
    private val repositorio: RepositorioDeViagens,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoNovaViagem())
    val estado: StateFlow<EstadoNovaViagem> = _estado.asStateFlow()

    fun alterar(formulario: FormularioViagem) {
        _estado.update { it.copy(formulario = formulario) }
    }

    fun salvar() {
        val formulario = _estado.value.formulario
        if (!formulario.valido) return
        viewModelScope.launch {
            val criada = repositorio.criarViagem(formulario.paraViagem(id = 0))
            _estado.update { it.copy(idCriado = criada.id) }
        }
    }
}
