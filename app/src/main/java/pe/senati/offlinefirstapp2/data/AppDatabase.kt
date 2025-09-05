package pe.senati.offlinefirstapp2.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import pe.senati.offlinefirstapp2.data.dao.LocalidadDao
import pe.senati.offlinefirstapp2.data.dao.LoteDao
import pe.senati.offlinefirstapp2.data.dao.FotoDao
import pe.senati.offlinefirstapp2.data.entity.Localidad
import pe.senati.offlinefirstapp2.data.entity.Lote
import pe.senati.offlinefirstapp2.data.entity.Foto
import pe.senati.offlinefirstapp2.data.converter.Converters

@Database(
    entities = [Localidad::class, Lote::class, Foto::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun localidadDao(): LocalidadDao
    abstract fun loteDao(): LoteDao
    abstract fun fotoDao(): FotoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "priconsa_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

