package io.github.joaopbmello.contasdeviagem

import androidx.compose.ui.window.ComposeUIViewController

@Suppress("ktlint:standard:function-naming")
fun MainViewController() = ComposeUIViewController { App(pastaDeArquivos = platform.Foundation.NSHomeDirectory() + "/Documents") }
