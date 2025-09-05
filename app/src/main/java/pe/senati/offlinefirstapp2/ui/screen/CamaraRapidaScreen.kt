package pe.senati.offlinefirstapp2.ui.screen

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.senati.offlinefirstapp2.ui.viewmodel.MainViewModel
import pe.senati.offlinefirstapp2.data.entity.TipoFoto
import pe.senati.offlinefirstapp2.ui.activity.CameraActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CamaraRapidaScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    
    var loteSeleccionado by remember { mutableStateOf("") }
    var tipoFotoSeleccionado by remember { mutableStateOf(TipoFoto.FACHADA) }
    var codigoActual by remember { mutableStateOf("") }
    var expandedLote by remember { mutableStateOf(false) }
    var fotosTomadas by remember { mutableStateOf(0) }
    var fotosCompletadas by remember { mutableStateOf<List<String>>(emptyList()) }
    var tomarSiguienteFoto by remember { mutableStateOf(false) }
    
    // Launcher para la cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == -1) { // RESULT_OK
            val photoUri = result.data?.getStringExtra("photo_uri")
            val codigoLote = result.data?.getStringExtra("codigo_lote")
            val tipoFoto = result.data?.getIntExtra("tipo_foto", 1)
            val latitude = result.data?.getDoubleExtra("latitude", 0.0)
            val longitude = result.data?.getDoubleExtra("longitude", 0.0)
            
            if (photoUri != null && codigoLote != null) {
                // Procesar la foto tomada usando el ViewModel
                viewModel.procesarFotoTomada(
                    codigoLote,
                    when (tipoFoto) {
                        1 -> TipoFoto.FACHADA
                        2 -> TipoFoto.PANORAMICA_FACHADA
                        3 -> TipoFoto.PANORAMICA_LOCALIDAD
                        else -> TipoFoto.FACHADA
                    },
                    photoUri,
                    if (latitude != 0.0) latitude else null,
                    if (longitude != 0.0) longitude else null
                )
                
                // Actualizar contador de fotos tomadas
                fotosTomadas++
                fotosCompletadas = fotosCompletadas + listOf("${when (tipoFoto) {
                    1 -> "Fachada"
                    2 -> "Panorámica"
                    3 -> "Panorámica Localidad"
                    else -> "Desconocido"
                }} (${fotosTomadas}/3)")
                
                // Si aún no hemos tomado las 3 fotos, tomar la siguiente INMEDIATAMENTE
                if (fotosTomadas < 3) {
                    // Avanzar al siguiente tipo de foto automáticamente
                    val siguienteTipo = when (fotosTomadas) {
                        1 -> TipoFoto.PANORAMICA_FACHADA
                        2 -> TipoFoto.PANORAMICA_LOCALIDAD
                        else -> TipoFoto.FACHADA
                    }
                    tipoFotoSeleccionado = siguienteTipo
                    
                    // Actualizar código para el siguiente tipo
                    val lote = uiState.lotes.find { it.codigo == loteSeleccionado }
                    if (lote != null) {
                        codigoActual = "${lote.codigoLocalidad} L${lote.numeroConsecutivo}-${when (siguienteTipo) {
                            TipoFoto.FACHADA -> 1
                            TipoFoto.PANORAMICA_FACHADA -> 2
                            TipoFoto.PANORAMICA_LOCALIDAD -> 3
                        }}"
                    }
                    
                    // Activar flag para tomar la siguiente foto
                    tomarSiguienteFoto = true
                    
                } else {
                    // Todas las fotos completadas
                    // Resetear para el siguiente lote
                    fotosTomadas = 0
                    fotosCompletadas = emptyList()
                    tipoFotoSeleccionado = TipoFoto.FACHADA
                    
                    // Avanzar al siguiente lote si existe
                    val loteActual = uiState.lotes.find { it.codigo == loteSeleccionado }
                    if (loteActual != null) {
                        val siguienteLote = uiState.lotes.find { it.numeroConsecutivo == loteActual.numeroConsecutivo + 1 }
                        if (siguienteLote != null) {
                            loteSeleccionado = siguienteLote.codigo
                            codigoActual = "${siguienteLote.codigoLocalidad} L${siguienteLote.numeroConsecutivo}-1"
                        }
                    }
                }
            } else {
                android.util.Log.e("CamaraRapidaScreen", "❌ Datos faltantes: photoUri=$photoUri, codigoLote=$codigoLote")
            }
        } else {
            android.util.Log.w("CamaraRapidaScreen", "⚠️ Resultado no exitoso: ${result.resultCode}")
        }
    }
    
    // LaunchedEffect para tomar siguiente foto automáticamente
    LaunchedEffect(tomarSiguienteFoto) {
        if (tomarSiguienteFoto && fotosTomadas < 3 && loteSeleccionado.isNotBlank()) {
            tomarSiguienteFoto = false // Resetear flag
            
            // Tomar la siguiente foto automáticamente
            val intent = Intent(context, CameraActivity::class.java).apply {
                putExtra("codigo_lote", loteSeleccionado)
                putExtra("tipo_foto", when (tipoFotoSeleccionado) {
                    TipoFoto.FACHADA -> 1
                    TipoFoto.PANORAMICA_FACHADA -> 2
                    TipoFoto.PANORAMICA_LOCALIDAD -> 3
                })
            }
            cameraLauncher.launch(intent)
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título
        Text(
            text = "📸 CAPTURA AUTOMÁTICA",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Progreso de fotos
        if (fotosTomadas > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📊 PROGRESO: $fotosTomadas/3 FOTOS",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    fotosCompletadas.forEach { foto ->
                        Text(
                            text = "✅ $foto",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Selector de Lote
        ExposedDropdownMenuBox(
            expanded = expandedLote,
            onExpandedChange = { expandedLote = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = loteSeleccionado,
                onValueChange = { },
                label = { Text("Seleccionar Lote") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                readOnly = true
            )
            
            ExposedDropdownMenu(
                expanded = expandedLote,
                onDismissRequest = { expandedLote = false },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            ) {
                uiState.lotes.forEach { lote ->
                    DropdownMenuItem(
                        text = { Text("${lote.nombre ?: "Lote ${lote.numeroConsecutivo}"} (${lote.codigo})") },
                                                 onClick = {
                             loteSeleccionado = lote.codigo
                             codigoActual = "${lote.codigoLocalidad} L${lote.numeroConsecutivo}-${when (tipoFotoSeleccionado) {
                                 TipoFoto.FACHADA -> 1
                                 TipoFoto.PANORAMICA_FACHADA -> 2
                                 TipoFoto.PANORAMICA_LOCALIDAD -> 3
                             }}"
                             expandedLote = false
                         }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Código Actual
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CÓDIGO ACTUAL",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = codigoActual.ifEmpty { "Selecciona un lote" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (tipoFotoSeleccionado) {
                        TipoFoto.FACHADA -> "🏠 FACHADA"
                        TipoFoto.PANORAMICA_FACHADA -> "📷 PANORÁMICA"
                        TipoFoto.PANORAMICA_LOCALIDAD -> "🏘️ PANORÁMICA LOCALIDAD"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Botón de Captura
        Button(
            onClick = {
                if (loteSeleccionado.isNotBlank()) {
                    val intent = Intent(context, CameraActivity::class.java).apply {
                        putExtra("codigo_lote", loteSeleccionado)
                        putExtra("tipo_foto", when (tipoFotoSeleccionado) {
                            TipoFoto.FACHADA -> 1
                            TipoFoto.PANORAMICA_FACHADA -> 2
                            TipoFoto.PANORAMICA_LOCALIDAD -> 3
                        })
                    }
                    cameraLauncher.launch(intent)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = loteSeleccionado.isNotBlank()
        ) {
            Text(
                text = if (fotosTomadas == 0) "📸 INICIAR CAPTURA AUTOMÁTICA" else "📸 TOMAR FOTO ${fotosTomadas + 1}/3",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Información
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "💡 INFORMACIÓN",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Selecciona un lote para iniciar captura automática",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Se tomarán 3 fotos seguidas: Fachada, Panorámica, Panorámica Localidad",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Las fotos se guardan automáticamente con coordenadas UTM",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "• Al completar las 3 fotos, avanza al siguiente lote",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
