package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.presentation.FormularioViagem
import io.github.joaopbmello.contasdeviagem.presentation.avisoAoSalvar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoNovaViagem(
    val formulario: FormularioViagem = FormularioViagem(),
    val salvando: Boolean = false,
    val aviso: String? = null,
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
        val atual = _estado.value
        if (!atual.formulario.valido || atual.salvando) return
        _estado.update { it.copy(salvando = true, aviso = null) }
        viewModelScope.launch {
            try {
                val criada = repositorio.criarViagem(atual.formulario.paraViagem(id = 0))
                _estado.update { it.copy(salvando = false, idCriado = criada.id) }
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
