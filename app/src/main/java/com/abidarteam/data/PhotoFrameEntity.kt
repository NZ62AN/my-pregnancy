package com.abidarteam.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photo_frames")
data class PhotoFrameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val filePath: String,
    val captureTimestamp: Long,
    val gYear: Int,
    val gMonth: Int,
    val gDay: Int,
    val weekNumber: Int,
    val dayRemainder: Int,
    val note: String = ""
)
