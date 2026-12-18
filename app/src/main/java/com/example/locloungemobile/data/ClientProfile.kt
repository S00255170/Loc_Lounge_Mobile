package com.example.locloungemobile.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Only one profile row is ever stored, so the id is always 1
@Entity(tableName = "client_profile")
data class ClientProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val phone: String,
    val themeMode: String = THEME_SYSTEM,
    val tidyUpEnabled: Boolean = true,
    val keepPastMonths: Int = 6
) {
    companion object {
        const val THEME_SYSTEM = "SYSTEM"
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"
    }
}
