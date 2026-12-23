package com.flexiblesoftware.wscode.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recent_files")
data class RecentFileEntity(
    @PrimaryKey val pathOrUri: String,
    val name: String,
    val isContentUri: Boolean,
    val lastOpenedMs: Long
)

@Dao
interface RecentFileDao {
    @Query("SELECT * FROM recent_files ORDER BY lastOpenedMs DESC LIMIT 20")
    fun observeRecent(): Flow<List<RecentFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentFileEntity)

    @Query("DELETE FROM recent_files WHERE pathOrUri = :pathOrUri")
    suspend fun remove(pathOrUri: String)
}

@Database(entities = [RecentFileEntity::class], version = 1, exportSchema = false)
abstract class LocalDriveDatabase : RoomDatabase() {
    abstract fun recentFileDao(): RecentFileDao

    companion object {
        @Volatile
        private var instance: LocalDriveDatabase? = null

        fun get(context: Context): LocalDriveDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalDriveDatabase::class.java,
                    "localdrive_editor.db"
                ).build().also { instance = it }
            }
        }
    }
}
