package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val slug: String,
    val name: String,
    val shortName: String,
    val query: String,
    val description: String,
    val isBuiltIn: Boolean = true,
    val sortOrder: Int = 0,
    val lastSyncedAt: Long = 0L,
    val lastSyncCount: Int = 0,
    val maxResults: Int = 15,
)
