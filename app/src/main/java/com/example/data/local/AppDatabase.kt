package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.model.CoinCategory
import com.example.data.model.CoinTransactionEntity
import com.example.data.model.GenerationEntity
import com.example.data.model.GenerationStatus
import com.example.data.model.GenerationType

class Converters {
    @TypeConverter
    fun fromGenerationType(value: GenerationType?): String? = value?.name

    @TypeConverter
    fun toGenerationType(value: String?): GenerationType? = value?.let { 
        try { GenerationType.valueOf(it) } catch (e: Exception) { GenerationType.IMAGE }
    }

    @TypeConverter
    fun fromGenerationStatus(value: GenerationStatus?): String? = value?.name

    @TypeConverter
    fun toGenerationStatus(value: String?): GenerationStatus? = value?.let {
        try { GenerationStatus.valueOf(it) } catch (e: Exception) { GenerationStatus.COMPLETED }
    }

    @TypeConverter
    fun fromCoinCategory(value: CoinCategory?): String? = value?.name

    @TypeConverter
    fun toCoinCategory(value: String?): CoinCategory? = value?.let {
        try { CoinCategory.valueOf(it) } catch (e: Exception) { CoinCategory.SPENT }
    }
}

@Database(
    entities = [GenerationEntity::class, CoinTransactionEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun generationDao(): GenerationDao
    abstract fun coinDao(): CoinDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_real_studio.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

