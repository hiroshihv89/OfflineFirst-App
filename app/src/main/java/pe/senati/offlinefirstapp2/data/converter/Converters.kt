package pe.senati.offlinefirstapp2.data.converter

import androidx.room.TypeConverter
import pe.senati.offlinefirstapp2.data.entity.TipoFoto

class Converters {
    @TypeConverter
    fun fromTipoFoto(tipo: TipoFoto): String {
        return tipo.name
    }

    @TypeConverter
    fun toTipoFoto(tipo: String): TipoFoto {
        return TipoFoto.valueOf(tipo)
    }
}

