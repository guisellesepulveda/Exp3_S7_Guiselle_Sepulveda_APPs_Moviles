package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.ResumenVeterinaria
import com.example.veterinariaapp.data.repository.ClienteRepository
import com.example.veterinariaapp.data.repository.PedidoRepository
import com.example.veterinariaapp.data.repository.VeterinariaRepositoryImpl
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(
    private val clienteRepository: ClienteRepository = VeterinariaRepositoryImpl(),
    private val pedidoRepository: PedidoRepository = VeterinariaRepositoryImpl()
) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _resumen = MutableLiveData(ResumenVeterinaria())
    val resumen: LiveData<ResumenVeterinaria> = _resumen

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeProgreso = MutableLiveData("Cargando datos...")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _errorMensaje = MutableLiveData<String?>(null)
    val errorMensaje: LiveData<String?> = _errorMensaje

    init {
        cargarDatosIniciales()
    }

    fun cargarDatosIniciales() {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeProgreso.value = "Cargando datos de la veterinaria..."
            try {
                val listaClientes = clienteRepository.obtenerClientes()
                val listaPedidos = pedidoRepository.obtenerPedidos()

                _mensajeProgreso.value = "Generando resumen..."
                delay(350)

                actualizarEstadoListas(listaClientes, listaPedidos)
                _errorMensaje.value = null
            } catch (e: Exception) {
                _errorMensaje.value = "Error al cargar datos: ${e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun actualizarListasDesdeRegistro(
        nuevosClientes: List<Cliente>,
        nuevosPedidos: List<Pedido>
    ) {
        actualizarEstadoListas(nuevosClientes, nuevosPedidos)
        _errorMensaje.value = null
    }

    fun limpiarError() {
        _errorMensaje.value = null
    }

    private fun actualizarEstadoListas(
        listaClientes: List<Cliente>,
        listaPedidos: List<Pedido>
    ) {
        _clientes.value = listaClientes
        _pedidos.value = listaPedidos
        _resumen.value = ResumenVeterinaria(
            totalClientes = listaClientes.size,
            totalPedidos = listaPedidos.size,
            ultimoCliente = listaClientes.lastOrNull()?.nombreDueño ?: "Sin registros"
        )
    }
}