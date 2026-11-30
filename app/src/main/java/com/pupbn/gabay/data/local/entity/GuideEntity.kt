// Room entity representing report and block guides with footer notes.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Guide")
data class GuideEntity(
    @PrimaryKey(autoGenerate = true)
    val guideId: Long = 0,
    val guideType: String, // Report, Block
    val title: String,
    val footerNote: String? = null
)
