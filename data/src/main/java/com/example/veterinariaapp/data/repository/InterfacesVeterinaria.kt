package com.example.veterinariaapp.data.repository

import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto

interface ClienteRepository {
    suspend fun obtenerClientes(): List<Cliente>
}

interface ProductoRepository {
    fun obtenerCatalogo(): List<Producto>
}

interface PedidoRepository {
    suspend fun obtenerPedidos(): List<Pedido>
    suspend fun registrarClienteYConsulta(
        nombreDueño: String,
        nombreMascota: String,
        especie: String,
        motivo: String,
        productoSeleccionado: Producto
    ): Pair<List<Cliente>, List<Pedido>>
}