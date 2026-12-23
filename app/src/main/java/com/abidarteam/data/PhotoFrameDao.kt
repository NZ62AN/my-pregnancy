package com.abidarteam.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoFrameDao {
    @Query("SELECT * FROM photo_frames ORDER BY gYear ASC, gMonth ASC, gDay ASC, captureTimestamp ASC")
    fun getAllFramesChronological(): Flow<List<PhotoFrameEntity>>

    @Query("SELECT * FROM photo_frames ORDER BY gYear ASC, gMonth ASC, gDay ASC, captureTimestamp ASC")
    suspend fun getAllFramesSnapshot(): List<PhotoFrameEntity>

    @Query("SELECT * FROM photo_frames ORDER BY gYear DESC, gMonth DESC, gDay DESC, captureTimestamp DESC LIMIT 1")
    fun getLatestFrame(): Flow<PhotoFrameEntity?>

    @Query("SELECT * FROM photo_frames ORDER BY gYear DESC, gMonth DESC, gDay DESC, captureTimestamp DESC LIMIT 1")
    suspend fun getLatestFrameSnapshot(): PhotoFrameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFrame(frame: PhotoFrameEntity): Long

    @Update
    suspend fun updateFrame(frame: PhotoFrameEntity)

    @Delete
    suspend fun deleteFrame(frame: PhotoFrameEntity)

    @Query("DELETE FROM photo_frames WHERE id = :id")
    suspend fun deleteById(id: Long)
}
