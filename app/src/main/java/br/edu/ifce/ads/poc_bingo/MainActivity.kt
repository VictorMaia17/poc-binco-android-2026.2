package br.edu.ifce.ads.poc_bingo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.ifce.ads.poc_bingo.ui.BingoApp
import br.edu.ifce.ads.poc_bingo.ui.theme.PocbingoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Cabeçalho e rodapé são azuis escuros: ícones das barras do sistema em branco.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            PocbingoTheme {
                BingoApp()
            }
        }
    }
}
