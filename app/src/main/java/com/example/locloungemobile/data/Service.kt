package com.example.locloungemobile.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class Service(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val priceEuro: Int,
    val durationMinutes: Int,
    val description: String
)
