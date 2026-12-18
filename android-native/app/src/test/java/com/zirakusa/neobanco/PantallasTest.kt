package com.zirakusa.neobanco

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.zirakusa.neobanco.data.repository.NeobancoRepository
import com.zirakusa.neobanco.ui.navigation.NeobancoNavHost
import com.zirakusa.neobanco.ui.theme.NeobancoTheme
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h915dp-xxhdpi")
class PantallasTest {
    @get:Rule val regla = createComposeRule()

    private fun abrir() {
        val vm = NeobancoViewModel(NeobancoRepository(RuntimeEnvironment.getApplication()))
        regla.setContent { NeobancoTheme { NeobancoNavHost(viewModel = vm) } }
    }

    @Test fun inicioMuestraBovedaYMovimientosDeEjemplo() {
        abrir()
        regla.onNodeWithText("$10.000,00").assertExists()
        regla.onNodeWithText("Supermercado").assertExists()
        regla.onNodeWithText("-$45,20").assertExists()
        regla.onRoot().captureRoboImage("build/capturas/inicio.png")
    }

    @Test fun ocultarSaldo() {
        abrir()
        regla.onNodeWithText("Ocultar").performClick()
        regla.onNodeWithText("$10.000,00").assertDoesNotExist()
        regla.onNodeWithText("Mostrar").assertExists()
    }

    @Test fun barraInferiorAbreHistorial() {
        abrir()
        regla.onNodeWithText("Historial").performClick()
        regla.onNodeWithText("Bóveda Segura - Depósito").assertExists()
        regla.onRoot().captureRoboImage("build/capturas/historial.png")
    }

    /** Arranque real: la actividad del manifiesto con su tema, como al tocar el icono. */
    @Test fun laActividadPrincipalArranca() {
        Robolectric.buildActivity(MainActivity::class.java).setup().use { control ->
            check(!control.get().isFinishing) { "MainActivity se cerró al abrir" }
        }
    }
}
