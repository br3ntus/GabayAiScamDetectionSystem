// Room entity for logging check counts (no message text stored per FR-18).
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "CheckLog")
data class CheckCountEntity(
    @PrimaryKey(autoGenerate = true)
    val checkId: Long = 0,
    val checkType: String, // Message, Number
    val result: String, // MukhangAyos, MagIngat, Scam, WalangRecord
    val layer: String, // Rules, AI, NumberList
    val checkedAt: String,
    val isSynced: Boolean = false
)
