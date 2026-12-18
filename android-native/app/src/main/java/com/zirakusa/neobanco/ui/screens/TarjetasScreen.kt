package com.zirakusa.neobanco.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zirakusa.neobanco.data.model.TipoTarjeta
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel

@Composable
fun TarjetasScreen(
    viewModel: NeobancoViewModel,
    onNavigate: (String) -> Unit
) {
    val tarjetas by viewModel.tarjetas.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var tipoSeleccionado by remember { mutableStateOf(TipoTarjeta.DEBITO) }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Crear Nueva Tarjeta") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("¿Qué tipo de tarjeta deseas?", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    TipoTarjeta.values().forEach { tipo ->
                        Button(
                            onClick = {
                                tipoSeleccionado = tipo
                                viewModel.crearTarjeta(tipo, "Usuario")
                                mostrarDialogo = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF7C3AED)
                            )
                        ) {
                            Text(tipo.name)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                Button(
                    onClick = { mostrarDialogo = false },
                    colors = ButtonDefaults.textButtonColors()
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Mis Tarjetas",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F1F1F)
                )
                Button(
                    onClick = { mostrarDialogo = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7C3AED)
                    )
                ) {
                    Text("+", color = Color.White)
                }
            }
        }

        items(tarjetas) { tarjeta ->
            TarjetaCard(
                tarjeta = tarjeta,
                onCongelar = { viewModel.congelarTarjeta(tarjeta.id) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TarjetaCard(
    tarjeta: com.zirakusa.neobanco.data.model.Tarjeta,
    onCongelar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (tarjeta.tipo) {
                TipoTarjeta.DEBITO -> Color(0xFF7C3AED)
                TipoTarjeta.CREDITO -> Color(0xFFFB923C)
                TipoTarjeta.VIRTUAL -> Color(0xFF06B6D4)
            }
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    tarjeta.tipo.name,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    tarjeta.numero,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Saldo",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                        Text(
                            "$${String.format("%.2f", tarjeta.saldo)}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onCongelar,
                        modifier = Modifier.height(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.3f)
                        ),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Text(
                            if (tarjeta.congelada) "Descongelar" else "Congelar",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
