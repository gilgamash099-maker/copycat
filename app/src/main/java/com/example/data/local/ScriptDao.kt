package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScriptDao {
    @Query("SELECT * FROM saved_scripts ORDER BY createdAt DESC")
    fun getAllScripts(): Flow<List<ScriptEntity>>

    @Query("SELECT * FROM saved_scripts WHERE id = :id LIMIT 1")
    fun getScriptById(id: Long): Flow<ScriptEntity?>

    @Query("SELECT * FROM saved_scripts WHERE videoId = :videoId ORDER BY createdAt DESC LIMIT 1")
    suspend fun findByVideoId(videoId: String): ScriptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(script: ScriptEntity): Long

    @Query("DELETE FROM saved_scripts WHERE id = :id")
    suspend fun deleteScriptById(id: Long)

    @Query("DELETE FROM saved_scripts")
    suspend fun clearAll()
}
