package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.joaopbmello.contasdeviagem.presentation.EstadoTela
import io.github.joaopbmello.contasdeviagem.presentation.componentes.EstadoVazio
import io.github.joaopbmello.contasdeviagem.presentation.viagem.ViagemScreen
import io.github.joaopbmello.contasdeviagem.presentation.viagensOuVazio

private const val PESO_DA_LISTA = 1f
private const val PESO_DO_DETALHE = 1.5f

@Composable
fun TelaInicial(
    largo: Boolean,
    tela: EstadoTela,
    selecionada: Int?,
    onAbrirViagem: (Int) -> Unit,
    onNovaViagem: () -> Unit,
    onLancarDespesa: (Int) -> Unit,
    onTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (largo) {
        Row(modifier = modifier.fillMaxSize()) {
            ViagensScreen(
                tela = tela,
                onAbrirViagem = onAbrirViagem,
                onNovaViagem = onNovaViagem,
                onTentarDeNovo = onTentarDeNovo,
                selecionada = selecionada,
                modifier = Modifier.weight(PESO_DA_LISTA),
            )
            VerticalDivider()
            val viagem = tela.viagensOuVazio.find { it.id == selecionada }
            if (viagem == null) {
                EstadoVazio(
                    titulo = "Nenhuma viagem aberta",
                    mensagem = "Escolha uma viagem na lista para ver as despesas.",
                    modifier = Modifier.weight(PESO_DO_DETALHE),
                )
            } else {
                ViagemScreen(
                    viagem = viagem,
                    onLancarDespesa = { onLancarDespesa(viagem.id) },
                    modifier = Modifier.weight(PESO_DO_DETALHE),
                )
            }
        }
    } else {
        ViagensScreen(
            tela = tela,
            onAbrirViagem = onAbrirViagem,
            onNovaViagem = onNovaViagem,
            onTentarDeNovo = onTentarDeNovo,
            modifier = modifier,
        )
    }
}
