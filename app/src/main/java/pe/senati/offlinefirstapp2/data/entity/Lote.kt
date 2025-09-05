package pe.senati.offlinefirstapp2.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lotes",
    foreignKeys = [
        ForeignKey(
            entity = Localidad::class,
            parentColumns = ["codigo"],
            childColumns = ["codigoLocalidad"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("codigoLocalidad")]
)
data class Lote(
    @PrimaryKey val codigo: String,
    val codigoLocalidad: String,
    val nombre: String? = null, // Ahora es opcional, se generará automáticamente
    val numeroConsecutivo: Int, // Nuevo campo para el número consecutivo
    val tipoFoto: Int = 1, // 1=Fachada, 2=Panorámica, 3=Panorámica de localidad
    val coordenadaUTMNorte: Double? = null,
    val coordenadaUTMEste: Double? = null,
    val fechaCreacion: Long = System.currentTimeMillis(),
    val sincronizado: Boolean = false
)

