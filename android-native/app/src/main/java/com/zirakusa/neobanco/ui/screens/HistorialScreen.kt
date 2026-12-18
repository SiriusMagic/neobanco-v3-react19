package com.zirakusa.neobanco.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel

@Composable
fun HistorialScreen(viewModel: NeobancoViewModel) {
    val transacciones by viewModel.transacciones.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize().background(Fondo),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item {
            Text("Historial", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Tinta)
            Spacer(Modifier.height(16.dp))
            if (transacciones.isEmpty()) Text("Aún no hay movimientos.", color = Gris)
        }
        items(transacciones, key = { it.id }) { Movimiento(it) }
    }
}
