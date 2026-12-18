package com.zirakusa.neobanco.data.model

import java.time.LocalDateTime
import java.util.UUID

// Usuario
data class Usuario(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val suscripcion: Suscripcion = Suscripcion.BRONCE,
    val puntosLealtad: Int = 0,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

// Tarjetas
enum class TipoTarjeta {
    DEBITO, CREDITO, VIRTUAL
}

data class Tarjeta(
    val id: String = UUID.randomUUID().toString(),
    val numero: String = "",
    val tipo: TipoTarjeta = TipoTarjeta.DEBITO,
    val titular: String = "",
    val fechaVencimiento: String = "",
    val saldo: Double = 0.0,
    val limite: Double = 0.0,
    val congelada: Boolean = false,
    val cashback: Double = 0.0,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

// Bóveda/Caja Fuerte
data class Boveda(
    val id: String = UUID.randomUUID().toString(),
    val saldo: Double = 10000.0,
    val nombre: String = "Bóveda Segura"
)

// Transacciones
enum class TipoTransaccion {
    INGRESO, EGRESO, TRANSFERENCIA, PAGO_TARJETA
}

data class Transaccion(
    val id: String = UUID.randomUUID().toString(),
    val tipo: TipoTransaccion = TipoTransaccion.EGRESO,
    val monto: Double = 0.0,
    val descripcion: String = "",
    val tarjetaId: String = "",
    val fecha: LocalDateTime = LocalDateTime.now(),
    val saldoResultante: Double = 0.0
)

// Metas de Ahorro
data class Meta(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String = "",
    val montoObjetivo: Double = 0.0,
    val montoActual: Double = 0.0,
    val descripcion: String = "",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

// Suscripciones y Préstamos
enum class Suscripcion(val tasa: Double, val limite: Double) {
    BRONCE(0.15, 1000.0),
    PLATA(0.12, 5000.0),
    ORO(0.08, 10000.0),
    PLATINO(0.05, 50000.0)
}

data class Prestamo(
    val id: String = UUID.randomUUID().toString(),
    val monto: Double = 0.0,
    val tasa: Double = 0.0,
    val plazo: Int = 0, // en meses
    val estado: String = "activo",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

// Misiones/Puntos de Fidelidad
data class Mision(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String = "",
    val descripcion: String = "",
    val puntosRecompensa: Int = 0,
    val completada: Boolean = false
)

// Seguros
data class Seguro(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String = "",
    val descripcion: String = "",
    val prima: Double = 0.0,
    val activo: Boolean = false
)
