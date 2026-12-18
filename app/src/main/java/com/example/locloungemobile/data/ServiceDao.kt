package com.example.locloungemobile.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY sortOrder")
    fun getAll(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE id = :id")
    fun getById(id: Long): Flow<Service?>

    @Query("SELECT COUNT(*) FROM services")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(services: List<Service>)
}
