package io.github.joaopbmello.contasdeviagem.di

import io.github.joaopbmello.contasdeviagem.data.RepositorioComCache
import io.github.joaopbmello.contasdeviagem.domain.Despesa
import io.github.joaopbmello.contasdeviagem.domain.ListaDeViagens
import io.github.joaopbmello.contasdeviagem.domain.RepositorioDeViagens
import io.github.joaopbmello.contasdeviagem.domain.Viagem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class ModuloDoAppTest {
    @BeforeTest
    fun trocarAThreadPrincipal() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun devolverAThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test
    fun montaORepositorioComCacheAPartirDaPasta() {
        val modulo = ModuloDoApp(pastaDeArquivos = "build/teste-modulo")

        assertIs<RepositorioComCache>(modulo.repositorio)
    }

    @Test
    fun montaTodosOsViewModels() {
        val modulo = ModuloDoApp(repositorio = RepositorioVazio())

        assertNotNull(modulo.viagensViewModel())
        assertNotNull(modulo.novaViagemViewModel())
        assertNotNull(modulo.novaDespesaViewModel(viagemId = 1))
    }

    @Test
    fun aceitaOutroRepositorio() {
        val duble = RepositorioVazio()

        val modulo = ModuloDoApp(repositorio = duble)

        assertSame(duble, modulo.repositorio)
    }
}

private class RepositorioVazio : RepositorioDeViagens {
    override suspend fun listar(): ListaDeViagens = ListaDeViagens(emptyList())

    override suspend fun criarViagem(viagem: Viagem): Viagem = viagem

    override suspend fun criarDespesa(
        viagemId: Int,
        despesa: Despesa,
    ): Despesa = despesa
}
