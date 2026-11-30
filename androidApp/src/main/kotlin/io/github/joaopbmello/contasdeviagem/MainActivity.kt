package io.github.joaopbmello.contasdeviagem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(pastaDeArquivos = filesDir.absolutePath)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(pastaDeArquivos = LocalContext.current.filesDir.absolutePath)
}
