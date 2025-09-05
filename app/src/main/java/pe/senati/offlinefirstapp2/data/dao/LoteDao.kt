package pe.senati.offlinefirstapp2.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pe.senati.offlinefirstapp2.data.entity.Lote

@Dao
interface LoteDao {
    @Query("SELECT * FROM lotes ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<Lote>>
    
    @Query("SELECT * FROM lotes ORDER BY nombre ASC")
    suspend fun obtenerTodosSync(): List<Lote>
    
    @Query("SELECT * FROM lotes WHERE codigoLocalidad = :codigoLocalidad ORDER BY numeroConsecutivo ASC")
    fun obtenerPorLocalidad(codigoLocalidad: String): Flow<List<Lote>>
    
    @Query("SELECT * FROM lotes WHERE codigoLocalidad = :codigoLocalidad AND tipoFoto = :tipoFoto ORDER BY numeroConsecutivo ASC")
    fun obtenerPorLocalidadYTipo(codigoLocalidad: String, tipoFoto: Int): Flow<List<Lote>>
    
    @Query("SELECT * FROM lotes WHERE codigo = :codigo")
    suspend fun obtenerPorCodigo(codigo: String): Lote?
    
    @Query("SELECT * FROM lotes WHERE sincronizado = 0")
    suspend fun obtenerNoSincronizados(): List<Lote>
    
    @Query("SELECT COALESCE(MAX(numeroConsecutivo), 0) + 1 FROM lotes WHERE codigoLocalidad = :codigoLocalidad")
    suspend fun obtenerSiguienteNumeroConsecutivo(codigoLocalidad: String): Int
    
    @Query("SELECT COALESCE(MAX(numeroConsecutivo), 0) + 1 FROM lotes WHERE codigoLocalidad = :codigoLocalidad AND tipoFoto = :tipoFoto")
    suspend fun obtenerSiguienteNumeroConsecutivoPorTipo(codigoLocalidad: String, tipoFoto: Int): Int
    
    @Query("SELECT COALESCE(MAX(numeroConsecutivo), 0) + 1 FROM lotes WHERE codigoLocalidad = :codigoLocalidad")
    suspend fun obtenerSiguienteNumeroLote(codigoLocalidad: String): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(lote: Lote)
    
    @Update
    suspend fun actualizar(lote: Lote)
    
    @Delete
    suspend fun eliminar(lote: Lote)
    
    @Query("UPDATE lotes SET sincronizado = 1 WHERE codigo = :codigo")
    suspend fun marcarSincronizado(codigo: String)
    
    @Query("UPDATE lotes SET coordenadaUTMNorte = :norte, coordenadaUTMEste = :este WHERE codigo = :codigo")
    suspend fun actualizarCoordenadas(codigo: String, norte: Double, este: Double)
}

