package io.github.joaopbmello.contasdeviagem.presentation.viagem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.FormularioDespesa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoNovaDespesa(
    val formulario: FormularioDespesa = FormularioDespesa(),
    val salva: Boolean = false,
)

class NovaDespesaViewModel(
    private val repositorio: RepositorioDeViagens,
    private val viagemId: Int,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoNovaDespesa())
    val estado: StateFlow<EstadoNovaDespesa> = _estado.asStateFlow()

    fun alterar(formulario: FormularioDespesa) {
        _estado.update { it.copy(formulario = formulario) }
    }

    fun salvar() {
        val despesa = _estado.value.formulario.paraDespesa(id = "") ?: return
        viewModelScope.launch {
            repositorio.criarDespesa(viagemId, despesa)
            _estado.update { it.copy(salva = true) }
        }
    }
}
