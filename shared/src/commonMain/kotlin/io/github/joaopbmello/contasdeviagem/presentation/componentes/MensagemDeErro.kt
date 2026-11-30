package io.github.joaopbmello.contasdeviagem.presentation.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val espacamento = 24.dp
private val espacoAntesDoBotao = 16.dp
private val espacoAbaixoDoTitulo = 8.dp

@Composable
fun MensagemDeErro(
    mensagem: String,
    onTentarDeNovo: () -> Unit,
    modifier: Modifier = Modifier,
    titulo: String? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(espacamento),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (titulo != null) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(espacoAbaixoDoTitulo))
        }
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(espacoAntesDoBotao))
        Button(onClick = onTentarDeNovo) { Text(text = "Tentar de novo") }
    }
}
