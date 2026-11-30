package io.github.joaopbmello.contasdeviagem.presentation.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val espacoInterno = 12.dp

@Composable
fun AvisoDeDadosSalvos(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            text = "Sem conexão. Mostrando as viagens salvas no aparelho, que podem estar desatualizadas.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(espacoInterno),
        )
    }
}
