package com.exemplo.aplicativo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.exemplo.aplicativo.data.BookStore
import com.exemplo.aplicativo.navigation.AppNavigation
import com.exemplo.aplicativo.ui.theme.FolheioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        BookStore.sincronizarComApi() // carrega os livros da API Folheio
        setContent {
            FolheioTheme {
                AppNavigation()
            }
        }
    }
}
