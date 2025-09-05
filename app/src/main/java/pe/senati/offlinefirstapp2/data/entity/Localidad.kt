package pe.senati.offlinefirstapp2.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "localidades")
data class Localidad(
    @PrimaryKey val codigo: String,
    val nombre: String,
    val siglas: String,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val sincronizado: Boolean = false
)

