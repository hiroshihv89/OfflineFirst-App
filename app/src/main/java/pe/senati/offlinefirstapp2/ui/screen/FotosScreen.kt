package pe.senati.offlinefirstapp2.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.drawable.toDrawable
import coil.compose.AsyncImage
import coil.request.ImageRequest
import pe.senati.offlinefirstapp2.ui.viewmodel.MainViewModel
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.entity.TipoFoto
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotosScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Título y botón de sincronización
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📸 Galería de Fotos",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            // Botón de sincronización
            Button(
                onClick = { viewModel.sincronizarFotosPendientes() },
                enabled = !uiState.sincronizando,
                modifier = Modifier.height(40.dp)
            ) {
                if (uiState.sincronizando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sincronizando...")
                } else {
                    Text("🔄 Sincronizar")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Mostrar mensajes de estado
        uiState.mensaje?.let { mensaje ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = mensaje,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        uiState.error?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        if (uiState.fotos.isNotEmpty()) {
            // Grid de fotos
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.fotos) { foto ->
                    FotoCard(foto = foto)
                }
            }
        } else {
            // Mensaje cuando no hay fotos
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📷",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No hay fotos aún",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Toma algunas fotos en la pestaña Cámara",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotoCard(foto: Foto) {
    val context = LocalContext.current
    
    var showVerFoto by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        // Click para abrir foto completa
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { showVerFoto = true }
        ) {
            Column {
                // Imagen en miniatura
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(foto.rutaArchivo)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto ${foto.codigo}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    // Badge del tipo de foto
                    Card(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                        )
                    ) {
                        Text(
                            text = obtenerNombreTipoCorto(foto.tipo),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
                
                // Información de la foto
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = foto.codigo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Coordenadas UTM
                    if (foto.coordenadaUTMNorte != null && foto.coordenadaUTMEste != null) {
                        Text(
                            text = "📍 UTM: ${String.format("%.0f", foto.coordenadaUTMNorte)}N, ${String.format("%.0f", foto.coordenadaUTMEste)}E",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    } else {
                        // Log de depuración visible
                        Text(
                            text = "❌ SIN COORDENADAS - Norte: ${foto.coordenadaUTMNorte}, Este: ${foto.coordenadaUTMEste}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                    }
                    
                    // Hora de captura
                    if (foto.horaCaptura != null) {
                        Text(
                            text = "🕐 ${foto.horaCaptura}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    
                    // Estado de sincronización
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (foto.sincronizado) "✅" else "⏳",
                            fontSize = 12.sp
                        )
                        
                        Text(
                            text = if (foto.sincronizado) "Sincronizado" else "Pendiente",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        
        // Lanzar actividad para ver foto completa
        if (showVerFoto) {
            LaunchedEffect(Unit) {
                val intent = Intent(context, pe.senati.offlinefirstapp2.ui.activity.VerFotoActivity::class.java).apply {
                    putExtra("codigo", foto.codigo)
                    putExtra("codigoLote", foto.codigoLote)
                    putExtra("tipo", foto.tipo.name)
                    putExtra("rutaArchivo", foto.rutaArchivo)
                    putExtra("coordenadaNorte", foto.coordenadaUTMNorte ?: 0.0)
                    putExtra("coordenadaEste", foto.coordenadaUTMEste ?: 0.0)
                    putExtra("horaCaptura", foto.horaCaptura ?: "")
                }
                context.startActivity(intent)
                showVerFoto = false
            }
        }
    }
}

private fun obtenerNombreTipoCorto(tipo: TipoFoto): String {
    return when (tipo) {
        TipoFoto.PANORAMICA_LOCALIDAD -> "Panorámica"
        TipoFoto.FACHADA -> "Fachada"
        TipoFoto.PANORAMICA_FACHADA -> "Pan. Fachada"
    }
}
