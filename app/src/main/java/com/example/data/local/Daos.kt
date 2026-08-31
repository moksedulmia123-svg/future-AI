package com.example.data.local

import androidx.room.*
import com.example.data.model.CoinCategory
import com.example.data.model.CoinTransactionEntity
import com.example.data.model.GenerationEntity
import com.example.data.model.GenerationType
import kotlinx.coroutines.flow.Flow

@Dao
interface GenerationDao {
    @Query("SELECT * FROM generations ORDER BY createdAt DESC")
    fun getAllGenerations(): Flow<List<GenerationEntity>>

    @Query("SELECT * FROM generations WHERE type = :type ORDER BY createdAt DESC")
    fun getGenerationsByType(type: GenerationType): Flow<List<GenerationEntity>>

    @Query("SELECT * FROM generations WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavorites(): Flow<List<GenerationEntity>>

    @Query("SELECT * FROM generations WHERE id = :id")
    suspend fun getGenerationById(id: String): GenerationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneration(generation: GenerationEntity)

    @Update
    suspend fun updateGeneration(generation: GenerationEntity)

    @Query("UPDATE generations SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM generations WHERE id = :id")
    suspend fun deleteGeneration(id: String)

    @Query("SELECT COUNT(*) FROM generations WHERE type = :type")
    fun getCountByType(type: GenerationType): Flow<Int>

    @Query("SELECT COUNT(*) FROM generations")
    fun getTotalGenerationsCount(): Flow<Int>
}

@Dao
interface CoinDao {
    @Query("SELECT * FROM coin_transactions ORDER BY createdAt DESC")
    fun getAllTransactions(): Flow<List<CoinTransactionEntity>>

    @Query("SELECT * FROM coin_transactions WHERE category = :category ORDER BY createdAt DESC")
    fun getTransactionsByCategory(category: CoinCategory): Flow<List<CoinTransactionEntity>>

    @Query("SELECT * FROM coin_transactions ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int = 10): Flow<List<CoinTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CoinTransactionEntity)

    @Query("SELECT SUM(amount) FROM coin_transactions WHERE amount > 0 AND category = 'BONUS'")
    fun getTotalBonusCoins(): Flow<Int?>

    @Query("SELECT SUM(amount) FROM coin_transactions WHERE amount > 0 AND category = 'EARNED'")
    fun getTotalEarnedCoins(): Flow<Int?>

    @Query("SELECT SUM(amount) FROM coin_transactions WHERE amount < 0")
    fun getTotalSpentCoins(): Flow<Int?>

    @Query("DELETE FROM coin_transactions")
    suspend fun clearAllTransactions()
}

