// Room entity representing scam types (S1 to S9) as defined in Gabay_Database.sql.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ScamType")
data class ScamTypeEntity(
    @PrimaryKey(autoGenerate = true)
    val scamTypeId: Long = 0,
    val code: String,
    val description: String
)
