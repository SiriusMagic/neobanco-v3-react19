package com.zirakusa.neobanco

import android.view.ViewGroup
import android.webkit.WebView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Neobanco abre sin cerrarse y carga la web empaquetada, nunca una dirección de internet. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ArranqueTest {
    @Test fun abreYCargaLaWebEmpaquetada() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val web = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as WebView
        assertEquals(MainActivity.START, shadowOf(web).lastLoadedUrl)
        assertTrue(web.settings.javaScriptEnabled)
        assertTrue(web.settings.domStorageEnabled)
    }

    @Test fun laWebEstaEnElApk() {
        val files = RuntimeEnvironment.getApplication().assets.list("web").orEmpty()
        assertTrue("falta assets/web/index.html: corre tools/copy-web.sh", "index.html" in files)
    }
}
