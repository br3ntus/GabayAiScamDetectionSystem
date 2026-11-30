// Room entity representing scam patterns (keyword, domain, regex) for rules layer matching.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ScamPattern")
data class ScamPatternEntity(
    @PrimaryKey(autoGenerate = true)
    val patternId: Long = 0,
    val scamTypeId: Long?,
    val patternType: String, // keyword, domain, regex
    val patternText: String,
    val severity: Int = 1,
    val reasonFil: String?,
    val isActive: Boolean = true
)
