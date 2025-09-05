package pe.senati.offlinefirstapp2.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.entity.TipoFoto
import pe.senati.offlinefirstapp2.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class VerFotoActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Obtener datos de la foto desde el intent
        val fotoCodigo = intent.getStringExtra("foto_codigo") ?: ""
        val fotoUri = intent.getStringExtra("foto_uri") ?: ""
        
        Log.d("VerFotoActivity", "Código: $fotoCodigo, URI: $fotoUri")
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VerFotoScreen(
                        fotoCodigo = fotoCodigo,
                        fotoUri = fotoUri,
                        onBackPressed = { finish() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerFotoScreen(
    fotoCodigo: String,
    fotoUri: String,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    var foto: Foto? by remember { mutableStateOf(null) }
    var lote: pe.senati.offlinefirstapp2.data.entity.Lote? by remember { mutableStateOf(null) }
    var localidad: pe.senati.offlinefirstapp2.data.entity.Localidad? by remember { mutableStateOf(null) }
    
    // Cargar datos de la foto desde la base de datos
    LaunchedEffect(fotoCodigo) {
        if (fotoCodigo.isNotBlank()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    Log.d("VerFotoActivity", "=== CARGANDO DATOS DE FOTO ===")
                    Log.d("VerFotoActivity", "Código de foto: $fotoCodigo")
                    
                    val database = AppDatabase.getDatabase(context)
                    val fotoFromDb = database.fotoDao().obtenerPorCodigo(fotoCodigo)
                    
                    Log.d("VerFotoActivity", "Foto encontrada en BD: ${fotoFromDb?.codigo}")
                    Log.d("VerFotoActivity", "Coordenadas UTM en BD: Norte=${fotoFromDb?.coordenadaUTMNorte}, Este=${fotoFromDb?.coordenadaUTMEste}")
                    
                    val loteFromDb = fotoFromDb?.let { foto -> database.loteDao().obtenerPorCodigo(foto.codigoLote) }
                    val localidadFromDb = loteFromDb?.let { lote -> database.localidadDao().obtenerPorCodigo(lote.codigoLocalidad) }
                    
                    foto = fotoFromDb
                    lote = loteFromDb
                    localidad = localidadFromDb
                    
                    Log.d("VerFotoActivity", "✅ Datos cargados exitosamente:")
                    Log.d("VerFotoActivity", "  - Foto: ${fotoFromDb?.codigo}")
                    Log.d("VerFotoActivity", "  - Lote: ${loteFromDb?.codigo}")
                    Log.d("VerFotoActivity", "  - Localidad: ${localidadFromDb?.nombre}")
                    Log.d("VerFotoActivity", "  - UTM Norte: ${fotoFromDb?.coordenadaUTMNorte}")
                    Log.d("VerFotoActivity", "  - UTM Este: ${fotoFromDb?.coordenadaUTMEste}")
                } catch (e: Exception) {
                    Log.e("VerFotoActivity", "❌ Error al cargar datos: ${e.message}", e)
                }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Foto: $fotoCodigo") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            try {
                                // Compartir foto
                                val uri = Uri.parse(fotoUri)
                                val shareIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    type = "image/*"
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Compartir foto"))
                            } catch (e: Exception) {
                                Log.e("VerFotoActivity", "Error al compartir: ${e.message}")
                            }
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Imagen de fondo en pantalla completa
            val uri = Uri.parse(fotoUri)
            if (uri.scheme != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(uri)
                        .build(),
                    contentDescription = "Foto: $fotoCodigo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                // Placeholder si la URI no es válida
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📷\nNo se pudo cargar la imagen",
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            // Metadatos superpuestos en la parte inferior
            MetadatosOverlay(
                foto = foto,
                lote = lote,
                localidad = localidad,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
            
            // Badge del tipo de foto en la parte superior izquierda
            TipoFotoBadge(
                tipo = foto?.tipo,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun MetadatosOverlay(
    foto: Foto?,
    lote: pe.senati.offlinefirstapp2.data.entity.Lote?,
    localidad: pe.senati.offlinefirstapp2.data.entity.Localidad?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(280.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black.copy(alpha = 0.85f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Título compacto
            Text(
                text = "📸 ${foto?.codigo ?: "Foto"}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Localidad compacta
            localidad?.let { loc ->
                Text(
                    text = "🏘️ ${loc.nombre} (${loc.siglas})",
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
            
            // Lote compacto
            lote?.let { lot ->
                Text(
                    text = "🏠 ${lot.nombre ?: "Lote ${lot.numeroConsecutivo}"}",
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
            
            // Tipo de foto
            foto?.let { f ->
                Text(
                    text = "📋 ${obtenerNombreTipo(f.tipo)}",
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
            
            // Coordenadas UTM - ¡IMPORTANTE!
            if (foto?.coordenadaUTMNorte != null && foto.coordenadaUTMEste != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📍 UTM: ${String.format("%.0f", foto.coordenadaUTMNorte)}N, ${String.format("%.0f", foto.coordenadaUTMEste)}E",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Yellow
                )
                // Log para debugging
                Log.d("VerFotoActivity", "✅ Coordenadas UTM mostradas: Norte=${foto.coordenadaUTMNorte}, Este=${foto.coordenadaUTMEste}")
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📍 UTM: No disponible",
                    fontSize = 11.sp,
                    color = Color.Yellow.copy(alpha = 0.7f)
                )
                // Log para debugging
                Log.w("VerFotoActivity", "⚠️ Coordenadas UTM no disponibles: Norte=${foto?.coordenadaUTMNorte}, Este=${foto?.coordenadaUTMEste}")
            }
            
            // Hora y fecha en una línea
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                foto?.horaCaptura?.let { hora ->
                    Text(
                        text = "🕐 $hora",
                        fontSize = 10.sp,
                        color = Color.White
                    )
                }
                Text(
                    text = "📅 ${SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date())}",
                    fontSize = 10.sp,
                    color = Color.White
                )
            }
            
            // Estado de sincronización
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (foto?.sincronizado == true) "✅ Sincronizado" else "⏳ Pendiente",
                fontSize = 10.sp,
                color = if (foto?.sincronizado == true) Color.Green else Color(0xFFFFA500)
            )
        }
    }
}

@Composable
fun TipoFotoBadge(
    tipo: TipoFoto?,
    modifier: Modifier = Modifier
) {
    tipo?.let { t ->
        Card(
            modifier = modifier,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = obtenerNombreTipoCorto(t),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

private fun obtenerNombreTipo(tipo: TipoFoto): String {
    return when (tipo) {
        TipoFoto.PANORAMICA_LOCALIDAD -> "Panorámica de Localidad"
        TipoFoto.FACHADA -> "Fachada"
        TipoFoto.PANORAMICA_FACHADA -> "Panorámica de Fachada"
    }
}

private fun obtenerNombreTipoCorto(tipo: TipoFoto): String {
    return when (tipo) {
        TipoFoto.PANORAMICA_LOCALIDAD -> "Panorámica"
        TipoFoto.FACHADA -> "Fachada"
        TipoFoto.PANORAMICA_FACHADA -> "Pan. Fachada"
    }
}
