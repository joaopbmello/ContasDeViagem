package io.github.joaopbmello.contasdeviagem.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.TipoComprovante
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import io.github.joaopbmello.contasdeviagem.presentation.tema.ContasDeViagemTema
import io.github.joaopbmello.contasdeviagem.presentation.viagem.ViagemScreen
import io.github.joaopbmello.contasdeviagem.presentation.viagens.NovaViagemScreen
import io.github.joaopbmello.contasdeviagem.presentation.viagens.ViagensScreen
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TelasTest {
    private val despesa = Despesa("1", "01/12", "Caicó/RN", "Almoço", TipoComprovante.RECIBO, 4_200)
    private val viagem =
        Viagem(
            id = 1,
            destino = "Seridó",
            saida = "Natal/RN",
            inicio = "01/12",
            fim = "03/12",
            despesas = listOf(despesa),
        )

    @Test
    fun listaMostraAsViagens() =
        runComposeUiTest {
            setContent {
                ContasDeViagemTema {
                    ViagensScreen(
                        tela = EstadoTela.Sucesso(listOf(viagem)),
                        onAbrirViagem = {},
                        onNovaViagem = {},
                        onTentarDeNovo = {},
                    )
                }
            }

            onNodeWithText("Seridó").assertIsDisplayed()
        }

    @Test
    fun listaCarregandoMostraOIndicador() =
        runComposeUiTest {
            setContent {
                ContasDeViagemTema {
                    ViagensScreen(
                        tela = EstadoTela.Carregando,
                        onAbrirViagem = {},
                        onNovaViagem = {},
                        onTentarDeNovo = {},
                    )
                }
            }

            onNodeWithContentDescription("Carregando as viagens").assertExists()
        }

    @Test
    fun listaVaziaMostraAMensagem() =
        runComposeUiTest {
            setContent {
                ContasDeViagemTema {
                    ViagensScreen(tela = EstadoTela.Vazio, onAbrirViagem = {}, onNovaViagem = {}, onTentarDeNovo = {})
                }
            }

            onNodeWithText("Nenhuma viagem cadastrada").assertIsDisplayed()
        }

    @Test
    fun semConexaoMostraOErroEPermiteTentarDeNovo() =
        runComposeUiTest {
            var tentouDeNovo = false
            setContent {
                ContasDeViagemTema {
                    ViagensScreen(
                        tela = EstadoTela.Erro.SemConexao,
                        onAbrirViagem = {},
                        onNovaViagem = {},
                        onTentarDeNovo = { tentouDeNovo = true },
                    )
                }
            }

            onNodeWithText("Sem conexão").assertIsDisplayed()
            onNodeWithText("Tentar de novo").performClick()
            assertTrue(tentouDeNovo)
        }

    @Test
    fun respostaInvalidaMostraOutroErro() =
        runComposeUiTest {
            setContent {
                ContasDeViagemTema {
                    ViagensScreen(
                        tela = EstadoTela.Erro.RespostaInvalida,
                        onAbrirViagem = {},
                        onNovaViagem = {},
                        onTentarDeNovo = {},
                    )
                }
            }

            onNodeWithText("Problema no servidor").assertIsDisplayed()
        }

    @Test
    fun formularioInvalidoNaoDeixaSalvar() =
        runComposeUiTest {
            setContent {
                ContasDeViagemTema {
                    NovaViagemScreen(
                        formulario = FormularioViagem(destino = "Seridó", inicio = "3213", fim = "0312"),
                        onFormularioChange = {},
                        onSalvar = {},
                        onVoltar = {},
                    )
                }
            }

            onNodeWithText("Salvar viagem").assertIsNotEnabled()
            onNodeWithText("Data inválida: confira o dia e o mês").assertExists()
        }

    @Test
    fun formularioValidoDeixaSalvar() =
        runComposeUiTest {
            var salvou = false
            setContent {
                ContasDeViagemTema {
                    NovaViagemScreen(
                        formulario = FormularioViagem(destino = "Seridó", inicio = "0112", fim = "0312"),
                        onFormularioChange = {},
                        onSalvar = { salvou = true },
                        onVoltar = {},
                    )
                }
            }

            onNodeWithText("Salvar viagem").assertIsEnabled().performClick()
            assertTrue(salvou)
        }

    @Test
    fun viagemMostraAsDespesas() =
        runComposeUiTest {
            setContent {
                ContasDeViagemTema {
                    ViagemScreen(viagem = viagem, onLancarDespesa = {})
                }
            }

            onNodeWithText("Almoço").assertIsDisplayed()
            onNodeWithText("Lançar despesa").assertIsDisplayed()
        }
}
