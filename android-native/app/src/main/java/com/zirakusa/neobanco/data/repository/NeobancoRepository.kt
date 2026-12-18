package com.zirakusa.neobanco.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.zirakusa.neobanco.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NeobancoRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "neobanco-db-v1",
        Context.MODE_PRIVATE
    )
    private val gson = gsonConFechas()

    // StateFlows para observar cambios
    private val _usuarioState = MutableStateFlow<Usuario?>(null)
    val usuarioState: StateFlow<Usuario?> = _usuarioState

    private val _tarjetasState = MutableStateFlow<List<Tarjeta>>(emptyList())
    val tarjetasState: StateFlow<List<Tarjeta>> = _tarjetasState

    private val _transaccionesState = MutableStateFlow<List<Transaccion>>(emptyList())
    val transaccionesState: StateFlow<List<Transaccion>> = _transaccionesState

    private val _bovedaState = MutableStateFlow<Boveda?>(null)
    val bovedaState: StateFlow<Boveda?> = _bovedaState

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        _usuarioState.value = getUsuario() ?: crearUsuarioDefault()
        _tarjetasState.value = getTarjetas()
        if (!prefs.contains("transacciones")) sembrarMovimientosDeEjemplo()
        _transaccionesState.value = getTransacciones()
        _bovedaState.value = getBoveda() ?: Boveda()
    }

    // Usuario
    fun getUsuario(): Usuario? {
        val json = prefs.getString("usuario", null) ?: return null
        return gson.fromJson(json, Usuario::class.java)
    }

    fun guardarUsuario(usuario: Usuario) {
        prefs.edit().putString("usuario", gson.toJson(usuario)).apply()
        _usuarioState.value = usuario
    }

    // Versión de prueba: la primera vez se ven movimientos como en una cuenta real.
    private fun sembrarMovimientosDeEjemplo() {
        val hoy = java.time.LocalDate.now()
        val ejemplo = listOf(
            Transaccion(tipo = TipoTransaccion.EGRESO, monto = 45.20, descripcion = "Supermercado", fecha = hoy.atTime(14, 20)),
            Transaccion(tipo = TipoTransaccion.INGRESO, monto = 150.0, descripcion = "Transferencia Recibida", fecha = hoy.minusDays(1).atTime(10, 5)),
            Transaccion(tipo = TipoTransaccion.EGRESO, monto = 11.99, descripcion = "Suscripción Digital", fecha = hoy.minusDays(6).atTime(9, 0)),
            Transaccion(tipo = TipoTransaccion.INGRESO, monto = 500.0, descripcion = "Bóveda Segura - Depósito", fecha = hoy.minusDays(8).atTime(18, 30)),
        )
        prefs.edit().putString("transacciones", gson.toJson(ejemplo)).apply()
    }

    private fun crearUsuarioDefault(): Usuario {
        val usuario = Usuario(nombre = "Alex", email = "alex@neobanco.local")
        guardarUsuario(usuario)
        return usuario
    }

    // Tarjetas
    fun getTarjetas(): List<Tarjeta> {
        val json = prefs.getString("tarjetas", "[]") ?: "[]"
        val array = gson.fromJson(json, Array<Tarjeta>::class.java)
        return array.toList()
    }

    fun agregarTarjeta(tarjeta: Tarjeta) {
        val tarjetas = getTarjetas().toMutableList()
        tarjetas.add(tarjeta)
        prefs.edit().putString("tarjetas", gson.toJson(tarjetas)).apply()
        _tarjetasState.value = tarjetas
    }

    fun actualizarTarjeta(tarjeta: Tarjeta) {
        val tarjetas = getTarjetas().toMutableList()
        val index = tarjetas.indexOfFirst { it.id == tarjeta.id }
        if (index >= 0) {
            tarjetas[index] = tarjeta
            prefs.edit().putString("tarjetas", gson.toJson(tarjetas)).apply()
            _tarjetasState.value = tarjetas
        }
    }

    // Transacciones
    fun getTransacciones(): List<Transaccion> {
        val json = prefs.getString("transacciones", "[]") ?: "[]"
        val array = gson.fromJson(json, Array<Transaccion>::class.java)
        return array.toList()
    }

    fun registrarTransaccion(transaccion: Transaccion) {
        val transacciones = getTransacciones().toMutableList()
        transacciones.add(0, transaccion) // Agregar al inicio (más reciente)
        prefs.edit().putString("transacciones", gson.toJson(transacciones)).apply()
        _transaccionesState.value = transacciones
    }

    // Bóveda
    fun getBoveda(): Boveda? {
        val json = prefs.getString("boveda", null) ?: return null
        return gson.fromJson(json, Boveda::class.java)
    }

    fun actualizarBoveda(boveda: Boveda) {
        prefs.edit().putString("boveda", gson.toJson(boveda)).apply()
        _bovedaState.value = boveda
    }

    // Lógica de negocio
    fun transferirDeBoveda(tarjetaId: String, monto: Double): Boolean {
        val boveda = getBoveda() ?: return false
        if (boveda.saldo < monto) return false

        // Restar de bóveda
        val nuevaBoveda = boveda.copy(saldo = boveda.saldo - monto)
        actualizarBoveda(nuevaBoveda)

        // Sumar a tarjeta
        val tarjetas = getTarjetas()
        val tarjeta = tarjetas.find { it.id == tarjetaId } ?: return false
        val nuevaTarjeta = tarjeta.copy(saldo = tarjeta.saldo + monto)
        actualizarTarjeta(nuevaTarjeta)

        // Registrar transacción
        registrarTransaccion(
            Transaccion(
                tipo = TipoTransaccion.TRANSFERENCIA,
                monto = monto,
                descripcion = "Transferencia a ${tarjeta.tipo}",
                tarjetaId = tarjetaId,
                saldoResultante = nuevaTarjeta.saldo
            )
        )

        return true
    }

    fun limpiarDatos() {
        prefs.edit().clear().apply()
        cargarDatos()
    }
}
