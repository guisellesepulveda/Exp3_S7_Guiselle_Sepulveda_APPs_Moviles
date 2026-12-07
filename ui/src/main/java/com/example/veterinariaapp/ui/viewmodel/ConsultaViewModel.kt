package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.repository.ProductoRepository
import com.example.veterinariaapp.data.repository.VeterinariaRepositoryImpl

class ConsultaViewModel(
    private val productoRepository: ProductoRepository = VeterinariaRepositoryImpl()
) : ViewModel() {

    private val _catalogo = MutableLiveData<List<Producto>>(emptyList())
    val catalogo: LiveData<List<Producto>> = _catalogo

    private val _productoSeleccionado = MutableLiveData<Producto?>(null)
    val productoSeleccionado: LiveData<Producto?> = _productoSeleccionado

    init {
        cargarCatalogo()
    }

    fun cargarCatalogo() {
        val items = productoRepository.obtenerCatalogo()
        _catalogo.value = items
        if (_productoSeleccionado.value == null) {
            _productoSeleccionado.value = items.firstOrNull()
        }
    }

    fun seleccionarProducto(producto: Producto) {
        _productoSeleccionado.value = producto
    }

    fun obtenerProductoActivo(): Producto? {
        return _productoSeleccionado.value ?: _catalogo.value?.firstOrNull()
    }
}