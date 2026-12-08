package com.blitzlabx.hatseqr.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val rawValue: String,
    val scanType: String,
    val timestampMillis: Long
)
