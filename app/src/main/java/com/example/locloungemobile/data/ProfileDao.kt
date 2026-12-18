package com.example.locloungemobile.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM client_profile WHERE id = 1")
    fun get(): Flow<ClientProfile?>

    @Query("SELECT * FROM client_profile WHERE id = 1")
    suspend fun getOnce(): ClientProfile?

    @Upsert
    suspend fun save(profile: ClientProfile)
}
