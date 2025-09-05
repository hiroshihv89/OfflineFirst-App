package pe.senati.offlinefirstapp2.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import pe.senati.offlinefirstapp2.data.entity.Localidad
import pe.senati.offlinefirstapp2.data.entity.Lote
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.entity.TipoFoto
import pe.senati.offlinefirstapp2.data.repository.PriconsaRepository
import pe.senati.offlinefirstapp2.service.LocationService
import pe.senati.offlinefirstapp2.service.CameraService
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

data class MainUiState(
    val localidades: List<Localidad> = emptyList(),
    val lotes: List<Lote> = emptyList(),
    val fotos: List<Foto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val sincronizando: Boolean = false
)

class MainViewModel(
    private val repository: PriconsaRepository,
    private val locationService: LocationService,
    private val cameraService: CameraService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    
    init {
        cargarDatos()
    }
    
    private fun cargarDatos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                combine(
                    repository.obtenerLocalidades(),
                    repository.obtenerLotes(),
                    repository.obtenerFotos()
                ) { localidades, lotes, fotos ->
                    MainUiState(
                        localidades = localidades,
                        lotes = lotes,
                        fotos = fotos,
                        isLoading = false
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(isLoading = false, error = e.message) 
                }
            }
        }
    }
    
    /**
     * Agrega una nueva localidad y crea automáticamente un lote asociado
     */
    fun agregarLocalidad(nombre: String, siglas: String, tipoFoto: Int = 1) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Crear la localidad
                val localidad = Localidad(
                    codigo = siglas.uppercase(),
                    nombre = nombre,
                    siglas = siglas.uppercase()
                )
                
                repository.insertarLocalidad(localidad)
                
                // Crear automáticamente un lote para esta localidad
                val lote = repository.generarLoteAutomatico(localidad, tipoFoto)
                repository.insertarLote(lote)
                
                _uiState.update { 
                    it.copy(
                        mensaje = "Localidad '$nombre' y lote creados exitosamente",
                        isLoading = false
                    ) 
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error inesperado: ${e.message}",
                        isLoading = false
                    ) 
                }
            }
        }
    }
    
    fun agregarLote(codigoLocalidad: String, tipoFoto: Int = 1) {
        viewModelScope.launch {
            try {
                val localidad = repository.obtenerLocalidades().first()
                    .find { it.codigo == codigoLocalidad }
                
                if (localidad != null) {
                    // Generar lote automático con tipo de foto
                    val lote = repository.generarLoteAutomatico(localidad, tipoFoto)
                    repository.insertarLote(lote)
                    
                    val tipoFotoTexto = when (tipoFoto) {
                        1 -> "Fachada"
                        2 -> "Panorámica"
                        3 -> "Panorámica de localidad"
                        else -> "Desconocido"
                    }
                    
                    _uiState.update { 
                        it.copy(mensaje = "Lote ${lote.codigo} (${tipoFotoTexto}) agregado exitosamente") 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al agregar lote: ${e.message}") }
            }
        }
    }
    
    fun procesarFotoTomada(codigoLote: String, tipo: TipoFoto, photoUri: String, latitude: Double? = null, longitude: Double? = null) {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== PROCESANDO FOTO REAL TOMADA CON CÁMARA ===")
                Log.d("MainViewModel", "Código lote: $codigoLote")
                Log.d("MainViewModel", "Tipo: ${tipo.name}")
                Log.d("MainViewModel", "URI: $photoUri")

                // 1. Verificar conexión con Firebase
                val conexionFirebase = repository.verificarConexionFirebase()
                if (!conexionFirebase.isSuccess) {
                    _uiState.update {
                        it.copy(
                            error = "❌ No hay conexión con Firebase"
                        )
                    }
                    return@launch
                }

                // 2. Buscar el lote por codigoLote
                val lotes = repository.obtenerLotes().first()
                val lote = lotes.find { it.codigo == codigoLote }

                if (lote == null) {
                    Log.e("MainViewModel", "❌ Lote no encontrado: $codigoLote")
                    _uiState.update {
                        it.copy(
                            error = "❌ Error: Lote no encontrado"
                        )
                    }
                    return@launch
                }

                Log.d("MainViewModel", "Lote encontrado: ${lote.codigo}")

                // 3. Usar la foto REAL de la cámara
                Log.d("MainViewModel", "URI de foto real: $photoUri")
                
                // Convertir URI a ruta de archivo
                val rutaArchivo = if (photoUri.startsWith("file://")) {
                    photoUri.substring(7) // Remover "file://"
                } else {
                    photoUri
                }
                
                val archivoFoto = java.io.File(rutaArchivo)
                Log.d("MainViewModel", "Archivo de foto real: ${archivoFoto.absolutePath}")
                Log.d("MainViewModel", "Archivo existe: ${archivoFoto.exists()}")
                Log.d("MainViewModel", "Tamaño archivo: ${archivoFoto.length()} bytes")
                
                // Verificar que el archivo existe y tiene contenido
                if (!archivoFoto.exists() || archivoFoto.length() == 0L) {
                    Log.e("MainViewModel", "❌ Archivo de foto real no existe o está vacío")
                    _uiState.update {
                        it.copy(
                            error = "❌ Error: La foto real no se guardó correctamente. Verifica los permisos de almacenamiento."
                        )
                    }
                    return@launch
                }

                // 4. Generar código único para la foto
                val codigoFoto = repository.generarCodigoFoto(lote, tipo)

                // 5. Crear objeto Foto usando la foto REAL
                val foto = Foto(
                    codigo = codigoFoto,
                    codigoLote = lote.codigo,
                    tipo = tipo,
                    rutaArchivo = rutaArchivo,
                    coordenadaUTMNorte = 1234567.0, // TODO: Usar coordenadas reales
                    coordenadaUTMEste = 987654.0,  // TODO: Usar coordenadas reales
                    fechaCaptura = System.currentTimeMillis(),
                    horaCaptura = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                    sincronizado = false
                )

                // 6. Guardar foto en base de datos local
                repository.insertarFoto(foto)
                Log.d("MainViewModel", "✅ Foto REAL guardada en BD local: $codigoFoto")

                // 7. Intentar subir a Firebase
                _uiState.update {
                    it.copy(
                        sincronizando = true,
                        mensaje = "📤 Subiendo foto REAL a Firebase..."
                    )
                }

                val resultado = repository.sincronizarFoto(foto)
                if (resultado.isSuccess) {
                    Log.d("MainViewModel", "✅ Foto REAL subida exitosamente: $codigoFoto")
                    _uiState.update {
                        it.copy(
                            mensaje = "✅ Foto REAL subida exitosamente a Firebase Storage",
                            sincronizando = false
                        )
                    }
                } else {
                    val error = resultado.exceptionOrNull()?.message ?: "Error desconocido"
                    Log.e("MainViewModel", "❌ Error al subir foto REAL: $error")
                    _uiState.update {
                        it.copy(
                            error = "❌ Error al subir foto REAL: $error",
                            sincronizando = false
                        )
                    }
                }

            } catch (e: Exception) {
                Log.e("MainViewModel", "Error al procesar foto REAL: ${e.message}")
                Log.e("MainViewModel", "Stack trace: ${e.stackTraceToString()}")
                _uiState.update {
                    it.copy(
                        error = "❌ Error al procesar foto REAL: ${e.message}",
                        sincronizando = false
                    )
                }
            }
        }
    }
    
    /**
     * Crear una imagen PNG visible usando Bitmap de Android Y GUARDARLA FÍSICAMENTE
     */
    private fun crearImagenVisibleYGuardar(width: Int, height: Int, codigoLote: String, tipoFoto: String): String {
        // Crear un Bitmap de Android
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Crear un patrón de colores
        val paint = Paint().apply {
            isAntiAlias = true
            textSize = 20f
        }
        
        // Fondo con gradiente de colores
        for (y in 0 until height) {
            for (x in 0 until width) {
                val red = (x * 255) / width
                val green = (y * 255) / height
                val blue = ((x + y) * 255) / (width + height)
                val color = Color.rgb(red, green, blue)
                bitmap.setPixel(x, y, color)
            }
        }
        
        // Agregar texto en el centro
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("$codigoLote", width / 2f, height / 2f - 10f, paint)
        canvas.drawText(tipoFoto, width / 2f, height / 2f + 20f, paint)
        
        // Guardar como PNG FÍSICAMENTE en la carpeta de fotos
        val timestamp = System.currentTimeMillis()
        val fileName = "${codigoLote}_${tipoFoto}_${timestamp}.png"
        
        // Crear directorio de fotos si no existe
        val externalDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES)
        val fotosDir = java.io.File(externalDir, "OfflineFirstApp")
        if (!fotosDir.exists()) {
            fotosDir.mkdirs()
            Log.d("MainViewModel", "Directorio creado: ${fotosDir.absolutePath}")
        }
        
        val archivoFoto = java.io.File(fotosDir, fileName)
        
        // Guardar el bitmap como PNG
        val outputStream = java.io.FileOutputStream(archivoFoto)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        outputStream.flush()
        outputStream.close()
        
        Log.d("MainViewModel", "✅ Imagen guardada físicamente: ${archivoFoto.absolutePath}")
        Log.d("MainViewModel", "Archivo existe: ${archivoFoto.exists()}")
        Log.d("MainViewModel", "Tamaño: ${archivoFoto.length()} bytes")
        
        return archivoFoto.absolutePath
    }
    
    /**
     * Crear una imagen PNG visible usando Bitmap de Android
     */
    private fun crearImagenVisible(width: Int, height: Int, codigoLote: String, tipoFoto: String): String {
        // Crear un Bitmap de Android
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Crear un patrón de colores
        val paint = Paint().apply {
            isAntiAlias = true
            textSize = 20f
        }
        
        // Fondo con gradiente de colores
        for (y in 0 until height) {
            for (x in 0 until width) {
                val red = (x * 255) / width
                val green = (y * 255) / height
                val blue = ((x + y) * 255) / (width + height)
                val color = Color.rgb(red, green, blue)
                bitmap.setPixel(x, y, color)
            }
        }
        
        // Agregar texto en el centro
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("$codigoLote", width / 2f, height / 2f - 10f, paint)
        canvas.drawText(tipoFoto, width / 2f, height / 2f + 20f, paint)
        
        // Guardar como PNG
        val timestamp = System.currentTimeMillis()
        val fileName = "${codigoLote}_${tipoFoto}_${timestamp}.png"
        val file = java.io.File("/sdcard/Download", fileName)
        
        try {
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()
            
            Log.d("MainViewModel", "Imagen PNG creada: ${file.absolutePath}")
            Log.d("MainViewModel", "Archivo existe: ${file.exists()}")
            Log.d("MainViewModel", "Tamaño archivo: ${file.length()} bytes")
            
            return file.absolutePath
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error al crear imagen PNG: ${e.message}")
            throw e
        }
    }
    
    /**
     * Intenta sincronizar la foto automáticamente con Supabase
     */
    private suspend fun sincronizarFotoAutomaticamente(foto: Foto, lote: Lote) {
        try {
            _uiState.update { it.copy(sincronizando = true) }
            
            val conexionOk = repository.verificarConexionFirebase()
            if (conexionOk.isSuccess) {
                val resultado = repository.sincronizarFoto(foto)
                if (resultado.isSuccess) {
                    _uiState.update { 
                        it.copy(mensaje = "Foto sincronizada con Supabase exitosamente") 
                    }
                } else {
                    _uiState.update { 
                        it.copy(mensaje = "Foto guardada localmente. Se sincronizará cuando haya conexión estable") 
                    }
                }
            } else {
                _uiState.update { 
                    it.copy(mensaje = "Foto guardada localmente. Se sincronizará cuando haya conexión") 
                }
            }
        } catch (e: Exception) {
            _uiState.update { 
                it.copy(mensaje = "Foto guardada localmente. Error de sincronización: ${e.message}") 
            }
        } finally {
            _uiState.update { it.copy(sincronizando = false) }
        }
    }
    
    /**
     * Sincronizar todas las fotos pendientes manualmente
     */
    fun sincronizarFotosPendientes() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(sincronizando = true) }
                
                val resultado = repository.sincronizarFotosPendientes()
                if (resultado.isSuccess) {
                    val fotosSincronizadas = resultado.getOrNull() ?: 0
                    _uiState.update { 
                        it.copy(mensaje = "Sincronización completada: $fotosSincronizadas fotos subidas") 
                    }
                } else {
                    _uiState.update { 
                        it.copy(error = "Error en sincronización: ${resultado.exceptionOrNull()?.message}") 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(error = "Error en sincronización: ${e.message}") 
                }
            } finally {
                _uiState.update { it.copy(sincronizando = false) }
            }
        }
    }
    
    /**
     * Muestra información detallada de las fotos en la base de datos
     */
    fun mostrarInfoFotos() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== INFORMACIÓN DE FOTOS ===")
                
                val todasLasFotos = repository.obtenerFotos().first()
                Log.d("MainViewModel", "Total de fotos en la base de datos: ${todasLasFotos.size}")
                
                if (todasLasFotos.isNotEmpty()) {
                    todasLasFotos.forEachIndexed { index, foto ->
                        Log.d("MainViewModel", "Foto $index: ${foto.codigo} - ${foto.rutaArchivo} - Sincronizado: ${foto.sincronizado}")
                    }
                    
                    _uiState.update { 
                        it.copy(
                            mensaje = "📸 Información de fotos: ${todasLasFotos.size} fotos encontradas. Revisa los logs para más detalles."
                        ) 
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            mensaje = "ℹ️ No hay fotos en la base de datos local"
                        ) 
                    }
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error al obtener información de fotos: ${e.message}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error al obtener información de fotos: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * Captura una foto y la sube inmediatamente a Firebase (igual que la foto de prueba)
     */
    fun capturarFoto(lote: Lote, tipoFoto: TipoFoto, rutaArchivo: String) {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== CAPTURANDO FOTO MANUAL ===")
                Log.d("MainViewModel", "Lote: ${lote.codigo}")
                Log.d("MainViewModel", "Tipo: ${tipoFoto.name}")
                Log.d("MainViewModel", "Ruta: $rutaArchivo")
                
                // 1. Verificar conexión con Firebase
                val conexionFirebase = repository.verificarConexionFirebase()
                if (!conexionFirebase.isSuccess) {
                    _uiState.update { 
                        it.copy(
                            error = "❌ No hay conexión con Firebase"
                        ) 
                    }
                    return@launch
                }
                
                // 2. Verificar que el archivo existe
                val archivoFoto = java.io.File(rutaArchivo)
                if (!archivoFoto.exists() || archivoFoto.length() == 0L) {
                    Log.e("MainViewModel", "❌ Archivo de foto no existe o está vacío")
                    _uiState.update { 
                        it.copy(
                            error = "❌ Error: La foto no se guardó correctamente"
                        ) 
                    }
                    return@launch
                }
                
                Log.d("MainViewModel", "Archivo existe: ${archivoFoto.exists()}")
                Log.d("MainViewModel", "Tamaño archivo: ${archivoFoto.length()} bytes")
                
                // 3. Obtener localidad del lote
                val localidad = repository.obtenerLocalidadPorCodigo(lote.codigoLocalidad)
                if (localidad == null) {
                    Log.e("MainViewModel", "❌ Localidad no encontrada para lote: ${lote.codigo}")
                    _uiState.update { 
                        it.copy(
                            error = "❌ Error: Localidad no encontrada"
                        ) 
                    }
                    return@launch
                }
                
                Log.d("MainViewModel", "Localidad encontrada: ${localidad.nombre}")
                
                // 4. Generar código único para la foto
                val codigoFoto = repository.generarCodigoFoto(lote, tipoFoto)
                
                // 5. Crear objeto Foto
                val foto = Foto(
                    codigo = codigoFoto,
                    codigoLote = lote.codigo,
                    tipo = tipoFoto,
                    rutaArchivo = rutaArchivo,
                    coordenadaUTMNorte = 1234567.0,
                    coordenadaUTMEste = 987654.0,
                    fechaCaptura = System.currentTimeMillis(),
                    horaCaptura = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                    sincronizado = false
                )
                
                // 6. Guardar foto en base de datos local
                repository.insertarFoto(foto)
                Log.d("MainViewModel", "✅ Foto guardada en BD local: $codigoFoto")
                
                // 7. Intentar subir a Firebase (igual que la foto de prueba)
                _uiState.update { 
                    it.copy(
                        sincronizando = true, 
                        mensaje = "📤 Subiendo foto a Firebase..."
                    ) 
                }
                
                val resultado = repository.sincronizarFoto(foto)
                if (resultado.isSuccess) {
                    Log.d("MainViewModel", "✅ Foto subida exitosamente: $codigoFoto")
                    _uiState.update { 
                        it.copy(
                            mensaje = "✅ Foto subida exitosamente a Firebase Storage",
                            sincronizando = false
                        ) 
                    }
                } else {
                    val error = resultado.exceptionOrNull()?.message ?: "Error desconocido"
                    Log.e("MainViewModel", "❌ Error al subir foto: $error")
                    _uiState.update { 
                        it.copy(
                            error = "❌ Error al subir foto: $error",
                            sincronizando = false
                        ) 
                    }
                }
                
                        } catch (e: Exception) {
                Log.e("MainViewModel", "Error al capturar foto: ${e.message}")
                Log.e("MainViewModel", "Stack trace: ${e.stackTraceToString()}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error al capturar foto: ${e.message}",
                        sincronizando = false
                    ) 
                }
            }
        }
    }
    
    /**
     * Sube carpetas completas de localidades al Firebase Storage
     */
    fun subirCarpetasCompletas() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== SUBIENDO CARPETAS COMPLETAS ===")
                
                // Verificar conexión con Firebase
                val conexionOk = repository.verificarConexionFirebase()
                if (!conexionOk.isSuccess) {
                    _uiState.update { 
                        it.copy(
                            error = "❌ No hay conexión con Firebase"
                        ) 
                    }
                    return@launch
                }
                
                // Obtener todas las localidades
                val localidades = repository.obtenerLocalidades().first()
                Log.d("MainViewModel", "Localidades encontradas: ${localidades.size}")
                
                if (localidades.isEmpty()) {
                    _uiState.update { 
                        it.copy(
                            mensaje = "ℹ️ No hay localidades para subir"
                        ) 
                    }
                    return@launch
                }
                
                _uiState.update { 
                    it.copy(
                        sincronizando = true, 
                        mensaje = "📁 Subiendo ${localidades.size} carpetas de localidades..."
                    ) 
                }
                
                var carpetasSubidas = 0
                var errores = 0
                
                for ((index, localidad) in localidades.withIndex()) {
                    try {
                        Log.d("MainViewModel", "Subiendo carpeta ${index + 1}/${localidades.size}: ${localidad.nombre}")
                        
                        // Obtener fotos de esta localidad
                        val lotes = repository.obtenerLotes().first().filter { it.codigoLocalidad == localidad.codigo }
                        val fotos = repository.obtenerFotos().first().filter { foto ->
                            lotes.any { lote -> lote.codigo == foto.codigoLote }
                        }
                        
                        Log.d("MainViewModel", "Fotos en ${localidad.nombre}: ${fotos.size}")
                        
                        if (fotos.isNotEmpty()) {
                            // Subir todas las fotos de esta localidad
                            for (foto in fotos) {
                                val lote = lotes.find { it.codigo == foto.codigoLote }
                                if (lote != null) {
                                    // Verificar si el archivo existe antes de subir
                                    val archivo = java.io.File(foto.rutaArchivo)
                                    if (archivo.exists()) {
                                        Log.d("MainViewModel", "Subiendo foto: ${foto.codigo} (${archivo.length()} bytes)")
                                        val resultado = repository.sincronizarFoto(foto)
                                        if (resultado.isSuccess) {
                                            Log.d("MainViewModel", "✅ Foto subida: ${foto.codigo}")
                                        } else {
                                            val error = resultado.exceptionOrNull()?.message ?: "Error desconocido"
                                            Log.e("MainViewModel", "❌ Error al subir foto ${foto.codigo}: $error")
                                            errores++
                                        }
                                    } else {
                                        Log.e("MainViewModel", "❌ Archivo no existe: ${foto.rutaArchivo}")
                                        errores++
                                    }
                                } else {
                                    Log.e("MainViewModel", "❌ Lote no encontrado para foto: ${foto.codigo}")
                                    errores++
                                }
                            }
                            carpetasSubidas++
                        }
                        
                        _uiState.update { 
                            it.copy(
                                mensaje = "📁 Subiendo carpetas... ${index + 1}/${localidades.size} (${carpetasSubidas} subidas, ${errores} errores)"
                            ) 
                        }
                        
                    } catch (e: Exception) {
                        errores++
                        Log.e("MainViewModel", "Error procesando localidad ${localidad.nombre}: ${e.message}")
                    }
                }
                
                val mensajeFinal = if (carpetasSubidas > 0) {
                    "✅ Carpetas subidas: $carpetasSubidas localidades completas"
                } else {
                    "❌ No se pudo subir ninguna carpeta"
                }
                
                if (errores > 0) {
                    _uiState.update { 
                        it.copy(
                            mensaje = "$mensajeFinal ($errores errores)",
                            sincronizando = false
                        ) 
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            mensaje = mensajeFinal,
                            sincronizando = false
                        ) 
                    }
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error general: ${e.message}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error al subir carpetas: ${e.message}",
                        sincronizando = false
                    ) 
                }
            }
        }
    }
    
    /**
     * Crear foto de prueba y subirla directamente a Firebase
     */
    fun crearFotoPruebaYSubir() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== CREANDO FOTO DE PRUEBA ===")
                
                // 1. Verificar conexión con Firebase
                val conexionFirebase = repository.verificarConexionFirebase()
                if (!conexionFirebase.isSuccess) {
                    _uiState.update { 
                        it.copy(
                            error = "❌ No hay conexión con Firebase"
                        ) 
                    }
                    return@launch
                }
                
                // 2. Crear imagen de prueba (PNG visible)
                val rutaArchivoPrueba = crearImagenVisible(200, 200, "PRUEBA", "FACHADA")
                
                Log.d("MainViewModel", "Archivo de prueba creado: $rutaArchivoPrueba")
                val archivoPrueba = java.io.File(rutaArchivoPrueba)
                Log.d("MainViewModel", "Archivo existe: ${archivoPrueba.exists()}")
                Log.d("MainViewModel", "Tamaño archivo: ${archivoPrueba.length()} bytes")
                
                // 3. Obtener localidad y lote existentes
                val localidades = repository.obtenerLocalidades().first()
                val lotes = repository.obtenerLotes().first()
                
                if (localidades.isEmpty() || lotes.isEmpty()) {
                    _uiState.update { 
                        it.copy(
                            error = "❌ No hay localidades o lotes para crear foto de prueba"
                        ) 
                    }
                    return@launch
                }
                
                val localidad = localidades.first()
                val lote = lotes.first()
                
                Log.d("MainViewModel", "Usando localidad: ${localidad.nombre}")
                Log.d("MainViewModel", "Usando lote: ${lote.codigo}")
                
                // 4. Crear foto de prueba
                val fotoPrueba = Foto(
                    codigo = "PRUEBA_${System.currentTimeMillis()}",
                    codigoLote = lote.codigo,
                    tipo = TipoFoto.FACHADA,
                    rutaArchivo = archivoPrueba.absolutePath,
                    coordenadaUTMNorte = 1234567.0,
                    coordenadaUTMEste = 987654.0,
                    fechaCaptura = System.currentTimeMillis(),
                    horaCaptura = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                    sincronizado = false
                )
                
                // 5. Guardar foto en base de datos local
                repository.insertarFoto(fotoPrueba)
                Log.d("MainViewModel", "✅ Foto de prueba guardada en BD local")
                
                // 6. Intentar subir a Firebase
                _uiState.update { 
                    it.copy(
                        sincronizando = true, 
                        mensaje = "📤 Subiendo foto de prueba a Firebase..."
                    ) 
                }
                
                val resultado = repository.sincronizarFoto(fotoPrueba)
                if (resultado.isSuccess) {
                    Log.d("MainViewModel", "✅ Foto de prueba subida exitosamente")
                    _uiState.update { 
                        it.copy(
                            mensaje = "✅ Foto de prueba subida exitosamente a Firebase Storage",
                            sincronizando = false
                        ) 
                    }
                } else {
                    val error = resultado.exceptionOrNull()?.message ?: "Error desconocido"
                    Log.e("MainViewModel", "❌ Error al subir foto de prueba: $error")
                    _uiState.update { 
                        it.copy(
                            error = "❌ Error al subir foto de prueba: $error",
                            sincronizando = false
                        ) 
                    }
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error en foto de prueba: ${e.message}")
                Log.e("MainViewModel", "Stack trace: ${e.stackTraceToString()}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error en foto de prueba: ${e.message}",
                        sincronizando = false
                    ) 
                }
            }
        }
    }
    
    /**
     * Ver logs detallados del sistema
     */
    fun verLogsDetallados() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== LOGS DETALLADOS DEL SISTEMA ===")
                
                // 1. Verificar conexión con Firebase
                val conexionFirebase = repository.verificarConexionFirebase()
                Log.d("MainViewModel", "Conexión Firebase: ${conexionFirebase.isSuccess}")
                
                // 2. Verificar localidades
                val localidades = repository.obtenerLocalidades().first()
                Log.d("MainViewModel", "Localidades: ${localidades.size}")
                localidades.forEach { localidad ->
                    Log.d("MainViewModel", "  - ${localidad.nombre} (${localidad.codigo})")
                }
                
                // 3. Verificar lotes
                val lotes = repository.obtenerLotes().first()
                Log.d("MainViewModel", "Lotes: ${lotes.size}")
                lotes.forEach { lote ->
                    Log.d("MainViewModel", "  - ${lote.codigo} (Localidad: ${lote.codigoLocalidad})")
                }
                
                // 4. Verificar fotos
                val fotos = repository.obtenerFotos().first()
                Log.d("MainViewModel", "Fotos: ${fotos.size}")
                fotos.forEach { foto ->
                    val archivo = java.io.File(foto.rutaArchivo)
                    Log.d("MainViewModel", "  - ${foto.codigo}: ${if (archivo.exists()) "✅ ${archivo.length()} bytes" else "❌ No existe"}")
                }
                
                // 5. Verificar fotos pendientes
                val fotosPendientes = repository.obtenerFotosPendientes()
                Log.d("MainViewModel", "Fotos pendientes: ${fotosPendientes.size}")
                
                // 6. Generar reporte detallado
                val reporte = """
                    📊 LOGS DETALLADOS:
                    
                    🔗 Conexión Firebase: ${if (conexionFirebase.isSuccess) "✅ OK" else "❌ FALLA"}
                    🏘️ Localidades: ${localidades.size}
                    🏠 Lotes: ${lotes.size}
                    📸 Fotos totales: ${fotos.size}
                    ⏳ Fotos pendientes: ${fotosPendientes.size}
                    
                    📁 ARCHIVOS FÍSICOS:
                    ${fotos.map { foto ->
                        val archivo = java.io.File(foto.rutaArchivo)
                        "  - ${foto.codigo}: ${if (archivo.exists()) "✅ ${archivo.length()} bytes" else "❌ No existe"}"
                    }.joinToString("\n")}
                    
                    ${if (!conexionFirebase.isSuccess) "❌ PROBLEMA: No hay conexión con Firebase" else ""}
                    ${if (fotos.any { !java.io.File(it.rutaArchivo).exists() }) "❌ PROBLEMA: Algunos archivos físicos no existen" else ""}
                """.trimIndent()
                
                _uiState.update { 
                    it.copy(
                        mensaje = reporte
                    ) 
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error en logs detallados: ${e.message}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error en logs detallados: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * Limpia las fotos que no tienen archivos físicos y toma nuevas fotos
     */
    fun limpiarFotosSinArchivos() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== LIMPIANDO FOTOS SIN ARCHIVOS ===")
                
                val todasLasFotos = repository.obtenerFotos().first()
                var fotosEliminadas = 0
                
                for (foto in todasLasFotos) {
                    val archivo = java.io.File(foto.rutaArchivo)
                    if (!archivo.exists()) {
                        Log.d("MainViewModel", "Eliminando foto sin archivo: ${foto.codigo}")
                        repository.eliminarFoto(foto)
                        fotosEliminadas++
                    }
                }
                
                _uiState.update { 
                    it.copy(
                        mensaje = "🧹 Limpieza completada: $fotosEliminadas fotos sin archivos eliminadas"
                    ) 
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error en limpieza: ${e.message}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error en limpieza: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * Diagnostica por qué las fotos no se pueden subir
     */
    fun diagnosticarProblemaFotos() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== DIAGNÓSTICO DE PROBLEMAS CON FOTOS ===")
                
                val todasLasFotos = repository.obtenerFotos().first()
                Log.d("MainViewModel", "Total de fotos: ${todasLasFotos.size}")
                
                if (todasLasFotos.isEmpty()) {
                    _uiState.update { 
                        it.copy(
                            mensaje = "ℹ️ No hay fotos en la base de datos"
                        ) 
                    }
                    return@launch
                }
                
                var problemas = mutableListOf<String>()
                
                for ((index, foto) in todasLasFotos.withIndex()) {
                    Log.d("MainViewModel", "=== DIAGNÓSTICO FOTO ${index + 1} ===")
                    Log.d("MainViewModel", "Código: ${foto.codigo}")
                    Log.d("MainViewModel", "Ruta: ${foto.rutaArchivo}")
                    Log.d("MainViewModel", "Lote: ${foto.codigoLote}")
                    
                    // 1. Verificar si el archivo existe
                    val archivo = java.io.File(foto.rutaArchivo)
                    if (!archivo.exists()) {
                        val problema = "❌ Foto ${foto.codigo}: Archivo no existe en ${foto.rutaArchivo}"
                        problemas.add(problema)
                        Log.e("MainViewModel", problema)
                    } else {
                        Log.d("MainViewModel", "✅ Archivo existe: ${archivo.length()} bytes")
                    }
                    
                    // 2. Verificar si el lote existe
                    val lote = repository.obtenerLotePorCodigo(foto.codigoLote)
                    if (lote == null) {
                        val problema = "❌ Foto ${foto.codigo}: Lote ${foto.codigoLote} no encontrado"
                        problemas.add(problema)
                        Log.e("MainViewModel", problema)
                    } else {
                        Log.d("MainViewModel", "✅ Lote encontrado: ${lote.codigo}")
                        
                        // 3. Verificar si la localidad existe
                        val localidad = repository.obtenerLocalidadPorCodigo(lote.codigoLocalidad)
                        if (localidad == null) {
                            val problema = "❌ Foto ${foto.codigo}: Localidad ${lote.codigoLocalidad} no encontrada"
                            problemas.add(problema)
                            Log.e("MainViewModel", problema)
                        } else {
                            Log.d("MainViewModel", "✅ Localidad encontrada: ${localidad.nombre}")
                        }
                    }
                }
                
                // Mostrar resumen
                if (problemas.isEmpty()) {
                    _uiState.update { 
                        it.copy(
                            mensaje = "✅ Todas las fotos están correctamente configuradas"
                        ) 
                    }
                } else {
                    val mensaje = "❌ Problemas encontrados:\n" + problemas.joinToString("\n")
                    _uiState.update { 
                        it.copy(
                            error = mensaje
                        ) 
                    }
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error en diagnóstico: ${e.message}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error en diagnóstico: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * Sube TODAS las fotos a Firebase sin importar su estado de sincronización
     */
    fun subirTodasLasFotos() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== SUBIENDO TODAS LAS FOTOS A FIREBASE ===")
                
                // 1. Obtener todas las fotos
                val todasLasFotos = repository.obtenerFotos().first()
                Log.d("MainViewModel", "Total de fotos encontradas: ${todasLasFotos.size}")
                
                if (todasLasFotos.isEmpty()) {
                    _uiState.update { 
                        it.copy(
                            mensaje = "ℹ️ No hay fotos para subir"
                        ) 
                    }
                    return@launch
                }
                
                // 2. Verificar conexión con Firebase
                val conexionOk = repository.verificarConexionFirebase()
                if (!conexionOk.isSuccess) {
                    _uiState.update { 
                        it.copy(
                            error = "❌ No hay conexión con Firebase"
                        ) 
                    }
                    return@launch
                }
                
                _uiState.update { 
                    it.copy(
                        sincronizando = true, 
                        mensaje = "📸 Subiendo ${todasLasFotos.size} fotos a Firebase..."
                    ) 
                }
                
                // 3. Subir cada foto individualmente
                var exitosas = 0
                var errores = 0
                
                for ((index, foto) in todasLasFotos.withIndex()) {
                    try {
                        Log.d("MainViewModel", "Subiendo foto ${index + 1}/${todasLasFotos.size}: ${foto.codigo}")
                        
                        // Obtener lote y localidad
                        val lote = repository.obtenerLotePorCodigo(foto.codigoLote)
                        if (lote == null) {
                            Log.e("MainViewModel", "Lote no encontrado para foto: ${foto.codigo}")
                            errores++
                            continue
                        }
                        
                        val localidad = repository.obtenerLocalidadPorCodigo(lote.codigoLocalidad)
                        if (localidad == null) {
                            Log.e("MainViewModel", "Localidad no encontrada para lote: ${lote.codigo}")
                            errores++
                            continue
                        }
                        
                        // Subir foto directamente
                        val resultado = repository.sincronizarFoto(foto)
                        if (resultado.isSuccess) {
                            exitosas++
                            Log.d("MainViewModel", "✅ Foto subida exitosamente: ${foto.codigo}")
                        } else {
                            errores++
                            Log.e("MainViewModel", "❌ Error al subir foto ${foto.codigo}: ${resultado.exceptionOrNull()?.message}")
                        }
                        
                        // Actualizar progreso
                        _uiState.update { 
                            it.copy(
                                mensaje = "📸 Subiendo fotos... ${index + 1}/${todasLasFotos.size} (${exitosas} exitosas, ${errores} errores)"
                            ) 
                        }
                        
                    } catch (e: Exception) {
                        errores++
                        Log.e("MainViewModel", "Error procesando foto ${foto.codigo}: ${e.message}")
                    }
                }
                
                // 4. Mostrar resultado final
                val mensajeFinal = if (exitosas > 0) {
                    "✅ Subida completada: $exitosas fotos subidas exitosamente"
                } else {
                    "❌ No se pudo subir ninguna foto"
                }
                
                if (errores > 0) {
                    _uiState.update { 
                        it.copy(
                            mensaje = "$mensajeFinal ($errores errores)",
                            sincronizando = false
                        ) 
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            mensaje = mensajeFinal,
                            sincronizando = false
                        ) 
                    }
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error general: ${e.message}")
                _uiState.update { 
                    it.copy(
                        error = "❌ Error al subir fotos: ${e.message}",
                        sincronizando = false
                    ) 
                }
            }
        }
    }
    
    /**
     * Sincroniza automáticamente las fotos pendientes cuando hay conexión
     */
    fun sincronizarFotosAutomaticamente() {
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "=== SINCRONIZACIÓN AUTOMÁTICA ===")
                
                // Verificar conexión con Firebase
                val conexionOk = repository.verificarConexionFirebase()
                if (!conexionOk.isSuccess) {
                    Log.d("MainViewModel", "Sin conexión a Firebase - las fotos se sincronizarán más tarde")
                    return@launch
                }
                
                // Obtener fotos pendientes de sincronización
                val fotosPendientes = repository.obtenerFotosPendientes()
                Log.d("MainViewModel", "Fotos pendientes encontradas: ${fotosPendientes.size}")
                
                if (fotosPendientes.isEmpty()) {
                    Log.d("MainViewModel", "No hay fotos pendientes de sincronización")
                    return@launch
                }
                
                _uiState.update { 
                    it.copy(
                        sincronizando = true, 
                        mensaje = "📤 Sincronizando ${fotosPendientes.size} fotos automáticamente..."
                    ) 
                }
                
                // Sincronizar fotos pendientes
                val resultado = repository.sincronizarFotosPendientes()
                if (resultado.isSuccess) {
                    val fotosSincronizadas = resultado.getOrNull() ?: 0
                    Log.d("MainViewModel", "Sincronización automática exitosa: $fotosSincronizadas fotos")
                    _uiState.update { 
                        it.copy(
                            mensaje = "✅ Sincronización automática completada: $fotosSincronizadas fotos subidas",
                            sincronizando = false
                        ) 
                    }
                } else {
                    val error = resultado.exceptionOrNull()?.message ?: "Error desconocido"
                    Log.e("MainViewModel", "Error en sincronización automática: $error")
                    _uiState.update { 
                        it.copy(
                            mensaje = "ℹ️ Las fotos se sincronizarán cuando la conexión sea más estable",
                            sincronizando = false
                        ) 
                    }
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error en sincronización automática: ${e.message}")
                _uiState.update { 
                    it.copy(
                        mensaje = "ℹ️ Las fotos se sincronizarán cuando haya conexión estable",
                        sincronizando = false
                    ) 
                }
            }
        }
    }
    
    /**
     * Sube TODAS las fotos a Firebase sin importar su estado de sincronización
     */
    
    /**
     * Probar la conexión con Firebase y mostrar errores detallados
     */
    fun probarSincronizacion() {
        Log.d("MainViewModel", "=== INICIANDO PRUEBA DE SINCRONIZACIÓN ===")
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Actualizando UI state: sincronizando = true")
                _uiState.update { it.copy(sincronizando = true, mensaje = "Probando conexión con Firebase...") }
                
                Log.d("MainViewModel", "Llamando a repository.verificarConexionFirebase()")
                // Probar conexión
                val conexionOk = repository.verificarConexionFirebase()
                Log.d("MainViewModel", "Resultado conexión: ${conexionOk.isSuccess}")
                
                if (conexionOk.isSuccess) {
                    Log.d("MainViewModel", "Conexión exitosa, probando subida de archivo")
                    _uiState.update { it.copy(mensaje = "✅ Conexión con Firebase exitosa. Probando subida de archivo...") }
                    
                    // Probar subida de archivo
                    val resultadoArchivo = repository.probarSubidaArchivo()
                    Log.d("MainViewModel", "Resultado archivo: ${resultadoArchivo.isSuccess}")
                    
                    if (resultadoArchivo.isSuccess) {
                        val mensaje = "✅ Prueba completa exitosa: ${resultadoArchivo.getOrNull()}"
                        Log.d("MainViewModel", "Prueba exitosa: $mensaje")
                        _uiState.update { it.copy(mensaje = mensaje) }
                    } else {
                        val error = resultadoArchivo.exceptionOrNull()?.message ?: "Error desconocido"
                        Log.e("MainViewModel", "Error en subida: $error")
                        _uiState.update { 
                            it.copy(error = "❌ Error en subida de archivo: $error") 
                        }
                    }
                } else {
                    val error = conexionOk.exceptionOrNull()?.message ?: "Error desconocido"
                    Log.e("MainViewModel", "Error de conexión: $error")
                    _uiState.update { 
                        it.copy(error = "❌ Error de conexión con Firebase: $error") 
                    }
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error general: ${e.message}")
                _uiState.update { 
                    it.copy(error = "❌ Error en prueba de sincronización: ${e.message}") 
                }
            } finally {
                Log.d("MainViewModel", "Finalizando prueba, sincronizando = false")
                _uiState.update { it.copy(sincronizando = false) }
            }
        }
    }
    
    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null, error = null) }
    }
    
    override fun onCleared() {
        super.onCleared()
        cameraService.liberarRecursos()
    }
}
