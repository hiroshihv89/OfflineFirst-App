package pe.senati.offlinefirstapp2.service

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraService(private val context: Context) {
    
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private var cameraProvider: ProcessCameraProvider? = null
    
    init {
        cameraExecutor = Executors.newSingleThreadExecutor()
    }
    
    suspend fun inicializarCamara(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ): Boolean = suspendCancellableCoroutine { continuation ->
        
        try {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            
            cameraProviderFuture.addListener({
                try {
                    cameraProvider = cameraProviderFuture.get()
                    
                    // Configurar Preview
                    val preview = Preview.Builder()
                        .build()
                        .also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                    
                    // Configurar ImageCapture
                    imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    
                    // Seleccionar cámara trasera
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    
                    // Desvincular casos de uso anteriores
                    cameraProvider?.unbindAll()
                    
                    // Vincular casos de uso a la cámara
                    cameraProvider?.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                    
                    Log.d("CameraService", "Cámara inicializada correctamente")
                    continuation.resume(true)
                    
                } catch (e: Exception) {
                    Log.e("CameraService", "Error al inicializar cámara: ${e.message}")
                    continuation.resume(false)
                }
            }, ContextCompat.getMainExecutor(context))
            
        } catch (e: Exception) {
            Log.e("CameraService", "Error al obtener ProcessCameraProvider: ${e.message}")
            continuation.resume(false)
        }
    }
    
    suspend fun tomarFoto(
        outputDirectory: File,
        nombreArchivo: String
    ): Uri? = suspendCancellableCoroutine { continuation ->
        
        val imageCapture = imageCapture ?: run {
            Log.e("CameraService", "ImageCapture no está inicializado")
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        
        // Crear directorio si no existe
        if (!outputDirectory.exists()) {
            outputDirectory.mkdirs()
            Log.d("CameraService", "Directorio creado: ${outputDirectory.absolutePath}")
        }
        
        val timestamp = System.currentTimeMillis()
        val photoFile = File(
            outputDirectory,
            "${nombreArchivo}_${timestamp}.jpg"
        )
        
        Log.d("CameraService", "=== CAPTURANDO FOTO ===")
        Log.d("CameraService", "Directorio: ${outputDirectory.absolutePath}")
        Log.d("CameraService", "Archivo: ${photoFile.absolutePath}")
        Log.d("CameraService", "Directorio existe: ${outputDirectory.exists()}")
        
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    try {
                        val savedUri = Uri.fromFile(photoFile)
                        Log.d("CameraService", "✅ Foto guardada exitosamente: $savedUri")
                        Log.d("CameraService", "Archivo existe: ${photoFile.exists()}")
                        Log.d("CameraService", "Tamaño archivo: ${photoFile.length()} bytes")
                        
                        // Verificar que el archivo se creó correctamente
                        if (photoFile.exists() && photoFile.length() > 0) {
                            Log.d("CameraService", "✅ Archivo JPEG creado correctamente")
                            continuation.resume(savedUri)
                        } else {
                            Log.e("CameraService", "❌ Archivo no se creó o está vacío")
                            continuation.resume(null)
                        }
                    } catch (e: Exception) {
                        Log.e("CameraService", "Error al verificar archivo: ${e.message}")
                        continuation.resume(null)
                    }
                }
                
                override fun onError(exception: ImageCaptureException) {
                    Log.e("CameraService", "❌ Error al guardar foto: ${exception.message}")
                    Log.e("CameraService", "Código de error: ${exception.imageCaptureError}")
                    continuation.resume(null)
                }
            }
        )
    }
    
    fun liberarRecursos() {
        try {
            cameraExecutor.shutdown()
            cameraProvider?.unbindAll()
            Log.d("CameraService", "Recursos liberados correctamente")
        } catch (e: Exception) {
            Log.e("CameraService", "Error al liberar recursos: ${e.message}")
        }
    }
    
    fun obtenerDirectorioFotos(): File {
        // Usar el directorio de archivos externos de la aplicación
        val externalFilesDir = context.getExternalFilesDir(null)
        val photosDir = File(externalFilesDir, "fotos")
        
        if (!photosDir.exists()) {
            photosDir.mkdirs()
            Log.d("CameraService", "Directorio de fotos creado: ${photosDir.absolutePath}")
        }
        
        Log.d("CameraService", "Directorio de fotos: ${photosDir.absolutePath}")
        Log.d("CameraService", "Directorio existe: ${photosDir.exists()}")
        Log.d("CameraService", "Directorio es escribible: ${photosDir.canWrite()}")
        
        return photosDir
    }
    
    fun obtenerDirectorioFotosPorLocalidad(nombreLocalidad: String): File {
        val baseDir = obtenerDirectorioFotos()
        val localidadDir = File(baseDir, nombreLocalidad)
        
        if (!localidadDir.exists()) {
            localidadDir.mkdirs()
            Log.d("CameraService", "Directorio de localidad creado: ${localidadDir.absolutePath}")
        }
        
        Log.d("CameraService", "Directorio de localidad: ${localidadDir.absolutePath}")
        return localidadDir
    }
}
