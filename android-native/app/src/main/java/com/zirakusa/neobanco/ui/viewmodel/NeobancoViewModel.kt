package com.zirakusa.neobanco.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.zirakusa.neobanco.data.model.*
import com.zirakusa.neobanco.data.repository.NeobancoRepository
import kotlinx.coroutines.flow.StateFlow

class NeobancoViewModel(private val repository: NeobancoRepository) : ViewModel() {

    // Estado observables
    val usuario: StateFlow<Usuario?> = repository.usuarioState
    val tarjetas: StateFlow<List<Tarjeta>> = repository.tarjetasState
    val transacciones: StateFlow<List<Transaccion>> = repository.transaccionesState
    val boveda: StateFlow<Boveda?> = repository.bovedaState

    // Pantalla actual
    private var pantallaActual = "dashboard"

    // Dashboard
    fun getSaldoTotal(): Double {
        val bovedaSaldo = boveda.value?.saldo ?: 0.0
        val tarjetasSaldo = tarjetas.value.sumOf { it.saldo }
        return bovedaSaldo + tarjetasSaldo
    }

    fun getMovimientosRecientes(): List<Transaccion> {
        return transacciones.value.take(5)
    }

    // Tarjetas
    fun crearTarjeta(tipo: TipoTarjeta, titular: String): Tarjeta {
        val numero = generarNumeroTarjeta()
        val tarjeta = Tarjeta(
            numero = numero,
            tipo = tipo,
            titular = titular,
            fechaVencimiento = generarFechaVencimiento(),
            saldo = 0.0,
            limite = when (tipo) {
                TipoTarjeta.DEBITO -> 50000.0
                TipoTarjeta.CREDITO -> 10000.0
                TipoTarjeta.VIRTUAL -> 1000.0
            }
        )
        repository.agregarTarjeta(tarjeta)
        return tarjeta
    }

    fun congelarTarjeta(tarjetaId: String) {
        val tarjeta = tarjetas.value.find { it.id == tarjetaId } ?: return
        repository.actualizarTarjeta(tarjeta.copy(congelada = !tarjeta.congelada))
    }

    // Bóveda
    fun transferirDeBoveda(tarjetaId: String, monto: Double): Boolean {
        return repository.transferirDeBoveda(tarjetaId, monto)
    }

    fun depositarEnBoveda(monto: Double) {
        val boveda = repository.getBoveda() ?: return
        val nuevaBoveda = boveda.copy(saldo = boveda.saldo + monto)
        repository.actualizarBoveda(nuevaBoveda)

        repository.registrarTransaccion(
            Transaccion(
                tipo = TipoTransaccion.INGRESO,
                monto = monto,
                descripcion = "Depósito en Bóveda",
                saldoResultante = nuevaBoveda.saldo
            )
        )
    }

    // Metas (simuladas por ahora)
    fun crearMeta(nombre: String, objetivo: Double): Meta {
        return Meta(nombre = nombre, montoObjetivo = objetivo)
    }

    fun agregarAMeta(metaId: String, monto: Double): Boolean {
        // TODO: Implementar lógica de metas
        return true
    }

    // Puntos de Lealtad
    fun sumarPuntos(cantidad: Int) {
        val usuario = repository.getUsuario() ?: return
        val nuevoUsuario = usuario.copy(puntosLealtad = usuario.puntosLealtad + cantidad)
        repository.guardarUsuario(nuevoUsuario)
    }

    fun canjearPuntos(cantidad: Int, beneficio: String): Boolean {
        val usuario = repository.getUsuario() ?: return false
        if (usuario.puntosLealtad < cantidad) return false

        val nuevoUsuario = usuario.copy(puntosLealtad = usuario.puntosLealtad - cantidad)
        repository.guardarUsuario(nuevoUsuario)

        // Según beneficio, aplicar lógica
        when (beneficio) {
            "dinero" -> depositarEnBoveda((cantidad * 0.5))
            "descuento_interes" -> {} // Aplicar descuento
            else -> {}
        }

        return true
    }

    // Préstamos (simulados)
    fun solicitarPrestamo(monto: Double): Prestamo? {
        val usuario = repository.getUsuario() ?: return null
        val tasaInteres = usuario.suscripcion.tasa

        if (monto > usuario.suscripcion.limite) return null

        val prestamo = Prestamo(
            monto = monto,
            tasa = tasaInteres,
            plazo = 12 // 12 meses por defecto
        )

        // Desembolsar a bóveda
        depositarEnBoveda(monto)

        return prestamo
    }

    // Utilities
    private fun generarNumeroTarjeta(): String {
        return "****" + (1000..9999).random().toString()
    }

    private fun generarFechaVencimiento(): String {
        val mes = (1..12).random()
        val anio = 2026
        return String.format("%02d/%02d", mes, anio % 100)
    }

    fun limpiarDatos() {
        repository.limpiarDatos()
    }
}
