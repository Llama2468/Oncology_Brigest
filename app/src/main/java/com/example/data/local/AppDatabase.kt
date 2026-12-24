package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.TumourStreamCatalog

@Database(
    entities = [ArticleEntity::class, TopicEntity::class, AuditEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun digestDao(): DigestDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        val defaultTopics: List<TopicEntity> = TumourStreamCatalog.streams.map { stream ->
            TopicEntity(
                slug = stream.slug,
                name = stream.name,
                shortName = stream.shortName,
                query = stream.broadQuery,
                description = stream.description,
                isBuiltIn = true,
                sortOrder = stream.sortOrder,
                maxResults = 30,
            )
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oncodigest_v1.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
