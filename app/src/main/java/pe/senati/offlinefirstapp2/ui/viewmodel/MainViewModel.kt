package pe.senati.offlinefirstapp2.ui.viewmodel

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
                // Convertir URI a ruta de archivo
                val rutaArchivo = if (photoUri.startsWith("file://")) {
                    try {
                        // Remover "file://" y decodificar caracteres URL-encoded
                        val uriSinProtocolo = photoUri.substring(7)
                        java.net.URLDecoder.decode(uriSinProtocolo, "UTF-8")
                    } catch (e: Exception) {
                        Log.e("MainViewModel", "Error decodificando URI: ${e.message}")
                        photoUri.substring(7) // Fallback sin decodificar
                    }
                } else {
                    photoUri
                }
                
                val archivoFoto = java.io.File(rutaArchivo)
                
                // Verificar que el archivo existe y tiene contenido
                if (!archivoFoto.exists() || archivoFoto.length() == 0L) {
                    _uiState.update {
                        it.copy(
                            error = "❌ Error: La foto no se guardó correctamente"
                        )
                    }
                    return@launch
                }

                // Obtener lote para crear entrada en base de datos
                val lote = repository.obtenerLotePorCodigo(codigoLote)
                if (lote == null) {
                    _uiState.update {
                        it.copy(
                            error = "❌ Error: Lote no encontrado: $codigoLote"
                        )
                    }
                    return@launch
                }

                // Generar código único para la foto
                val codigoFoto = repository.generarCodigoFoto(lote, tipo)
                
                // Crear objeto Foto
                val foto = Foto(
                    codigo = codigoFoto,
                    codigoLote = codigoLote,
                    tipo = tipo,
                    rutaArchivo = rutaArchivo,
                    coordenadaUTMNorte = latitude ?: 0.0,
                    coordenadaUTMEste = longitude ?: 0.0,
                    fechaCaptura = System.currentTimeMillis(),
                    horaCaptura = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
                    sincronizado = false
                )
                
                // Guardar foto en base de datos local
                try {
                    repository.insertarFoto(foto)
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error al guardar foto en BD: ${e.message}")
                    _uiState.update {
                        it.copy(
                            error = "❌ Error al guardar foto en base de datos: ${e.message}"
                        )
                    }
                    return@launch
                }

                // Intentar sincronizar automáticamente con Firebase
                sincronizarFotoAutomaticamente(foto)
                
                _uiState.update {
                    it.copy(
                        mensaje = "✅ Foto guardada exitosamente: $codigoFoto"
                    )
                }
                
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error al procesar foto: ${e.message}")
                _uiState.update {
                    it.copy(
                        error = "❌ Error al procesar foto: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Intenta sincronizar la foto automáticamente con Firebase
     */
    private suspend fun sincronizarFotoAutomaticamente(foto: Foto) {
        try {
            // Verificar conexión con Firebase
            val conexionOk = repository.verificarConexionFirebase()
            if (conexionOk.isSuccess) {
                val resultado = repository.sincronizarFoto(foto)
                if (resultado.isSuccess) {
                    Log.d("MainViewModel", "✅ Foto sincronizada automáticamente: ${foto.codigo}")
                } else {
                    Log.d("MainViewModel", "Sin conexión a Firebase - foto se sincronizará más tarde")
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error en sincronización automática: ${e.message}")
        }
    }
    
    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null, error = null) }
    }
    
    fun sincronizarFotosPendientes() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(sincronizando = true) }
                
                // Verificar conexión con Firebase
                val conexionOk = repository.verificarConexionFirebase()
                if (!conexionOk.isSuccess) {
                    Log.d("MainViewModel", "Sin conexión a Firebase - las fotos se sincronizarán más tarde")
                    _uiState.update { 
                        it.copy(
                            sincronizando = false,
                            mensaje = "ℹ️ Sin conexión a Firebase. Las fotos se sincronizarán automáticamente cuando haya conexión."
                        ) 
                    }
                    return@launch
                }
                
                // Obtener fotos pendientes
                val fotosPendientes = repository.obtenerFotos().first().filter { !it.sincronizado }
                
                if (fotosPendientes.isEmpty()) {
                    _uiState.update { 
                        it.copy(
                            sincronizando = false,
                            mensaje = "✅ Todas las fotos están sincronizadas"
                        ) 
                    }
                    return@launch
                }
                
                // Sincronizar fotos pendientes
                val resultado = repository.sincronizarFotosPendientes()
                
                if (resultado.isSuccess) {
                    val fotosSincronizadas = resultado.getOrNull() ?: 0
                    _uiState.update { 
                        it.copy(
                            sincronizando = false,
                            mensaje = "✅ $fotosSincronizadas fotos sincronizadas exitosamente"
                        ) 
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            sincronizando = false,
                            mensaje = "ℹ️ Las fotos se sincronizarán cuando la conexión sea más estable",
                            error = resultado.exceptionOrNull()?.message
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        sincronizando = false,
                        mensaje = "ℹ️ Las fotos se sincronizarán cuando haya conexión estable",
                        error = e.message
                    ) 
                }
            }
        }
    }
    
    fun verificarConexionFirebase() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                val resultado = repository.verificarConexionFirebase()
                
                if (resultado.isSuccess) {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            mensaje = "✅ Conexión con Firebase establecida correctamente"
                        ) 
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "❌ Error al verificar conexión: ${resultado.exceptionOrNull()?.message}"
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "❌ Error al verificar conexión: ${e.message}",
                    ) 
                }
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
    }
}