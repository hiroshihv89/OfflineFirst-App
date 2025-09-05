package pe.senati.offlinefirstapp2.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

enum class TipoFoto {
    PANORAMICA_LOCALIDAD,
    FACHADA,
    PANORAMICA_FACHADA
}

@Entity(
    tableName = "fotos",
    foreignKeys = [
        ForeignKey(
            entity = Lote::class,
            parentColumns = ["codigo"],
            childColumns = ["codigoLote"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Foto(
    @PrimaryKey val codigo: String,
    val codigoLote: String,
    val tipo: TipoFoto,
    val rutaArchivo: String,
    val coordenadaUTMNorte: Double? = null,
    val coordenadaUTMEste: Double? = null,
    val fechaCaptura: Long = System.currentTimeMillis(),
    val horaCaptura: String,
    val sincronizado: Boolean = false
)

