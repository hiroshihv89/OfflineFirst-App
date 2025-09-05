package pe.senati.offlinefirstapp2.ui.activity

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import java.io.FileOutputStream
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import pe.senati.offlinefirstapp2.data.AppDatabase
import pe.senati.offlinefirstapp2.data.repository.PriconsaRepository
import pe.senati.offlinefirstapp2.data.entity.TipoFoto
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.service.*

class CameraActivity : ComponentActivity() {
    
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    
    private var cameraProvider: ProcessCameraProvider? = null
    private var currentLocation: android.location.Location? = null
    private lateinit var locationService: LocationService
    private lateinit var repository: PriconsaRepository
    
    // Parámetros recibidos
    private var codigoLote: String = ""
    private var tipoFoto: TipoFoto = TipoFoto.FACHADA
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d("CameraActivity", "Permiso de cámara concedido")
            recreate()
        } else {
            Log.e("CameraActivity", "Permiso de cámara denegado")
            finish()
        }
    }
    
    private val requestStoragePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d("CameraActivity", "Permiso de almacenamiento concedido")
        } else {
            Log.e("CameraActivity", "Permiso de almacenamiento denegado")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Obtener parámetros
        codigoLote = intent.getStringExtra("codigo_lote") ?: ""
        val tipoFotoInt = intent.getIntExtra("tipo_foto", 1)
        tipoFoto = when (tipoFotoInt) {
            1 -> TipoFoto.FACHADA
            2 -> TipoFoto.PANORAMICA_FACHADA
            3 -> TipoFoto.PANORAMICA_LOCALIDAD
            else -> TipoFoto.FACHADA
        }
        
        Log.d("CameraActivity", "Iniciando cámara para lote: $codigoLote, tipo: $tipoFoto")
        
        // Inicializar servicios
        val database = AppDatabase.getDatabase(this)
        val firebaseService = FirebaseService(this)
        repository = PriconsaRepository(
            database.localidadDao(),
            database.loteDao(),
            database.fotoDao(),
            firebaseService
        )
        locationService = LocationService(this)
        
        // Verificar permisos
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != 
            PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        
        // Obtener ubicación actual
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == 
            PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionActual()
        }
        
        // Configurar cámara
        cameraExecutor = Executors.newSingleThreadExecutor()
        
        setContent {
            CameraScreen(
                codigoLote = codigoLote,
                tipoFoto = when (tipoFoto) {
                    TipoFoto.FACHADA -> 1
                    TipoFoto.PANORAMICA_FACHADA -> 2
                    TipoFoto.PANORAMICA_LOCALIDAD -> 3
                },
                onFotoTomada = { uri ->
                    procesarFotoTomada(uri)
                },
                onError = { error ->
                    Log.e("CameraActivity", "Error en cámara: $error")
                }
            )
        }
    }
    
    private fun mostrarError(mensaje: String) {
        Log.e("CameraActivity", "Error: $mensaje")
        // Mostrar toast con el error
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
    
    private fun procesarFotoTomada(photoUri: Uri) {
        Log.d("CameraActivity", "=== PROCESANDO FOTO TOMADA ===")
        Log.d("CameraActivity", "URI: $photoUri")
        
        // Verificar que el archivo existe
        val photoFile = File(photoUri.path ?: "")
        Log.d("CameraActivity", "Archivo: ${photoFile.absolutePath}")
        Log.d("CameraActivity", "Archivo existe: ${photoFile.exists()}")
        Log.d("CameraActivity", "Tamaño archivo: ${photoFile.length()} bytes")
        
        if (!photoFile.exists() || photoFile.length() == 0L) {
            Log.e("CameraActivity", "❌ Archivo de foto no existe o está vacío")
            mostrarError("Error: La foto no se guardó correctamente")
            return
        }
        
        // Usar tipo de foto directamente
        val tipoFotoEnum = tipoFoto
        
        Log.d("CameraActivity", "Tipo de foto: ${tipoFotoEnum.name}")
        Log.d("CameraActivity", "Código de lote: $codigoLote")
        
        // Obtener coordenadas
        val latitude = currentLocation?.latitude
        val longitude = currentLocation?.longitude
        
        Log.d("CameraActivity", "Coordenadas: Lat=$latitude, Lon=$longitude")
        
        // Crear intent de resultado con los datos de la foto
        val resultIntent = Intent().apply {
            putExtra("photo_uri", photoUri.toString())
            putExtra("codigo_lote", codigoLote)
            putExtra("tipo_foto", tipoFoto)
            putExtra("latitude", latitude ?: 0.0)
            putExtra("longitude", longitude ?: 0.0)
        }
        
        setResult(-1, resultIntent) // RESULT_OK
        finish()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        cameraProvider?.unbindAll()
    }
    
    private fun obtenerUbicacionActual() {
        try {
            val locationManager = getSystemService(LOCATION_SERVICE) as android.location.LocationManager
            
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == 
                PackageManager.PERMISSION_GRANTED) {
                
                // Obtener última ubicación conocida
                var location = locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
                
                if (location == null) {
                    location = locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
                }
                
                // Validar precisión GPS
                if (location != null && locationService.validarPrecisionGPS(location)) {
                    currentLocation = location
                    Log.d("CameraActivity", "Ubicación GPS válida obtenida: ${location.latitude}, ${location.longitude}")
                } else if (location != null) {
                    Log.w("CameraActivity", "Ubicación obtenida pero con baja precisión")
                    currentLocation = location // Usar de todas formas
                } else {
                    Log.d("CameraActivity", "No se pudo obtener ubicación")
                }
            }
        } catch (e: Exception) {
            Log.e("CameraActivity", "Error al obtener ubicación: ${e.message}")
        }
    }
    
    @Composable
    fun CameraScreen(
        codigoLote: String,
        tipoFoto: Int,
        onFotoTomada: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        val context = LocalContext.current
        val lifecycleOwner = this as LifecycleOwner
        
        var cameraInitialized by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        var isTakingPhoto by remember { mutableStateOf(false) }
        
        // Crear el PreviewView
        val previewView = remember { PreviewView(context) }
        
        // Inicializar cámara
        LaunchedEffect(previewView) {
            try {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProvider = cameraProviderFuture.get()
                
                val preview = Preview.Builder().build()
                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                
                cameraProvider?.unbindAll()
                cameraProvider?.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
                
                preview.setSurfaceProvider(previewView.surfaceProvider)
                cameraInitialized = true
                
            } catch (e: Exception) {
                Log.e("CameraActivity", "Error al inicializar cámara: ${e.message}")
                errorMessage = "Error al inicializar cámara: ${e.message}"
                onError(e.message ?: "Error desconocido")
            }
        }
        
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Título
            Text(
                text = "📸 CÁMARA",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            
            // Código del lote
            if (codigoLote.isNotBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CÓDIGO:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = codigoLote,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // Vista previa de la cámara
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            )
            
            // Indicador de tipo de foto arriba de la cámara
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (tipoFoto) {
                            1 -> "🏠 FACHADA"
                            2 -> "📷 PANORÁMICA"
                            3 -> "🏘️ PANORÁMICA LOCALIDAD"
                            else -> "📸 FOTO"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            // Botón de captura
            Button(
                onClick = {
                    if (cameraInitialized && imageCapture != null && !isTakingPhoto) {
                        isTakingPhoto = true
                        tomarFoto(onFotoTomada)
                    } else if (!cameraInitialized) {
                        onError("Cámara no inicializada")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                enabled = cameraInitialized && !isTakingPhoto
            ) {
                Text(
                    text = if (isTakingPhoto) "📸 PROCESANDO..." else "📸 TOMAR FOTO",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Mensaje de error
            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
    
    private fun tomarFoto(onFotoTomada: (Uri) -> Unit) {
        Log.d("CameraActivity", "=== TOMANDO FOTO CON CAMERAX ===")
        
        if (imageCapture == null) {
            Log.e("CameraActivity", "ImageCapture no inicializado")
            mostrarError("Cámara no inicializada")
            return
        }
        
        // Crear archivo para la foto
        val timestamp = System.currentTimeMillis()
        val fileName = "${codigoLote}_${tipoFoto.toString()}_${timestamp}.jpg"
        
        // Usar carpeta pública de Pictures para que se vean las fotos
        val externalDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES)
        val fotosDir = File(externalDir, "OfflineFirstApp")
        if (!fotosDir.exists()) {
            fotosDir.mkdirs()
            Log.d("CameraActivity", "Directorio público creado: ${fotosDir.absolutePath}")
        }
        
        val photoFile = File(fotosDir, fileName)
        
        Log.d("CameraActivity", "Archivo destino: ${photoFile.absolutePath}")
        Log.d("CameraActivity", "Directorio existe: ${fotosDir.exists()}")
        Log.d("CameraActivity", "Directorio escribible: ${fotosDir.canWrite()}")
        
        // Crear OutputFileOptions para CameraX
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        
        // Tomar la foto
        imageCapture!!.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    Log.d("CameraActivity", "✅ Foto tomada exitosamente: ${photoFile.absolutePath}")
                    Log.d("CameraActivity", "Archivo existe: ${photoFile.exists()}")
                    Log.d("CameraActivity", "Tamaño archivo: ${photoFile.length()} bytes")
                    
                    if (photoFile.exists() && photoFile.length() > 0) {
                        val savedUri = Uri.fromFile(photoFile)
                        Log.d("CameraActivity", "✅ Archivo JPEG creado correctamente")
                        onFotoTomada(savedUri)
                    } else {
                        Log.e("CameraActivity", "❌ Archivo no se creó o está vacío")
                        mostrarError("Error: La foto no se guardó correctamente")
                    }
                }
                
                override fun onError(exception: ImageCaptureException) {
                    Log.e("CameraActivity", "Error al tomar foto: ${exception.message}")
                    mostrarError("Error al tomar foto: ${exception.message}")
                }
            }
        )
    }
    
    private fun crearImagenReal(codigoLote: String, tipoFoto: TipoFoto): Bitmap {
        val width = 800
        val height = 600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Fondo con gradiente de colores REAL
        val paint = Paint().apply {
            isAntiAlias = true
            textSize = 32f
        }
        
        // Crear gradiente de colores
        for (y in 0 until height) {
            for (x in 0 until width) {
                val red = (x * 255) / width
                val green = (y * 255) / height
                val blue = ((x + y) * 255) / (width + height)
                val color = Color.rgb(red, green, blue)
                bitmap.setPixel(x, y, color)
            }
        }
        
        // Agregar texto blanco en el centro
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 36f
        
        val text1 = "FOTO REAL"
        val text2 = codigoLote
        val text3 = tipoFoto.toString()
        val text4 = "Timestamp: ${System.currentTimeMillis()}"
        
        canvas.drawText(text1, width / 2f, height / 2f - 60f, paint)
        canvas.drawText(text2, width / 2f, height / 2f - 20f, paint)
        canvas.drawText(text3, width / 2f, height / 2f + 20f, paint)
        canvas.drawText(text4, width / 2f, height / 2f + 60f, paint)
        
        return bitmap
    }
    
    private fun crearImagenVisible(codigoLote: String, tipoFoto: TipoFoto): Bitmap {
        val width = 800
        val height = 600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Fondo azul
        val paint = Paint()
        paint.color = Color.BLUE
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        
        // Texto blanco
        paint.color = Color.WHITE
        paint.textSize = 48f
        paint.isAntiAlias = true
        
        val text = "FOTO: $codigoLote\nTIPO: ${tipoFoto.toString()}\n${System.currentTimeMillis()}"
        val textBounds = Rect()
        paint.getTextBounds(text, 0, text.length, textBounds)
        
        val x = (width - textBounds.width()) / 2f
        val y = (height + textBounds.height()) / 2f
        
        canvas.drawText(text, x, y, paint)
        
        return bitmap
    }
    
}
