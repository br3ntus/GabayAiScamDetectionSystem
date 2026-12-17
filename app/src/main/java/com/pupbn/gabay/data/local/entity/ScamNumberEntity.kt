// Room entity representing known scam phone numbers with nullable remoteId for stable Firestore document ID sync mapping.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ScamNumber",
    indices = [Index(value = ["remoteId"], unique = true)]
)
data class ScamNumberEntity(
    @PrimaryKey(autoGenerate = true)
    val scamNumberId: Long = 0,
    val remoteId: String? = null,
    val phoneNumber: String,
    val note: String?,
    val isActive: Boolean = true
)
