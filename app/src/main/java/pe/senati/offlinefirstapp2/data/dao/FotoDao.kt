package pe.senati.offlinefirstapp2.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.entity.TipoFoto

@Dao
interface FotoDao {
    @Query("SELECT * FROM fotos ORDER BY fechaCaptura DESC")
    fun obtenerTodas(): Flow<List<Foto>>
    
    @Query("SELECT * FROM fotos WHERE codigoLote = :codigoLote ORDER BY fechaCaptura DESC")
    fun obtenerPorLote(codigoLote: String): Flow<List<Foto>>
    
    @Query("SELECT * FROM fotos WHERE tipo = :tipo ORDER BY fechaCaptura DESC")
    fun obtenerPorTipo(tipo: TipoFoto): Flow<List<Foto>>
    
    @Query("SELECT * FROM fotos WHERE codigo = :codigo")
    suspend fun obtenerPorCodigo(codigo: String): Foto?
    
    @Query("SELECT * FROM fotos WHERE sincronizado = 0")
    suspend fun obtenerNoSincronizadas(): List<Foto>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(foto: Foto)
    
    @Update
    suspend fun actualizar(foto: Foto)
    
    @Delete
    suspend fun eliminar(foto: Foto)
    
    @Query("UPDATE fotos SET sincronizado = 1 WHERE codigo = :codigo")
    suspend fun marcarSincronizada(codigo: String)
    
    @Query("UPDATE fotos SET sincronizado = 0")
    suspend fun marcarTodasComoNoSincronizadas()
    
    @Query("SELECT COUNT(*) FROM fotos WHERE codigoLote = :codigoLote AND tipo = :tipo")
    suspend fun contarPorLoteYTipo(codigoLote: String, tipo: TipoFoto): Int
}

