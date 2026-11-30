package io.github.joaopbmello.contasdeviagem.presentation.viagem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.FormularioDespesa
import io.github.joaopbmello.contasdeviagem.presentation.avisoAoSalvar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoNovaDespesa(
    val formulario: FormularioDespesa = FormularioDespesa(),
    val salvando: Boolean = false,
    val aviso: String? = null,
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
        if (_estado.value.salvando) return
        val despesa = _estado.value.formulario.paraDespesa(id = "") ?: return
        _estado.update { it.copy(salvando = true, aviso = null) }
        viewModelScope.launch {
            try {
                repositorio.criarDespesa(viagemId, despesa)
                _estado.update { it.copy(salvando = false, salva = true) }
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (
                @Suppress("TooGenericExceptionCaught") erro: Exception,
            ) {
                _estado.update { it.copy(salvando = false, aviso = erro.avisoAoSalvar()) }
            }
        }
    }
}
