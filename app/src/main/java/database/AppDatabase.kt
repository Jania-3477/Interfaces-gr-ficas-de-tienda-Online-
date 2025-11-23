package com.proyectocontextualizacion.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.proyectocontextualizacion.app.data.dao.ProductDao
import com.proyectocontextualizacion.app.data.dao.UserDao
import com.proyectocontextualizacion.app.data.model.Product
import com.proyectocontextualizacion.app.data.model.User


@Database(entities = [User::class, Product::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao

    companion object {
        // @Volatile asegura que la instancia sea siempre la más actualizada
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // synchronized previene que dos hilos creen la instancia al mismo tiempo
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration() // Útil para desarrollo, borra y recrea la BD si el schema cambia
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
