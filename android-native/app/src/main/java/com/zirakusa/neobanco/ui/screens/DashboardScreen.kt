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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    viewModel: NeobancoViewModel,
    onNavigate: (String) -> Unit
) {
    val usuario by viewModel.usuario.collectAsState()
    val boveda by viewModel.boveda.collectAsState()
    val transacciones by viewModel.transacciones.collectAsState()
    val saldoTotal = viewModel.getSaldoTotal()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(24.dp))

            // Header
            Text(
                "¡Hola, ${usuario?.nombre?.split(" ")?.first() ?: "Usuario"}!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Tarjeta Bóveda Segura
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF7C3AED))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Bóveda Segura",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "$${String.format("%.2f", boveda?.saldo ?: 0.0)}",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Text(
                            "Saldo total: $${String.format("%.2f", saldoTotal)}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Acciones rápidas
        item {
            Text(
                "Acciones Rápidas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ActionButton("Transferir", onClick = { onNavigate("boveda") })
                ActionButton("Tarjetas", onClick = { onNavigate("tarjetas") })
                ActionButton("Metas", onClick = { onNavigate("metas") })
                ActionButton("Préstamos", onClick = { onNavigate("prestamos") })
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Movimientos recientes
        item {
            Text(
                "Movimientos Recientes",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(transacciones.take(5)) { transaccion ->
            TransactionItem(transaccion)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ActionButton(
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(70.dp)
            .height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
    ) {
        Text(
            label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF7C3AED),
            maxLines = 2
        )
    }
}

@Composable
fun TransactionItem(transaccion: com.zirakusa.neobanco.data.model.Transaccion) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaccion.descripcion,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1F1F1F)
                )
                Text(
                    transaccion.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            Text(
                "$${String.format("%.2f", transaccion.monto)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = when (transaccion.tipo) {
                    com.zirakusa.neobanco.data.model.TipoTransaccion.INGRESO -> Color(0xFF10B981)
                    com.zirakusa.neobanco.data.model.TipoTransaccion.EGRESO -> Color(0xFFEF4444)
                    else -> Color(0xFF7C3AED)
                }
            )
        }
    }
}
