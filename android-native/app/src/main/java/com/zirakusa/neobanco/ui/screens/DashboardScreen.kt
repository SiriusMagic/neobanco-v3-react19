package com.zirakusa.neobanco.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F8F8))) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Encabezado profesional
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Hola, ${usuario?.nombre?.split(" ")?.first() ?: "Alex"} 👋",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF999999)
                        )
                        Text(
                            "Neobanco",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F1F1F)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Color(0xFF7C3AED))
                        }
                        IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Info, contentDescription = "Soporte", tint = Color(0xFF7C3AED))
                        }
                    }
                }
            }

            // Tarjeta Bóveda Segura profesional
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .shadow(6.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF7C3AED),
                                        Color(0xFF6B2FDE)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "🔒 Bóveda Segura",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                IconButton(onClick = {}, modifier = Modifier.size(32.dp)) {
                                    Text("👁️", fontSize = 16.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "$${String.format("%.2f", boveda?.saldo ?: 10000.0)}",
                                color = Color.White,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Saldo disponible",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Button(
                                onClick = {},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f)
                                ),
                                border = androidx.compose.material3.ButtonDefaults.outlinedButtonBorder
                            ) {
                                Text(
                                    "+4.5% Rendimiento anual",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onNavigate("boveda") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f)
                                    )
                                ) {
                                    Text("+ Añadir dinero", color = Color.White, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = {},
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f)
                                    )
                                ) {
                                    Text("⬇ Retirar", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }

            // Acciones Rápidas
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Acciones Rápidas",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1F1F)
                    )
                    TextButton(onClick = {}) {
                        Text("Ver más", color = Color(0xFF7C3AED), fontSize = 12.sp)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionButtonCard("📤 Transferir", Color(0xFF7C3AED)) { onNavigate("boveda") }
                    ActionButtonCard("💳 Tarjetas", Color(0xFF7C3AED)) { onNavigate("tarjetas") }
                    ActionButtonCard("🎯 Metas", Color(0xFFEF4444)) { onNavigate("metas") }
                    ActionButtonCard("💰 Préstamos", Color(0xFF10B981)) { onNavigate("prestamos") }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }

            // Movimientos Recientes
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Movimientos Recientes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1F1F)
                    )
                    TextButton(onClick = {}) {
                        Text("Ver todos", color = Color(0xFF7C3AED), fontSize = 12.sp)
                    }
                }
            }

            items(transacciones.take(5)) { transaccion ->
                TransactionItem(transaccion)
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun ActionButtonCard(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(100.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.1f))
            ) {
                Text(label.first().toString(), color = color, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                label.substringAfter(" "),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1F1F1F)
            )
        }
    }
}

@Composable
fun TransactionItem(transaccion: com.zirakusa.neobanco.data.model.Transaccion) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when {
                        transaccion.descripcion.contains("Super") -> "🛒"
                        transaccion.descripcion.contains("Transferencia") -> "⬇️"
                        transaccion.descripcion.contains("Suscripción") -> "📦"
                        transaccion.descripcion.contains("Depósito") -> "🔒"
                        else -> "💳"
                    },
                    fontSize = 24.sp
                )
            }

            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(
                    transaccion.descripcion,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1F1F1F)
                )
                Text(
                    transaccion.fecha.format(DateTimeFormatter.ofPattern("dd MMM")),
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            }

            Text(
                "${if (transaccion.tipo == com.zirakusa.neobanco.data.model.TipoTransaccion.INGRESO) "+" else "-"}$${String.format("%.2f", transaccion.monto)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = when (transaccion.tipo) {
                    com.zirakusa.neobanco.data.model.TipoTransaccion.INGRESO -> Color(0xFF10B981)
                    com.zirakusa.neobanco.data.model.TipoTransaccion.EGRESO -> Color(0xFF1F1F1F)
                    else -> Color(0xFF7C3AED)
                }
            )
        }
    }
}
