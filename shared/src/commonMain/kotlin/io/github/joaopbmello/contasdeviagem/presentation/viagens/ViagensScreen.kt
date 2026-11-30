package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.joaopbmello.contasdeviagem.presentation.EstadoTela
import io.github.joaopbmello.contasdeviagem.presentation.componentes.AvisoDeDadosSalvos
import io.github.joaopbmello.contasdeviagem.presentation.componentes.BarraDeTopo
import io.github.joaopbmello.contasdeviagem.presentation.componentes.Carregando
import io.github.joaopbmello.contasdeviagem.presentation.componentes.EstadoVazio
import io.github.joaopbmello.contasdeviagem.presentation.componentes.MensagemDeErro

private val espacoDaLista = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp)
private val espacoEntreItens = 8.dp

@Composable
fun ViagensScreen(
    tela: EstadoTela,
    onAbrirViagem: (Int) -> Unit,
    onNovaViagem: () -> Unit,
    onTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
    selecionada: Int? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = { BarraDeTopo(titulo = "Minhas viagens") },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onNovaViagem) { Text(text = "Nova viagem") }
        },
    ) { espacoDoScaffold ->
        val modificador = Modifier.padding(espacoDoScaffold)
        when (tela) {
            EstadoTela.Carregando -> Carregando(modifier = modificador)
            EstadoTela.Vazio ->
                EstadoVazio(
                    titulo = "Nenhuma viagem cadastrada",
                    mensagem = "Cadastre a próxima viagem para começar a lançar as despesas.",
                    modifier = modificador,
                )
            EstadoTela.Erro.SemConexao ->
                ErroDaLista(
                    erro = EstadoTela.Erro.SemConexao,
                    onTentarDeNovo = onTentarDeNovo,
                    modifier = modificador,
                )
            EstadoTela.Erro.RespostaInvalida ->
                ErroDaLista(
                    erro = EstadoTela.Erro.RespostaInvalida,
                    onTentarDeNovo = onTentarDeNovo,
                    modifier = modificador,
                )
            is EstadoTela.Sucesso ->
                LazyColumn(
                    modifier = modificador.fillMaxSize(),
                    contentPadding = espacoDaLista,
                    verticalArrangement = Arrangement.spacedBy(espacoEntreItens),
                ) {
                    if (tela.desatualizada) {
                        item(key = "aviso") { AvisoDeDadosSalvos() }
                    }
                    items(items = tela.viagens, key = { it.id }) { viagem ->
                        ViagemItem(
                            viagem = viagem,
                            onClick = { onAbrirViagem(viagem.id) },
                            selecionada = viagem.id == selecionada,
                        )
                    }
                }
        }
    }
}

@Composable
private fun ErroDaLista(
    erro: EstadoTela.Erro,
    onTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MensagemDeErro(titulo = erro.titulo, mensagem = erro.mensagem, onTentarDeNovo = onTentarDeNovo, modifier = modifier)
}
