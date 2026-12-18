package com.zirakusa.neobanco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.zirakusa.neobanco.data.repository.NeobancoRepository
import com.zirakusa.neobanco.ui.navigation.NeobancoNavHost
import com.zirakusa.neobanco.ui.theme.NeobancoTheme
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeobancoTheme {
                // Inicializar Repository y ViewModel
                val repository = NeobancoRepository(applicationContext)
                val viewModel = NeobancoViewModel(repository)
                val navController = rememberNavController()

                // Mostrar navegación
                NeobancoNavHost(
                    viewModel = viewModel,
                    navController = navController
                )
            }
        }
    }
}
