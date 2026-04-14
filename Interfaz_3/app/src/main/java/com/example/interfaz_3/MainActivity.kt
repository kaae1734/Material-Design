package com.example.interfaz_3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

enum class EstadoTarea {
    ESPERA, PROCESO, FINALIZADO
}

// 1. ACTUALIZACIÓN DEL MODELO: Se agregan descripción y fechas
data class Tarea(
    val id: String = UUID.randomUUID().toString(),
    val titulo: String,
    val descripcion: String = "",
    val fechaInicio: Long? = null, // Long para guardar la fecha en milisegundos
    val fechaFin: Long? = null,
    val estado: EstadoTarea = EstadoTarea.ESPERA,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val categoria: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var mostrarSplash by remember { mutableStateOf(true) }

                    if (mostrarSplash) {
                        SplashScreen(onSplashTerminado = { mostrarSplash = false })
                    } else {
                        TaskScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onSplashTerminado: () -> Unit) {
    var iniciarAnimacion by remember { mutableStateOf(false) }

    val scaleAnim by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0.5f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "escala_logo"
    )

    val alphaAnim by animateFloatAsState(
        targetValue = if (iniciarAnimacion) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "transparencia_logo"
    )

    LaunchedEffect(key1 = true) {
        iniciarAnimacion = true
        delay(2000)
        onSplashTerminado()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scaleAnim)
                    .alpha(alphaAnim)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.TaskAlt, contentDescription = "Logo", modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "TaskMaster",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.alpha(alphaAnim)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen() {
    val taskList = remember { mutableStateListOf<Tarea>() }
    var mostrarDialogo by remember { mutableStateOf(false) } // Controla si se muestra el formulario

    var nivelUsuario by remember { mutableIntStateOf(1) }
    var xpActual by remember { mutableFloatStateOf(0f) }

    val xpAnimada by animateFloatAsState(
        targetValue = xpActual,
        animationSpec = tween(durationMillis = 800),
        label = "AnimacionXP"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Tareas", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary) },
                actions = {
                    IconButton(onClick = { /* Menú */ }) { Icon(Icons.Filled.MoreVert, contentDescription = "Menú") }
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("K", color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        // 2. CAMBIO UI: Pasamos de una barra inferior a un Botón Flotante
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Tarea")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Panel de Nivel
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = "Nivel", tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Nivel $nivelUsuario", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                        Text("${(xpActual * 100).toInt()}% XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { xpAnimada },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.2f),
                    )
                }
            }

            // Lista de Tareas
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(taskList, key = { it.id }) { tarea ->
                    TaskCard(
                        tarea = tarea,
                        onChangeEstado = { nuevoEstado ->
                            val index = taskList.indexOf(tarea)
                            if (index != -1) {
                                if (tarea.estado != EstadoTarea.FINALIZADO && nuevoEstado == EstadoTarea.FINALIZADO) {
                                    xpActual += 0.25f
                                    if (xpActual >= 1f) {
                                        nivelUsuario++
                                        xpActual -= 1f
                                    }
                                }
                                taskList[index] = tarea.copy(estado = nuevoEstado)
                            }
                        },
                        onDelete = { taskList.remove(tarea) }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) } // Espacio extra para que el FAB no tape la última tarea
            }
        }

        // 3. DIÁLOGO: Se muestra cuando se presiona el botón flotante
        if (mostrarDialogo) {
            DialogoNuevaTarea(
                onDismiss = { mostrarDialogo = false },
                onSave = { titulo, descripcion, fechaInicio, fechaFin ->
                    val cat = if (titulo.contains("trabajo", ignoreCase = true)) "TRABAJO" else "PERSONAL"
                    taskList.add(
                        Tarea(
                            titulo = titulo,
                            descripcion = descripcion,
                            fechaInicio = fechaInicio,
                            fechaFin = fechaFin,
                            categoria = cat
                        )
                    )
                    mostrarDialogo = false
                }
            )
        }
    }
}

// --- FORMULARIO PARA CREAR TAREA ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoNuevaTarea(
    onDismiss: () -> Unit,
    onSave: (String, String, Long?, Long?) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf<Long?>(null) }
    var fechaFin by remember { mutableStateOf<Long?>(null) }

    // Controladores para mostrar los selectores de fecha
    var mostrarPickerInicio by remember { mutableStateOf(false) }
    var mostrarPickerFin by remember { mutableStateOf(false) }

    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Tarea", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción (Opcional)") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Botón Fecha Inicio
                OutlinedButton(
                    onClick = { mostrarPickerInicio = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (fechaInicio != null) "Inicio: ${dateFormatter.format(Date(fechaInicio!!))}" else "Añadir Fecha de Inicio")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Botón Fecha Fin
                OutlinedButton(
                    onClick = { mostrarPickerFin = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (fechaFin != null) "Fin: ${dateFormatter.format(Date(fechaFin!!))}" else "Añadir Fecha de Fin")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(titulo.trim(), descripcion.trim(), fechaInicio, fechaFin) },
                enabled = titulo.isNotBlank() // Solo permite guardar si hay título
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )

    // Selectores de Fecha de Material 3
    if (mostrarPickerInicio) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarPickerInicio = false },
            confirmButton = {
                TextButton(onClick = {
                    fechaInicio = datePickerState.selectedDateMillis
                    mostrarPickerInicio = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarPickerInicio = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (mostrarPickerFin) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarPickerFin = false },
            confirmButton = {
                TextButton(onClick = {
                    fechaFin = datePickerState.selectedDateMillis
                    mostrarPickerFin = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarPickerFin = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

// --- TARJETA DE LA TAREA ACTUALIZADA ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(tarea: Tarea, onChangeEstado: (EstadoTarea) -> Unit, onDelete: () -> Unit) {
    val (icono, colorEstado) = when (tarea.estado) {
        EstadoTarea.ESPERA -> Pair(Icons.Filled.Schedule, MaterialTheme.colorScheme.outline)
        EstadoTarea.PROCESO -> Pair(Icons.Filled.Sync, MaterialTheme.colorScheme.primary)
        EstadoTarea.FINALIZADO -> Pair(Icons.Filled.CheckCircle, MaterialTheme.colorScheme.tertiary)
    }

    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Icon(imageVector = icono, contentDescription = "Estado", tint = colorEstado, modifier = Modifier.size(28.dp).padding(top = 4.dp))
                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    if (tarea.categoria != null) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.padding(bottom = 4.dp)) {
                            Text(text = tarea.categoria, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text(
                        text = tarea.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (tarea.estado == EstadoTarea.FINALIZADO) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = if (tarea.estado == EstadoTarea.FINALIZADO) TextDecoration.LineThrough else null
                    )

                    // Muestra la descripción si no está vacía
                    if (tarea.descripcion.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tarea.descripcion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Muestra las fechas si fueron seleccionadas
                    if (tarea.fechaInicio != null || tarea.fechaFin != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            val inicioStr = tarea.fechaInicio?.let { dateFormatter.format(Date(it)) } ?: "..."
                            val finStr = tarea.fechaFin?.let { dateFormatter.format(Date(it)) } ?: "..."
                            Text(
                                text = "$inicioStr  →  $finStr",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                IconButton(onClick = { onDelete() }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = tarea.estado == EstadoTarea.ESPERA, onClick = { onChangeEstado(EstadoTarea.ESPERA) }, label = { Text("Espera") })
                FilterChip(selected = tarea.estado == EstadoTarea.PROCESO, onClick = { onChangeEstado(EstadoTarea.PROCESO) }, label = { Text("Proceso") })
                FilterChip(selected = tarea.estado == EstadoTarea.FINALIZADO, onClick = { onChangeEstado(EstadoTarea.FINALIZADO) }, label = { Text("Finalizado") })
            }
        }
    }
}