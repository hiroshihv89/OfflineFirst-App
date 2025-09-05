package pe.senati.offlinefirstapp2.data.repository

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import pe.senati.offlinefirstapp2.data.dao.LocalidadDao
import pe.senati.offlinefirstapp2.data.dao.LoteDao
import pe.senati.offlinefirstapp2.data.dao.FotoDao
import pe.senati.offlinefirstapp2.data.entity.Localidad
import pe.senati.offlinefirstapp2.data.entity.Lote
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.entity.TipoFoto
import pe.senati.offlinefirstapp2.service.FirebaseService
import java.util.*

class PriconsaRepository(
    private val localidadDao: LocalidadDao,
    private val loteDao: LoteDao,
    private val fotoDao: FotoDao,
    private val firebaseService: FirebaseService
) {
    
    // ===== OPERACIONES CON LOCALIDADES =====
    
    fun obtenerLocalidades(): Flow<List<Localidad>> = localidadDao.obtenerTodas()
    
    suspend fun insertarLocalidad(localidad: Localidad) {
        localidadDao.insertar(localidad)
    }
    
    suspend fun eliminarLocalidad(localidad: Localidad) {
        localidadDao.eliminar(localidad)
    }
    
    // ===== OPERACIONES CON LOTES =====
    
    fun obtenerLotes(): Flow<List<Lote>> = loteDao.obtenerTodos()
    
    fun obtenerLotesPorLocalidad(codigoLocalidad: String): Flow<List<Lote>> = 
        loteDao.obtenerPorLocalidad(codigoLocalidad)
    
    suspend fun insertarLote(lote: Lote) {
        loteDao.insertar(lote)
    }
    
    suspend fun eliminarLote(lote: Lote) {
        loteDao.eliminar(lote)
    }
    
    suspend fun obtenerLotePorCodigo(codigo: String): Lote? = loteDao.obtenerPorCodigo(codigo)
    
    suspend fun obtenerLocalidadPorCodigo(codigo: String): Localidad? = localidadDao.obtenerPorCodigo(codigo)
    
    suspend fun obtenerSiguienteNumeroLote(codigoLocalidad: String): Int = 
        loteDao.obtenerSiguienteNumeroLote(codigoLocalidad)
    
    // ===== OPERACIONES CON FOTOS =====
    
    fun obtenerFotos(): Flow<List<Foto>> = fotoDao.obtenerTodas()
    
    fun obtenerFotosPorLote(codigoLote: String): Flow<List<Foto>> = fotoDao.obtenerPorLote(codigoLote)
    
    suspend fun insertarFoto(foto: Foto) {
        fotoDao.insertar(foto)
    }
    
    suspend fun eliminarFoto(foto: Foto) {
        fotoDao.eliminar(foto)
    }
    
    suspend fun obtenerFotoPorCodigo(codigo: String): Foto? = fotoDao.obtenerPorCodigo(codigo)
    
    suspend fun contarFotosPorLoteYTipo(codigoLote: String, tipo: TipoFoto): Int = 
        fotoDao.contarPorLoteYTipo(codigoLote, tipo)
    
    // ===== GENERACIÓN DE CÓDIGOS =====
    
    /**
     * Genera un código único para una foto basado en el lote y tipo
     */
    suspend fun generarCodigoFoto(lote: Lote, tipo: TipoFoto): String {
        val localidad = localidadDao.obtenerPorCodigo(lote.codigoLocalidad)
        val siglas = localidad?.siglas ?: "UNK"
        
        return when (tipo) {
            TipoFoto.FACHADA -> "$siglas L${lote.numeroConsecutivo}-1"
            TipoFoto.PANORAMICA_LOCALIDAD -> "$siglas L${lote.numeroConsecutivo}-2"
            TipoFoto.PANORAMICA_FACHADA -> "$siglas L${lote.numeroConsecutivo}-3"
        }
    }
    
    /**
     * Genera un lote automático con nombre y código único
     */
    suspend fun generarLoteAutomatico(localidad: Localidad, tipoFoto: Int = 1): Lote {
        val numeroConsecutivo = loteDao.obtenerSiguienteNumeroConsecutivo(localidad.codigo)
        val codigo = "${localidad.siglas} L$numeroConsecutivo"
        val nombre = "Lote $numeroConsecutivo"
        
        return Lote(
            codigo = codigo,
            codigoLocalidad = localidad.codigo,
            nombre = nombre,
            numeroConsecutivo = numeroConsecutivo,
            tipoFoto = tipoFoto
        )
    }
    
    // ===== SINCRONIZACIÓN CON FIREBASE =====
    
    /**
     * Sincroniza una foto específica con Firebase
     */
    suspend fun sincronizarFoto(foto: Foto): Result<String> {
        val lote = loteDao.obtenerPorCodigo(foto.codigoLote)
        val localidad = lote?.let { localidadDao.obtenerPorCodigo(it.codigoLocalidad) }
        
        if (lote == null || localidad == null) {
            return Result.failure(Exception("Lote o localidad no encontrados"))
        }
        
        val resultado = firebaseService.subirFoto(foto, lote, localidad)
        
        if (resultado.isSuccess) {
            fotoDao.marcarSincronizada(foto.codigo)
        }
        
        return resultado
    }
    
    /**
     * Sincroniza todas las fotos pendientes de subida
     */
    suspend fun sincronizarFotosPendientes(): Result<Int> {
        return try {
            val fotosPendientes = fotoDao.obtenerNoSincronizadas()
            Log.d("PriconsaRepository", "Fotos pendientes obtenidas: ${fotosPendientes.size}")
            
            val lotes = loteDao.obtenerTodosSync().associateBy { it.codigo }
            Log.d("PriconsaRepository", "Lotes obtenidos: ${lotes.size}")
            
            val localidades = localidadDao.obtenerTodasSync().associateBy { it.codigo }
            Log.d("PriconsaRepository", "Localidades obtenidas: ${localidades.size}")
            
            Log.d("PriconsaRepository", "Llamando a firebaseService.sincronizarFotosPendientes")
            val resultado = firebaseService.sincronizarFotosPendientes(fotosPendientes, lotes, localidades)
            Log.d("PriconsaRepository", "Resultado de Firebase: ${resultado.isSuccess}")
            
            resultado
        } catch (e: Exception) {
            Log.e("PriconsaRepository", "Error en sincronizarFotosPendientes: ${e.message}")
            Log.e("PriconsaRepository", "Stack trace: ${e.stackTraceToString()}")
            Result.failure(e)
        }
    }
    
    /**
     * Obtiene fotos desde Firebase
     */
    suspend fun obtenerFotosDesdeFirebase(): Result<List<Map<String, Any>>> {
        return firebaseService.obtenerFotosDesdeFirebase()
    }
    
    /**
     * Elimina una foto de Firebase
     */
    suspend fun eliminarFotoDeFirebase(codigoFoto: String): Result<Unit> {
        return firebaseService.eliminarFoto(codigoFoto)
    }
    
    /**
     * Prueba la subida de un archivo de prueba
     */
    suspend fun probarSubidaArchivo(): Result<String> {
        return firebaseService.probarSubidaArchivo()
    }
    
    /**
     * Verifica la conexión con Firebase
     */
    suspend fun verificarConexionFirebase(): Result<Boolean> {
        return firebaseService.verificarConexion()
    }
    
    /**
     * Marca todas las fotos como no sincronizadas para forzar la sincronización
     */
    suspend fun marcarTodasLasFotosComoNoSincronizadas() {
        fotoDao.marcarTodasComoNoSincronizadas()
    }
    
    /**
     * Obtiene fotos pendientes de sincronización
     */
    suspend fun obtenerFotosPendientes(): List<Foto> = fotoDao.obtenerNoSincronizadas()
}

