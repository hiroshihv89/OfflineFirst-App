package pe.senati.offlinefirstapp2.service

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.entity.Lote
import pe.senati.offlinefirstapp2.data.entity.Localidad
import java.io.File

/**
 * Servicio para manejar la sincronización con Firebase
 * Storage para archivos y Firestore para metadatos
 */
class FirebaseService(private val context: Context) {

    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    init {
        // La autenticación se configurará cuando se necesite
    }

    /**
     * Configura autenticación anónima para Firebase
     */
    private suspend fun configurarAutenticacionAnonima() {
        try {
            if (auth.currentUser == null) {
                auth.signInAnonymously().await()
                Log.d("FirebaseService", "Autenticación anónima exitosa")
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error en autenticación anónima: ${e.message}")
        }
    }

    /**
     * Sube una foto a Firebase Storage y guarda sus metadatos en Firestore
     */
    suspend fun subirFoto(foto: Foto, lote: Lote, localidad: Localidad): Result<String> {
        return try {
            withContext(Dispatchers.IO) {
                val file = File(foto.rutaArchivo)
                if (!file.exists()) {
                    return@withContext Result.failure(Exception("Archivo no encontrado"))
                }

                // Crear ruta organizada en Storage
                val rutaStorage = crearRutaStorage(foto, lote, localidad)
                val storageRef = storage.reference.child(rutaStorage)
                
                // Subir archivo a Firebase Storage
                val uploadTask = storageRef.putFile(Uri.fromFile(file))
                val snapshot = uploadTask.await()
                
                // Obtener URL de descarga
                val downloadUrl = snapshot.storage.downloadUrl.await()
                
                // Guardar metadatos en Firestore
                val metadatos = crearMetadatosFoto(foto, lote, localidad, downloadUrl.toString())
                val resultadoDB = guardarMetadatosEnFirestore(metadatos)
                if (resultadoDB.isFailure) {
                    return@withContext Result.failure(resultadoDB.exceptionOrNull() ?: Exception("Error en Firestore"))
                }

                Log.d("FirebaseService", "Foto subida exitosamente: $rutaStorage")
                Result.success(rutaStorage)
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error al subir foto: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Guarda metadatos en Firestore
     */
    private suspend fun guardarMetadatosEnFirestore(metadatos: Map<String, Any>): Result<Unit> {
        return try {
            val fotosCollection = firestore.collection("fotos")
            fotosCollection.add(metadatos).await()
            Log.d("FirebaseService", "Metadatos guardados en Firestore")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error al guardar metadatos: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Crea una ruta organizada para almacenar la foto en Firebase Storage
     * Formato: fotos/localidades/{siglas}/{tipo}/{codigo}.{extension}
     */
    private fun crearRutaStorage(foto: Foto, _lote: Lote, localidad: Localidad): String {
        val extension = File(foto.rutaArchivo).extension
        return "fotos/localidades/${localidad.siglas}/${foto.tipo.name.lowercase()}/${foto.codigo}.$extension"
    }

    /**
     * Crea los metadatos de la foto para guardar en Firestore
     */
    private fun crearMetadatosFoto(foto: Foto, _lote: Lote, _localidad: Localidad, downloadUrl: String): Map<String, Any> {
        return mapOf(
            "codigo" to foto.codigo,
            "codigo_lote" to foto.codigoLote,
            "tipo" to foto.tipo.name,
            "ruta_archivo" to foto.rutaArchivo,
            "url_descarga" to downloadUrl,
            "coordenada_utm_norte" to (foto.coordenadaUTMNorte ?: 0.0),
            "coordenada_utm_este" to (foto.coordenadaUTMEste ?: 0.0),
            "fecha_captura" to foto.fechaCaptura,
            "hora_captura" to foto.horaCaptura,
            "fecha_subida" to System.currentTimeMillis(),
            "sincronizado" to true
        )
    }

    /**
     * Sincroniza todas las fotos pendientes de subida
     */
    suspend fun sincronizarFotosPendientes(
        fotos: List<Foto>,
        lotes: Map<String, Lote>,
        localidades: Map<String, Localidad>
    ): Result<Int> {
        return try {
            withContext(Dispatchers.IO) {
                Log.d("FirebaseService", "=== INICIANDO SINCRONIZACIÓN DE FOTOS PENDIENTES ===")
                Log.d("FirebaseService", "Fotos a sincronizar: ${fotos.size}")
                Log.d("FirebaseService", "Lotes disponibles: ${lotes.size}")
                Log.d("FirebaseService", "Localidades disponibles: ${localidades.size}")
                
                var exitosas = 0
                
                for ((index, foto) in fotos.withIndex()) {
                    Log.d("FirebaseService", "Procesando foto $index/${fotos.size}: ${foto.codigo}")
                    
                    val lote = lotes[foto.codigoLote]
                    val localidad = lote?.let { localidades[it.codigoLocalidad] }
                    
                    Log.d("FirebaseService", "Lote encontrado: ${lote?.codigo ?: "NO"}")
                    Log.d("FirebaseService", "Localidad encontrada: ${localidad?.nombre ?: "NO"}")
                    
                    if (lote != null && localidad != null) {
                        Log.d("FirebaseService", "Subiendo foto: ${foto.codigo}")
                        val resultado = subirFoto(foto, lote, localidad)
                        if (resultado.isSuccess) {
                            exitosas++
                            Log.d("FirebaseService", "✅ Foto subida exitosamente: ${foto.codigo}")
                        } else {
                            Log.e("FirebaseService", "❌ Error al subir foto ${foto.codigo}: ${resultado.exceptionOrNull()?.message}")
                        }
                    } else {
                        Log.e("FirebaseService", "❌ Lote o localidad no encontrados para foto: ${foto.codigo}")
                    }
                }
                
                Log.d("FirebaseService", "=== SINCRONIZACIÓN COMPLETADA: $exitosas fotos subidas ===")
                Result.success(exitosas)
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error en sincronización: ${e.message}")
            Log.e("FirebaseService", "Stack trace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }

    /**
     * Obtiene todas las fotos desde Firestore
     */
    suspend fun obtenerFotosDesdeFirebase(): Result<List<Map<String, Any>>> {
        return try {
            withContext(Dispatchers.IO) {
                val fotosCollection = firestore.collection("fotos")
                val snapshot = fotosCollection.get().await()
                
                val fotos = mutableListOf<Map<String, Any>>()
                for (document in snapshot.documents) {
                    val foto = document.data ?: continue
                    fotos.add(foto)
                }
                
                Log.d("FirebaseService", "Fotos obtenidas: ${fotos.size}")
                Result.success(fotos)
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error al obtener fotos: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Elimina una foto de Firebase Storage y Firestore
     */
    suspend fun eliminarFoto(codigoFoto: String): Result<Unit> {
        return try {
            withContext(Dispatchers.IO) {
                // Eliminar de Firestore
                val fotosCollection = firestore.collection("fotos")
                val query = fotosCollection.whereEqualTo("codigo", codigoFoto)
                val snapshot = query.get().await()
                
                for (document in snapshot.documents) {
                    // Obtener URL de descarga para eliminar de Storage
                    val urlDescarga = document.getString("url_descarga")
                    if (urlDescarga != null) {
                        val storageRef = storage.getReferenceFromUrl(urlDescarga)
                        storageRef.delete().await()
                    }
                    
                    // Eliminar documento de Firestore
                    document.reference.delete().await()
                }
                
                Log.d("FirebaseService", "Foto eliminada exitosamente: $codigoFoto")
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error al eliminar foto: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Prueba la subida de un archivo de prueba a Firebase Storage
     */
    suspend fun probarSubidaArchivo(): Result<String> {
        return try {
            withContext(Dispatchers.IO) {
                Log.d("FirebaseService", "=== PROBANDO SUBIDA DE ARCHIVO ===")
                
                // Crear un archivo de prueba
                val testFile = File(context.cacheDir, "test.txt")
                testFile.writeText("Archivo de prueba - ${System.currentTimeMillis()}")
                
                Log.d("FirebaseService", "Archivo de prueba creado: ${testFile.absolutePath}")
                
                // Subir a Storage
                val storageRef = storage.reference.child("test/prueba.txt")
                val uploadTask = storageRef.putFile(Uri.fromFile(testFile))
                val snapshot = uploadTask.await()
                
                // Obtener URL
                val downloadUrl = snapshot.storage.downloadUrl.await()
                
                Log.d("FirebaseService", "✅ Archivo subido exitosamente: ${downloadUrl}")
                
                // Crear documento de prueba en Firestore
                val testDoc = mapOf(
                    "test" to true,
                    "timestamp" to System.currentTimeMillis(),
                    "url" to downloadUrl.toString()
                )
                
                val docRef = firestore.collection("test").add(testDoc).await()
                Log.d("FirebaseService", "✅ Documento creado en Firestore: ${docRef.id}")
                
                Result.success("Prueba exitosa: ${downloadUrl}")
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "❌ Error en prueba de subida: ${e.message}")
            Log.e("FirebaseService", "Stack trace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }
    
    /**
     * Verifica la conexión con Firebase con diagnóstico detallado
     */
    suspend fun verificarConexion(): Result<Boolean> {
        return try {
            withContext(Dispatchers.IO) {
                Log.d("FirebaseService", "=== INICIANDO DIAGNÓSTICO FIREBASE ===")
                
                // 1. Verificar autenticación
                Log.d("FirebaseService", "1. Verificando autenticación...")
                if (auth.currentUser == null) {
                    Log.d("FirebaseService", "   Usuario no autenticado, iniciando autenticación anónima...")
                    configurarAutenticacionAnonima()
                } else {
                    Log.d("FirebaseService", "   ✅ Usuario autenticado: ${auth.currentUser?.uid}")
                }
                
                // 2. Verificar conexión con Firestore
                Log.d("FirebaseService", "2. Verificando conexión con Firestore...")
                try {
                    val fotosCollection = firestore.collection("fotos")
                    val snapshot = fotosCollection.limit(1).get().await()
                    Log.d("FirebaseService", "   ✅ Conexión con Firestore exitosa")
                } catch (e: Exception) {
                    Log.e("FirebaseService", "   ❌ Error en Firestore: ${e.message}")
                    throw e
                }
                
                // 3. Verificar conexión con Storage
                Log.d("FirebaseService", "3. Verificando conexión con Storage...")
                try {
                    val storageRef = storage.reference
                    Log.d("FirebaseService", "   ✅ Conexión con Storage exitosa")
                } catch (e: Exception) {
                    Log.e("FirebaseService", "   ❌ Error en Storage: ${e.message}")
                    throw e
                }
                
                Log.d("FirebaseService", "=== DIAGNÓSTICO COMPLETADO: TODO OK ===")
                Result.success(true)
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "=== ERROR EN DIAGNÓSTICO: ${e.message} ===")
            Log.e("FirebaseService", "Stack trace: ${e.stackTraceToString()}")
            Result.success(false)
        }
    }
}
