package com.example.veterinariaapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.model.ResumenVeterinaria
import com.example.veterinariaapp.ui.viewmodel.ConsultaViewModel
import com.example.veterinariaapp.ui.viewmodel.MainViewModel
import com.example.veterinariaapp.ui.viewmodel.RegistroViewModel
import com.example.veterinariaapp.utils.ValidacionesUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DURACION_FADE_IN_INICIO = 700
private const val DURACION_FADE_IN = 400
private const val DURACION_FADE_OUT = 300

private enum class SeccionVeterinaria(val titulo: String, val icono: ImageVector) {
    PEDIDOS("Pedidos y Resumen", Icons.Default.Pets),
    CLIENTES("Clientes y Mascotas", Icons.Default.People),
    PRODUCTOS("Productos y Servicios", Icons.Default.ShoppingBag),
    REGISTRO("Registrar Atención", Icons.Default.AddCircle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = viewModel(),
    consultaViewModel: ConsultaViewModel = viewModel(),
    registroViewModel: RegistroViewModel = viewModel()
) {
    val resumen by mainViewModel.resumen.observeAsState(ResumenVeterinaria())
    val clientes by mainViewModel.clientes.observeAsState(emptyList())
    val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
    val cargandoPrincipal by mainViewModel.cargando.observeAsState(false)
    val mensajePrincipal by mainViewModel.mensajeProgreso.observeAsState("Cargando datos...")
    val errorPrincipal by mainViewModel.errorMensaje.observeAsState(null)

    val catalogo by consultaViewModel.catalogo.observeAsState(emptyList())
    val productoSeleccionado by consultaViewModel.productoSeleccionado.observeAsState(null)

    val nombreDueño by registroViewModel.nombreDueño.observeAsState("")
    val nombreMascota by registroViewModel.nombreMascota.observeAsState("")
    val especie by registroViewModel.especie.observeAsState("Perro")
    val motivo by registroViewModel.motivo.observeAsState("")
    val registrando by registroViewModel.registrando.observeAsState(false)
    val mensajeRegistro by registroViewModel.mensajeProgreso.observeAsState("Generando resumen y registrando atención...")
    val errorFormulario by registroViewModel.errorFormulario.observeAsState(null)

    val mostrarProgreso = cargandoPrincipal || registrando
    val textoProgreso = if (registrando) mensajeRegistro else mensajePrincipal

    var menuExpandido by remember { mutableStateOf(false) }
    var seccionActual by remember { mutableStateOf(SeccionVeterinaria.PEDIDOS) }
    var contenidoVisible by remember { mutableStateOf(false) }
    var esPrimeraAparicion by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()
    var transicion by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        contenidoVisible = true
    }

    fun navegarA(destino: SeccionVeterinaria) {
        if (destino == seccionActual && contenidoVisible) return
        transicion?.cancel()
        transicion = scope.launch {
            esPrimeraAparicion = false
            contenidoVisible = false
            delay(DURACION_FADE_OUT.toLong())
            seccionActual = destino
            contenidoVisible = true
        }
    }

    Scaffold(
        topBar = {
            BarraSuperiorVeterinaria(
                subtitulo = seccionActual.titulo,
                seccionActual = seccionActual,
                menuExpandido = menuExpandido,
                mostrarProgreso = mostrarProgreso,
                onToggleMenu = { menuExpandido = it },
                onSeleccionarSeccion = { destino ->
                    menuExpandido = false
                    navegarA(destino)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(
                visible = mostrarProgreso,
                enter = fadeIn(animationSpec = tween(250)),
                exit = fadeOut(animationSpec = tween(250)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = textoProgreso,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            AnimatedVisibility(
                visible = contenidoVisible && !mostrarProgreso,
                enter = fadeIn(
                    animationSpec = tween(
                        if (esPrimeraAparicion) DURACION_FADE_IN_INICIO else DURACION_FADE_IN
                    )
                ),
                exit = fadeOut(animationSpec = tween(DURACION_FADE_OUT))
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TituloSeccion("Resumen del Sistema")
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TarjetaResumen(
                                titulo = "CLIENTES REGISTRADOS",
                                valor = "${resumen.totalClientes}",
                                modifier = Modifier.weight(1f)
                            )
                            TarjetaResumen(
                                titulo = "PEDIDOS REALIZADOS",
                                valor = "${resumen.totalPedidos}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        TarjetaResumen(
                            titulo = "ÚLTIMO CLIENTE REGISTRADO",
                            valor = resumen.ultimoCliente,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    errorPrincipal?.let { error ->
                        if (seccionActual != SeccionVeterinaria.REGISTRO) {
                            item {
                                AlertaErrorGlobal(error = error)
                            }
                        }
                    }

                    when (seccionActual) {
                        SeccionVeterinaria.PEDIDOS -> {
                            item { TituloSeccion("Mascotas, Dueños y Consultas (${pedidos.size})") }
                            items(pedidos, key = { it.id }) { pedido ->
                                TarjetaPedido(pedido = pedido)
                            }
                            item {
                                Button(
                                    onClick = { navegarA(SeccionVeterinaria.REGISTRO) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Registrar nueva atención")
                                }
                            }
                        }

                        SeccionVeterinaria.CLIENTES -> {
                            item { TituloSeccion("Clientes y Mascotas (${clientes.size})") }
                            items(clientes, key = { it.id }) { cliente ->
                                TarjetaCliente(cliente = cliente)
                            }
                        }

                        SeccionVeterinaria.PRODUCTOS -> {
                            item { TituloSeccion("Catálogo de Servicios y Productos (${catalogo.size})") }
                            items(catalogo, key = { it.id }) { producto ->
                                TarjetaProducto(
                                    producto = producto,
                                    esSeleccionado = productoSeleccionado?.id == producto.id,
                                    onElegir = {
                                        consultaViewModel.seleccionarProducto(producto)
                                        navegarA(SeccionVeterinaria.REGISTRO)
                                    }
                                )
                            }
                        }

                        SeccionVeterinaria.REGISTRO -> item {
                            FormularioRegistroAtencion(
                                servicioActual = productoSeleccionado ?: consultaViewModel.obtenerProductoActivo(),
                                nombreDueño = nombreDueño,
                                nombreMascota = nombreMascota,
                                especie = especie,
                                motivo = motivo,
                                errorFormulario = errorFormulario,
                                onCambiarCatalogo = { navegarA(SeccionVeterinaria.PRODUCTOS) },
                                onNombreDueñoChange = registroViewModel::onNombreDueñoChange,
                                onNombreMascotaChange = registroViewModel::onNombreMascotaChange,
                                onEspecieChange = registroViewModel::onEspecieChange,
                                onMotivoChange = registroViewModel::onMotivoChange,
                                onRegistrar = {
                                    registroViewModel.registrarAtencion(
                                        productoSeleccionado = productoSeleccionado ?: consultaViewModel.obtenerProductoActivo(),
                                        onExito = { nuevosClientes, nuevosPedidos ->
                                            mainViewModel.actualizarListasDesdeRegistro(
                                                nuevosClientes = nuevosClientes,
                                                nuevosPedidos = nuevosPedidos
                                            )
                                            navegarA(SeccionVeterinaria.PEDIDOS)
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraSuperiorVeterinaria(
    subtitulo: String,
    seccionActual: SeccionVeterinaria,
    menuExpandido: Boolean,
    mostrarProgreso: Boolean,
    onToggleMenu: (Boolean) -> Unit,
    onSeleccionarSeccion: (SeccionVeterinaria) -> Unit
) {
    Column {
        TopAppBar(
            title = {
                Column {
                    Text("Veterinaria - Gestión Clínica", fontWeight = FontWeight.Bold)
                    Text(
                        text = subtitulo,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            actions = {
                Box {
                    IconButton(onClick = { onToggleMenu(true) }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Abrir menú de secciones"
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpandido,
                        onDismissRequest = { onToggleMenu(false) }
                    ) {
                        SeccionVeterinaria.entries.forEach { seccion ->
                            DropdownMenuItem(
                                text = { Text(seccion.titulo) },
                                leadingIcon = {
                                    Icon(seccion.icono, contentDescription = null)
                                },
                                trailingIcon = if (seccion == seccionActual) {
                                    { Icon(Icons.Default.Check, contentDescription = "Sección actual") }
                                } else {
                                    null
                                },
                                onClick = { onSeleccionarSeccion(seccion) }
                            )
                        }
                    }
                }
            }
        )

        AnimatedVisibility(
            visible = mostrarProgreso,
            enter = fadeIn(animationSpec = tween(250)),
            exit = fadeOut(animationSpec = tween(250))
        ) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AlertaErrorGlobal(error: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Text(
            text = error,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun TarjetaPedido(pedido: Pedido) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Mascota: ${pedido.cliente.nombreMascota} (${pedido.cliente.especie})",
                fontWeight = FontWeight.Bold
            )
            Text("Dueño: ${pedido.cliente.nombreDueño}")
            Text("Consulta #${pedido.id}: ${pedido.motivoConsulta}")
            Text(
                text = "Total: ${ValidacionesUtils.formatearClp(pedido.calcularTotal())}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TarjetaCliente(cliente: Cliente) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${cliente.nombreDueño} — Mascota: ${cliente.nombreMascota} (${cliente.especie})",
                fontWeight = FontWeight.Bold
            )
            Text("Teléfono: ${cliente.telefono}")
        }
    }
}

@Composable
private fun TarjetaProducto(
    producto: Producto,
    esSeleccionado: Boolean,
    onElegir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = if (esSeleccionado) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(producto.nombre, fontWeight = FontWeight.Bold)
            Text("Categoría: ${producto.categoria}")
            Text(
                text = "Precio: ${ValidacionesUtils.formatearClp(producto.precio)}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Button(
                onClick = onElegir,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (esSeleccionado) "Seleccionado — Ir a consulta"
                    else "Elegir para consulta"
                )
            }
        }
    }
}

@Composable
private fun FormularioRegistroAtencion(
    servicioActual: Producto?,
    nombreDueño: String,
    nombreMascota: String,
    especie: String,
    motivo: String,
    errorFormulario: String?,
    onCambiarCatalogo: () -> Unit,
    onNombreDueñoChange: (String) -> Unit,
    onNombreMascotaChange: (String) -> Unit,
    onEspecieChange: (String) -> Unit,
    onMotivoChange: (String) -> Unit,
    onRegistrar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Registrar Nuevo Cliente y Consulta", fontWeight = FontWeight.Bold)

            servicioActual?.let { servicio ->
                Text(
                    text = "Servicio/Producto: ${servicio.nombre} (${ValidacionesUtils.formatearClp(servicio.precio)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = onCambiarCatalogo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cambiar producto o servicio del catálogo")
                }
            }

            OutlinedTextField(
                value = nombreDueño,
                onValueChange = onNombreDueñoChange,
                label = { Text("Nombre del dueño") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = nombreMascota,
                onValueChange = onNombreMascotaChange,
                label = { Text("Nombre de la mascota") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = especie,
                    onValueChange = onEspecieChange,
                    label = { Text("Especie") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = motivo,
                    onValueChange = onMotivoChange,
                    label = { Text("Motivo consulta") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            errorFormulario?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = onRegistrar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Registrar Cliente y Pedido")
            }
        }
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun TarjetaResumen(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.labelSmall)
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}