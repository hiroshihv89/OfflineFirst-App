package pe.senati.offlinefirstapp2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.senati.offlinefirstapp2.ui.viewmodel.MainViewModel
import pe.senati.offlinefirstapp2.data.LocalidadesPeru
import pe.senati.offlinefirstapp2.data.entity.TipoFoto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatosCompactScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showAddLocalidad by remember { mutableStateOf(false) }
    var showLocalidadesList by remember { mutableStateOf(false) }
    var showFotosPorLocalidad by remember { mutableStateOf(false) }
    
    // Mostrar pantallas de listas si están activas
    if (showLocalidadesList) {
        LocalidadesListScreen(
            viewModel = viewModel,
            onBack = { showLocalidadesList = false }
        )
        return
    }
    
    if (showFotosPorLocalidad) {
        FotosPorLocalidadScreen(
            viewModel = viewModel,
            onBackPressed = { showFotosPorLocalidad = false }
        )
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Botón de acción
        Button(
            onClick = { showAddLocalidad = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("➕ Agregar Localidad")
        }
        
        
        
        
        
        // Indicador de sincronización
        if (uiState.sincronizando) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Sincronizando con Firebase...",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        
        // Mostrar mensajes de estado
        uiState.mensaje?.let { mensaje ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "📢 Estado de Sincronización",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = mensaje,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        
        // Mostrar errores
        uiState.error?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "❌ Error",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        
        // Sección Localidades - Click para ver lista
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            onClick = { showLocalidadesList = true }
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏘️ LOCALIDADES",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${uiState.localidades.size} localidades guardadas",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "👆 Toca para ver la lista",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Sección Fotos por Localidad - Click para ver carpetas
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ),
            onClick = { showFotosPorLocalidad = true }
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📁 FOTOS POR LOCALIDAD",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                val fotosSincronizadas = uiState.fotos.count { it.sincronizado }
                val fotosPendientes = uiState.fotos.size - fotosSincronizadas
                
                Text(
                    text = "${uiState.fotos.size} fotos en ${uiState.localidades.size} carpetas",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "✅ $fotosSincronizadas sincronizadas • ⏳ $fotosPendientes pendientes",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "👆 Toca para ver carpetas",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    
    // Diálogo para agregar localidad
    if (showAddLocalidad) {
        AddLocalidadDialog(
            onDismiss = { showAddLocalidad = false },
            onConfirm = { nombre, siglas ->
                viewModel.agregarLocalidad(nombre, siglas, 1) // Tipo 1 = Fachada por defecto
                showAddLocalidad = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLocalidadDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var departamentoSeleccionado by remember { mutableStateOf("") }
    var provinciaSeleccionada by remember { mutableStateOf("") }
    var distritoSeleccionado by remember { mutableStateOf("") }
    var siglasGeneradas by remember { mutableStateOf("") }
    var expandedDepartamento by remember { mutableStateOf(false) }
    var expandedProvincia by remember { mutableStateOf(false) }
    var expandedDistrito by remember { mutableStateOf(false) }
    
    // Obtener datos de localidades de Perú
    val localidadesPeru = pe.senati.offlinefirstapp2.data.LocalidadesPeru
    
    // Filtrar provincias y distritos según selección
    val provincias = if (departamentoSeleccionado.isNotBlank()) {
        localidadesPeru.find { it.nombre == departamentoSeleccionado }?.provincias ?: emptyList()
    } else emptyList()
    
    val distritos = if (provinciaSeleccionada.isNotBlank()) {
        provincias.find { it.nombre == provinciaSeleccionada }?.distritos ?: emptyList()
    } else emptyList()
    
    // Generar siglas automáticamente cuando se selecciona distrito
    LaunchedEffect(distritoSeleccionado) {
        if (distritoSeleccionado.isNotBlank()) {
            siglasGeneradas = distritoSeleccionado.take(3).uppercase()
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Localidad y Crear Lote") },
        text = {
            Column {
                // Selector de Departamento
                ExposedDropdownMenuBox(
                    expanded = expandedDepartamento,
                    onExpandedChange = { expandedDepartamento = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = departamentoSeleccionado,
                        onValueChange = { },
                        label = { Text("Departamento") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        readOnly = true
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedDepartamento,
                        onDismissRequest = { expandedDepartamento = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        localidadesPeru.forEach { departamento ->
                            DropdownMenuItem(
                                text = { Text(departamento.nombre) },
                                onClick = { 
                                    departamentoSeleccionado = departamento.nombre
                                    provinciaSeleccionada = ""
                                    distritoSeleccionado = ""
                                    siglasGeneradas = ""
                                    expandedDepartamento = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Selector de Provincia
                ExposedDropdownMenuBox(
                    expanded = expandedProvincia,
                    onExpandedChange = { expandedProvincia = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = provinciaSeleccionada,
                        onValueChange = { },
                        label = { Text("Provincia") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = departamentoSeleccionado.isNotBlank(),
                        readOnly = true
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedProvincia,
                        onDismissRequest = { expandedProvincia = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        provincias.forEach { provincia ->
                            DropdownMenuItem(
                                text = { Text(provincia.nombre) },
                                onClick = { 
                                    provinciaSeleccionada = provincia.nombre
                                    distritoSeleccionado = ""
                                    siglasGeneradas = ""
                                    expandedProvincia = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Selector de Distrito
                ExposedDropdownMenuBox(
                    expanded = expandedDistrito,
                    onExpandedChange = { expandedDistrito = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = distritoSeleccionado,
                        onValueChange = { },
                        label = { Text("Distrito") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = provinciaSeleccionada.isNotBlank(),
                        readOnly = true
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedDistrito,
                        onDismissRequest = { expandedDistrito = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        distritos.forEach { distrito ->
                            DropdownMenuItem(
                                text = { Text(distrito.nombre) },
                                onClick = { 
                                    distritoSeleccionado = distrito.nombre
                                    expandedDistrito = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Siglas generadas automáticamente
                OutlinedTextField(
                    value = siglasGeneradas,
                    onValueChange = { siglasGeneradas = it.uppercase() },
                    label = { Text("Siglas (automáticas)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = distritoSeleccionado.isNotBlank()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Información sobre el lote automático
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "💡 Información del Lote Automático",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Se creará automáticamente un lote tipo 'Fachada'",
                            fontSize = 12.sp
                        )
                        Text(
                            text = "• El tipo de foto se puede cambiar en la pestaña CÁMARA",
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (distritoSeleccionado.isNotBlank() && siglasGeneradas.isNotBlank()) {
                        val nombreCompleto = "$distritoSeleccionado, $provinciaSeleccionada, $departamentoSeleccionado"
                        onConfirm(nombreCompleto, siglasGeneradas)
                    }
                },
                enabled = distritoSeleccionado.isNotBlank() && siglasGeneradas.isNotBlank()
            ) {
                Text("➕ Agregar Localidad y Crear Lote")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private fun obtenerNombreTipo(tipo: TipoFoto): String {
    return when (tipo) {
        TipoFoto.FACHADA -> "Fachada"
        TipoFoto.PANORAMICA_FACHADA -> "Panorámica"
        TipoFoto.PANORAMICA_LOCALIDAD -> "Panorámica Localidad"
    }
}

private fun obtenerNombreTipoInt(tipo: Int): String {
    return when (tipo) {
        1 -> "Fachada"
        2 -> "Panorámica"
        3 -> "Panorámica Localidad"
        else -> "Desconocido"
    }
}
