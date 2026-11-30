package io.github.joaopbmello.contasdeviagem.presentation.navegacao

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import io.github.joaopbmello.contasdeviagem.data.RepositorioEmMemoria
import io.github.joaopbmello.contasdeviagem.presentation.EstadoTela
import io.github.joaopbmello.contasdeviagem.presentation.componentes.Carregando
import io.github.joaopbmello.contasdeviagem.presentation.componentes.MensagemDeErro
import io.github.joaopbmello.contasdeviagem.presentation.viagem.NovaDespesaScreen
import io.github.joaopbmello.contasdeviagem.presentation.viagem.NovaDespesaViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagem.ViagemScreen
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemScreen
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagens.TelaInicial
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensViewModel
import io.github.joaopbmello.contasdeviagem.presentation.viagensOuVazio

@Composable
fun GrafoDoApp(
    viagensViewModel: ViagensViewModel,
    repositorio: RepositorioEmMemoria,
    largo: Boolean,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Viagens, modifier = modifier) {
        composable<Viagens> {
            val estado by viagensViewModel.estado.collectAsStateWithLifecycle()
            TelaInicial(
                largo = largo,
                tela = estado.tela,
                selecionada = estado.selecionada,
                onAbrirViagem = { id ->
                    if (largo) viagensViewModel.selecionar(id) else navController.navigate(ViagemDetalhe(id))
                },
                onNovaViagem = { navController.navigate(NovaViagem) },
                onLancarDespesa = { id -> navController.navigate(NovaDespesa(id)) },
                onTentarDeNovo = viagensViewModel::tentarDeNovo,
            )
        }
        destinoDaViagem(navController, viagensViewModel)
        destinoNovaViagem(navController, viagensViewModel, repositorio)
        destinoNovaDespesa(navController, viagensViewModel, repositorio)
    }
}

private fun NavGraphBuilder.destinoDaViagem(
    navController: NavHostController,
    viagensViewModel: ViagensViewModel,
) {
    composable<ViagemDetalhe>(deepLinks = listOf(navDeepLink<ViagemDetalhe>(basePath = BASE_DO_DEEP_LINK))) { entrada ->
        val id = entrada.toRoute<ViagemDetalhe>().id
        val estado by viagensViewModel.estado.collectAsStateWithLifecycle()
        // Aberta por deep link, a viagem pode chegar antes de a lista terminar de carregar.
        when (val tela = estado.tela) {
            EstadoTela.Carregando -> Carregando(descricao = "Carregando a viagem")
            is EstadoTela.Erro -> MensagemDeErro(tela.mensagem, onTentarDeNovo = viagensViewModel::tentarDeNovo)
            EstadoTela.Vazio, is EstadoTela.Sucesso ->
                ViagemScreen(
                    viagem = tela.viagensOuVazio.find { it.id == id },
                    onLancarDespesa = { navController.navigate(NovaDespesa(id)) },
                    onVoltar = { navController.navigateUp() },
                )
        }
    }
}

private fun NavGraphBuilder.destinoNovaViagem(
    navController: NavHostController,
    viagensViewModel: ViagensViewModel,
    repositorio: RepositorioEmMemoria,
) {
    composable<NovaViagem> {
        val viewModel = viewModel { NovaViagemViewModel(repositorio) }
        val estado by viewModel.estado.collectAsStateWithLifecycle()
        LaunchedEffect(estado.idCriado) {
            estado.idCriado?.let { id ->
                viagensViewModel.carregar()
                viagensViewModel.selecionar(id)
                navController.navigateUp()
            }
        }
        NovaViagemScreen(
            formulario = estado.formulario,
            onFormularioChange = viewModel::alterar,
            onSalvar = viewModel::salvar,
            onVoltar = { navController.navigateUp() },
        )
    }
}

private fun NavGraphBuilder.destinoNovaDespesa(
    navController: NavHostController,
    viagensViewModel: ViagensViewModel,
    repositorio: RepositorioEmMemoria,
) {
    composable<NovaDespesa> { entrada ->
        val viagemId = entrada.toRoute<NovaDespesa>().viagemId
        val viewModel = viewModel { NovaDespesaViewModel(repositorio, viagemId) }
        val estado by viewModel.estado.collectAsStateWithLifecycle()
        val estadoDasViagens by viagensViewModel.estado.collectAsStateWithLifecycle()
        LaunchedEffect(estado.salva) {
            if (estado.salva) {
                viagensViewModel.carregar()
                navController.navigateUp()
            }
        }
        NovaDespesaScreen(
            nomeDaViagem =
                estadoDasViagens.tela.viagensOuVazio
                    .find { it.id == viagemId }
                    ?.destino
                    .orEmpty(),
            formulario = estado.formulario,
            onFormularioChange = viewModel::alterar,
            onSalvar = viewModel::salvar,
            onVoltar = { navController.navigateUp() },
        )
    }
}
