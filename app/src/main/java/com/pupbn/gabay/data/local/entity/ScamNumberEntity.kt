// Room entity representing known scam phone numbers.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ScamNumber")
data class ScamNumberEntity(
    @PrimaryKey(autoGenerate = true)
    val scamNumberId: Long = 0,
    val phoneNumber: String,
    val note: String?,
    val isActive: Boolean = true
)
