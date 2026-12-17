package com.zirakusa.neobanco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.zirakusa.neobanco.ui.screens.LoginScreen
import com.zirakusa.neobanco.ui.theme.NeobancoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NeobancoTheme {
                // TODO: Initialize Supabase client
                // val supabase = createSupabaseClient(...)
                LoginScreen()
            }
        }
    }
}
