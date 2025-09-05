package pe.senati.offlinefirstapp2.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import pe.senati.offlinefirstapp2.ui.viewmodel.MainViewModel
import androidx.compose.foundation.background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotosPorLocalidadScreen(
    viewModel: MainViewModel,
    onBackPressed: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    
    // Agrupar fotos por localidad
    val fotosPorLocalidad = uiState.fotos.groupBy { foto ->
        uiState.lotes.find { it.codigo == foto.codigoLote }?.codigoLocalidad ?: "Sin Localidad"
    }
    
    var showFotosLocalidad by remember { mutableStateOf<String?>(null) }
    
    // Mostrar fotos de una localidad específica si está seleccionada
    if (showFotosLocalidad != null) {
        FotosDeLocalidadScreen(
            codigoLocalidad = showFotosLocalidad!!,
            viewModel = viewModel,
            onBackPressed = { showFotosLocalidad = null }
        )
        return
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📁 FOTOS POR LOCALIDAD") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (fotosPorLocalidad.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(32.dp))
                        Text(
                            text = "📸 No hay fotos capturadas",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Las fotos aparecerán aquí después de capturarlas",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(fotosPorLocalidad.toList()) { (localidadCodigo, fotos) ->
                    val localidad = uiState.localidades.find { it.codigo == localidadCodigo }
                    val nombreLocalidad = if (localidadCodigo == "Sin Localidad") {
                        "Sin Localidad Asignada"
                    } else {
                        localidad?.nombre ?: localidadCodigo
                    }
                
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Default.List,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = nombreLocalidad,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Código: $localidadCodigo",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${fotos.size} fotos",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Mostrar resumen de tipos de fotos
                            val fachadas = fotos.count { it.tipo.name.contains("FACHADA") && !it.tipo.name.contains("PANORAMICA") }
                            val panoramicas = fotos.count { it.tipo.name.contains("PANORAMICA_FACHADA") }
                            val panoramicasLocalidad = fotos.count { it.tipo.name.contains("PANORAMICA_LOCALIDAD") }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                if (fachadas > 0) {
                                    Text(
                                        text = "🏠 $fachadas",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                if (panoramicas > 0) {
                                    Text(
                                        text = "📷 $panoramicas",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                if (panoramicasLocalidad > 0) {
                                    Text(
                                        text = "🏘️ $panoramicasLocalidad",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Button(
                                onClick = {
                                    showFotosLocalidad = localidadCodigo
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Text(
                                    text = "📂 ABRIR CARPETA",
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotosDeLocalidadScreen(
    codigoLocalidad: String,
    viewModel: MainViewModel,
    onBackPressed: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Obtener la localidad
    val localidad = uiState.localidades.find { it.codigo == codigoLocalidad }
    val nombreLocalidad = localidad?.nombre ?: codigoLocalidad
    
    // Obtener las fotos de esta localidad
    val fotosDeLocalidad = uiState.fotos.filter { foto ->
        uiState.lotes.find { it.codigo == foto.codigoLote }?.codigoLocalidad == codigoLocalidad
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📁 $nombreLocalidad") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (fotosDeLocalidad.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No hay fotos en esta localidad",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Las fotos aparecerán aquí después de capturarlas",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(fotosDeLocalidad.sortedBy { it.codigo }) { foto ->
                    val lote = uiState.lotes.find { it.codigo == foto.codigoLote }
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        onClick = {
                            // Abrir la foto en pantalla completa
                            val intent = Intent(context, pe.senati.offlinefirstapp2.ui.activity.VerFotoActivity::class.java).apply {
                                putExtra("foto_codigo", foto.codigo)
                                putExtra("foto_uri", foto.rutaArchivo)
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Thumbnail de la foto
                            AsyncImage(
                                model = java.io.File(foto.rutaArchivo),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            // Información de la foto
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = foto.codigo,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when (foto.tipo) {
                                        pe.senati.offlinefirstapp2.data.entity.TipoFoto.FACHADA -> "🏠 Fachada"
                                        pe.senati.offlinefirstapp2.data.entity.TipoFoto.PANORAMICA_FACHADA -> "📷 Panorámica"
                                        pe.senati.offlinefirstapp2.data.entity.TipoFoto.PANORAMICA_LOCALIDAD -> "🏘️ Panorámica Localidad"
                                    },
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Lote: ${lote?.nombre ?: lote?.codigo ?: "Desconocido"}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (foto.coordenadaUTMNorte != null && foto.coordenadaUTMEste != null) {
                                    Text(
                                        text = "UTM: ${foto.coordenadaUTMNorte}, ${foto.coordenadaUTMEste}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            
                            // Icono para indicar que es clickeable
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = "Ver foto",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}