package pe.senati.offlinefirstapp2.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pe.senati.offlinefirstapp2.data.entity.Localidad

@Dao
interface LocalidadDao {
    @Query("SELECT * FROM localidades ORDER BY nombre ASC")
    fun obtenerTodas(): Flow<List<Localidad>>
    
    @Query("SELECT * FROM localidades ORDER BY nombre ASC")
    suspend fun obtenerTodasSync(): List<Localidad>
    
    @Query("SELECT * FROM localidades WHERE codigo = :codigo")
    suspend fun obtenerPorCodigo(codigo: String): Localidad?
    
    @Query("SELECT * FROM localidades WHERE sincronizado = 0")
    suspend fun obtenerNoSincronizadas(): List<Localidad>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(localidad: Localidad)
    
    @Update
    suspend fun actualizar(localidad: Localidad)
    
    @Delete
    suspend fun eliminar(localidad: Localidad)
    
    @Query("UPDATE localidades SET sincronizado = 1 WHERE codigo = :codigo")
    suspend fun marcarSincronizada(codigo: String)
}

