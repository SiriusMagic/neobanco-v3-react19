package com.zirakusa.neobanco.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zirakusa.neobanco.data.model.TipoTransaccion
import com.zirakusa.neobanco.data.model.Transaccion
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val Morado = Color(0xFF7C3AED)
val Tinta = Color(0xFF15131F)
val Gris = Color(0xFF8A8794)
val Fondo = Color(0xFFF7F7FA)

private val formatoDinero = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.forLanguageTag("es-ES")))
fun dinero(valor: Double): String = "$" + formatoDinero.format(valor)

fun fechaCorta(t: Transaccion): String {
    val dia = t.fecha.toLocalDate()
    val hoy = LocalDate.now()
    return when (dia) {
        hoy -> "Hoy, " + t.fecha.format(DateTimeFormatter.ofPattern("HH:mm"))
        hoy.minusDays(1) -> "Ayer"
        else -> t.fecha.format(DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es")))
            .replace(".", "").split(" ").joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
    }
}

@Composable
fun DashboardScreen(viewModel: NeobancoViewModel, onNavigate: (String) -> Unit) {
    val usuario by viewModel.usuario.collectAsState()
    val boveda by viewModel.boveda.collectAsState()
    val transacciones by viewModel.transacciones.collectAsState()
    var saldoVisible by remember { mutableStateOf(true) }
    var masAcciones by remember { mutableStateOf(false) }
    var dialogoDeposito by remember { mutableStateOf(false) }
    val nombre = usuario?.nombre?.split(" ")?.firstOrNull().orEmpty().ifBlank { "Alex" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Fondo),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFA78BFA), Morado)))
                        .clickable { onNavigate("perfil") },
                    contentAlignment = Alignment.Center,
                ) { Text(nombre.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Hola, $nombre 👋", fontSize = 15.sp, color = Gris)
                    Text("Neobanco", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Tinta)
                }
                Box {
                    IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, "Notificaciones", tint = Tinta) }
                    Box(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp).size(9.dp).background(Color(0xFFEF4444), CircleShape))
                }
                IconButton(onClick = { onNavigate("seguros") }) { Icon(Icons.AutoMirrored.Outlined.HelpOutline, "Ayuda", tint = Tinta) }
            }
            Spacer(Modifier.height(20.dp))
        }

        item {
            TarjetaBoveda(
                saldo = boveda?.saldo ?: 0.0,
                visible = saldoVisible,
                onAlternar = { saldoVisible = !saldoVisible },
                onAnadir = { dialogoDeposito = true },
                onRetirar = { onNavigate("boveda") },
            )
            Spacer(Modifier.height(28.dp))
        }

        item {
            Encabezado("Acciones Rápidas", if (masAcciones) "Ver menos" else "Ver más") { masAcciones = !masAcciones }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Accion("Transferir", Icons.AutoMirrored.Outlined.Send, Morado, Modifier.weight(1f)) { onNavigate("boveda") }
                Accion("Tarjetas", Icons.Outlined.CreditCard, Color(0xFF5B5BD6), Modifier.weight(1f)) { onNavigate("tarjetas") }
                Accion("Metas", Icons.Outlined.TrackChanges, Color(0xFFF26B6B), Modifier.weight(1f)) { onNavigate("metas") }
                Accion("Préstamos", Icons.Outlined.RequestQuote, Color(0xFF1FA67A), Modifier.weight(1f)) { onNavigate("prestamos") }
            }
            if (masAcciones) {
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Accion("Bóveda", Icons.Outlined.Lock, Color(0xFF3B82F6), Modifier.weight(1f)) { onNavigate("boveda") }
                    Accion("Puntos", Icons.Outlined.Stars, Color(0xFFF59E0B), Modifier.weight(1f)) { onNavigate("puntos") }
                    Accion("Seguros", Icons.Outlined.Shield, Color(0xFF0EA5E9), Modifier.weight(1f)) { onNavigate("seguros") }
                    Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(28.dp))
            Encabezado("Movimientos Recientes", "Ver todos") { onNavigate("historial") }
        }

        if (transacciones.isEmpty()) {
            item { Text("Aún no hay movimientos.", color = Gris, modifier = Modifier.padding(vertical = 16.dp)) }
        }
        items(transacciones.take(5), key = { it.id }) { Movimiento(it) }
    }

    if (dialogoDeposito) {
        DialogoMonto("Añadir dinero", "Añadir", onCerrar = { dialogoDeposito = false }) { monto ->
            viewModel.depositarEnBoveda(monto); dialogoDeposito = false
        }
    }
}

@Composable
private fun TarjetaBoveda(saldo: Double, visible: Boolean, onAlternar: () -> Unit, onAnadir: () -> Unit, onRetirar: () -> Unit) {
    val forma = RoundedCornerShape(26.dp)
    Box(
        Modifier.fillMaxWidth().shadow(14.dp, forma, ambientColor = Morado, spotColor = Morado).clip(forma)
            .background(Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))))
    ) {
        CajaFuerte(Modifier.align(Alignment.TopEnd).padding(top = 66.dp, end = 14.dp).size(84.dp))
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text("Bóveda Segura", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Row(Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onAlternar).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (visible) "Ocultar" else "Mostrar", color = Color.White, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (visible) dinero(saldo) else "$ • • • • •", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text("USD", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp))
            }
            Text("Saldo disponible", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            Text("+4.5% Rendimiento anual", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 7.dp))
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonClaro("Añadir dinero", Icons.Outlined.AddCircleOutline, Modifier.weight(1f), onAnadir)
                BotonClaro("Retirar", Icons.Outlined.Download, Modifier.weight(1f), onRetirar)
            }
        }
    }
}

@Composable
private fun CajaFuerte(modifier: Modifier) {
    Canvas(modifier) {
        val c = Color.White.copy(alpha = 0.55f)
        val tenue = Color.White.copy(alpha = 0.12f)
        val w = size.width
        val h = size.height * 0.86f
        drawRoundRect(tenue, size = Size(w, h), cornerRadius = CornerRadius(w * 0.14f))
        drawRoundRect(c, size = Size(w, h), cornerRadius = CornerRadius(w * 0.14f), style = Stroke(w * 0.04f))
        drawRoundRect(c, topLeft = Offset(w * 0.12f, h * 0.12f), size = Size(w * 0.76f, h * 0.76f), cornerRadius = CornerRadius(w * 0.08f), style = Stroke(w * 0.03f))
        val centro = Offset(w * 0.54f, h * 0.5f)
        drawCircle(c, radius = w * 0.2f, center = centro, style = Stroke(w * 0.035f))
        drawCircle(c, radius = w * 0.07f, center = centro, style = Stroke(w * 0.03f))
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val dx = Math.cos(a).toFloat()
            val dy = Math.sin(a).toFloat()
            drawLine(c, centro + Offset(dx * w * 0.08f, dy * w * 0.08f), centro + Offset(dx * w * 0.19f, dy * w * 0.19f), strokeWidth = w * 0.02f)
        }
        drawRoundRect(c, topLeft = Offset(w * 0.03f, h * 0.3f), size = Size(w * 0.07f, h * 0.14f), cornerRadius = CornerRadius(w * 0.03f))
        drawRoundRect(c, topLeft = Offset(w * 0.03f, h * 0.56f), size = Size(w * 0.07f, h * 0.14f), cornerRadius = CornerRadius(w * 0.03f))
        drawRoundRect(c, topLeft = Offset(w * 0.14f, h), size = Size(w * 0.16f, size.height * 0.08f), cornerRadius = CornerRadius(w * 0.03f))
        drawRoundRect(c, topLeft = Offset(w * 0.7f, h), size = Size(w * 0.16f, size.height * 0.08f), cornerRadius = CornerRadius(w * 0.03f))
    }
}

@Composable
private fun BotonClaro(texto: String, icono: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(50.dp), shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Icon(icono, null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun Encabezado(titulo: String, accion: String? = null, onAccion: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Tinta, modifier = Modifier.weight(1f))
        if (accion != null) Text(accion, color = Morado, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAccion).padding(6.dp))
    }
}

@Composable
private fun Accion(texto: String, icono: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.shadow(3.dp, RoundedCornerShape(18.dp)).background(Color.White, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(48.dp).background(color, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(icono, null, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(texto, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Tinta, maxLines = 1)
    }
}

@Composable
fun Movimiento(t: Transaccion) {
    val ingreso = t.tipo == TipoTransaccion.INGRESO
    val d = t.descripcion.lowercase()
    val (icono, color) = when {
        "super" in d || "compra" in d -> Icons.Outlined.ShoppingBasket to Color(0xFF6B7280)
        "bóveda" in d || "boveda" in d -> Icons.Outlined.Lock to Color(0xFF3B82F6)
        "suscrip" in d -> Icons.Outlined.Movie to Color(0xFF8B5CF6)
        ingreso -> Icons.Outlined.Download to Color(0xFF16A34A)
        else -> Icons.Outlined.SwapHoriz to Morado
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).background(color.copy(alpha = 0.12f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(icono, null, tint = color, modifier = Modifier.size(26.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(t.descripcion, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Tinta, maxLines = 1)
            Text(fechaCorta(t), fontSize = 14.sp, color = Gris)
        }
        Text((if (ingreso) "+" else "-") + dinero(t.monto), fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            color = if (ingreso) Color(0xFF16A34A) else Tinta)
    }
}

@Composable
fun DialogoMonto(titulo: String, confirmar: String, onCerrar: () -> Unit, onConfirmar: (Double) -> Unit) {
    var texto by remember { mutableStateOf("") }
    val monto = texto.replace(',', '.').toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(titulo) },
        text = {
            OutlinedTextField(
                value = texto, onValueChange = { texto = it }, label = { Text("Monto (USD)") }, singleLine = true,
                isError = texto.isNotEmpty() && (monto == null || monto <= 0),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        },
        confirmButton = { TextButton(onClick = { monto?.let(onConfirmar) }, enabled = monto != null && monto > 0) { Text(confirmar) } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } },
    )
}
