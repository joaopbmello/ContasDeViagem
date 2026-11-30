package io.github.joaopbmello.contasdeviagem.presentation.viagens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.joaopbmello.contasdeviagem.presentation.EstadoTela
import io.github.joaopbmello.contasdeviagem.presentation.FormularioViagem
import io.github.joaopbmello.contasdeviagem.presentation.tema.ContasDeViagemTema
import io.github.joaopbmello.contasdeviagem.presentation.viagensDeExemplo

@Preview
@Composable
private fun ViagensComDadosPreview() {
    ContasDeViagemTema {
        ViagensScreen(
            tela = EstadoTela.Sucesso(viagensDeExemplo),
            onAbrirViagem = {},
            onNovaViagem = {},
            onTentarDeNovo = {},
        )
    }
}

@Preview
@Composable
private fun ViagensEscuroPreview() {
    ContasDeViagemTema(escuro = true) {
        ViagensScreen(
            tela = EstadoTela.Sucesso(viagensDeExemplo),
            onAbrirViagem = {},
            onNovaViagem = {},
            onTentarDeNovo = {},
            selecionada = 1,
        )
    }
}

@Preview
@Composable
private fun ViagensDesatualizadaPreview() {
    ContasDeViagemTema {
        ViagensScreen(
            tela = EstadoTela.Sucesso(viagensDeExemplo, desatualizada = true),
            onAbrirViagem = {},
            onNovaViagem = {},
            onTentarDeNovo = {},
        )
    }
}

@Preview
@Composable
private fun ViagensVaziaPreview() {
    ContasDeViagemTema {
        ViagensScreen(tela = EstadoTela.Vazio, onAbrirViagem = {}, onNovaViagem = {}, onTentarDeNovo = {})
    }
}

@Preview
@Composable
private fun ViagensCarregandoPreview() {
    ContasDeViagemTema {
        ViagensScreen(tela = EstadoTela.Carregando, onAbrirViagem = {}, onNovaViagem = {}, onTentarDeNovo = {})
    }
}

@Preview
@Composable
private fun ViagensSemConexaoPreview() {
    ContasDeViagemTema {
        ViagensScreen(
            tela = EstadoTela.Erro.SemConexao,
            onAbrirViagem = {},
            onNovaViagem = {},
            onTentarDeNovo = {},
        )
    }
}

@Preview
@Composable
private fun ViagensRespostaInvalidaPreview() {
    ContasDeViagemTema {
        ViagensScreen(
            tela = EstadoTela.Erro.RespostaInvalida,
            onAbrirViagem = {},
            onNovaViagem = {},
            onTentarDeNovo = {},
        )
    }
}

@Preview
@Composable
private fun NovaViagemComAvisoPreview() {
    ContasDeViagemTema {
        NovaViagemScreen(
            formulario = FormularioViagem(destino = "Seridó", inicio = "0112", fim = "0312"),
            onFormularioChange = {},
            onSalvar = {},
            onVoltar = {},
            aviso = "Sem conexão: nada foi salvo. Seus dados continuam aqui; tente de novo.",
        )
    }
}

@Preview
@Composable
private fun NovaViagemVaziaPreview() {
    ContasDeViagemTema {
        NovaViagemScreen(formulario = FormularioViagem(), onFormularioChange = {}, onSalvar = {}, onVoltar = {})
    }
}

@Preview
@Composable
private fun NovaViagemComErroPreview() {
    ContasDeViagemTema {
        NovaViagemScreen(
            formulario = FormularioViagem(destino = "Interior do Ceará", inicio = "3210", fim = "2210"),
            onFormularioChange = {},
            onSalvar = {},
            onVoltar = {},
        )
    }
}
