package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.repository.PedidoRepository
import com.example.veterinariaapp.data.repository.VeterinariaRepositoryImpl
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val pedidoRepository: PedidoRepository = VeterinariaRepositoryImpl()
) : ViewModel() {

    private val _nombreDueño = MutableLiveData("")
    val nombreDueño: LiveData<String> = _nombreDueño

    private val _nombreMascota = MutableLiveData("")
    val nombreMascota: LiveData<String> = _nombreMascota

    private val _especie = MutableLiveData("Perro")
    val especie: LiveData<String> = _especie

    private val _motivo = MutableLiveData("")
    val motivo: LiveData<String> = _motivo

    private val _registrando = MutableLiveData(false)
    val registrando: LiveData<Boolean> = _registrando

    private val _mensajeProgreso = MutableLiveData("Generando resumen y registrando atención...")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _errorFormulario = MutableLiveData<String?>(null)
    val errorFormulario: LiveData<String?> = _errorFormulario

    fun onNombreDueñoChange(valor: String) {
        _nombreDueño.value = valor
        if (_errorFormulario.value != null) _errorFormulario.value = null
    }

    fun onNombreMascotaChange(valor: String) {
        _nombreMascota.value = valor
        if (_errorFormulario.value != null) _errorFormulario.value = null
    }

    fun onEspecieChange(valor: String) {
        _especie.value = valor
    }

    fun onMotivoChange(valor: String) {
        _motivo.value = valor
    }

    fun registrarAtencion(
        productoSeleccionado: Producto?,
        onExito: (List<Cliente>, List<Pedido>) -> Unit
    ) {
        val servicio = productoSeleccionado ?: Producto(
            id = 1,
            nombre = "Consulta General",
            categoria = "Consulta",
            precio = 18000
        )

        viewModelScope.launch {
            _registrando.value = true
            _mensajeProgreso.value = "Generando resumen y registrando atención..."
            try {
                val (nuevosClientes, nuevosPedidos) = pedidoRepository.registrarClienteYConsulta(
                    nombreDueño = _nombreDueño.value.orEmpty(),
                    nombreMascota = _nombreMascota.value.orEmpty(),
                    especie = _especie.value.orEmpty(),
                    motivo = _motivo.value.orEmpty(),
                    productoSeleccionado = servicio
                )
                _errorFormulario.value = null
                limpiarFormulario()
                onExito(nuevosClientes, nuevosPedidos)
            } catch (e: IllegalArgumentException) {
                _errorFormulario.value = e.message
            } catch (e: Exception) {
                _errorFormulario.value = "No se pudo registrar la atención: ${e.message}"
            } finally {
                _registrando.value = false
            }
        }
    }

    fun limpiarFormulario() {
        _nombreDueño.value = ""
        _nombreMascota.value = ""
        _especie.value = "Perro"
        _motivo.value = ""
    }
}