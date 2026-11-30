// Room entity representing steps for report and block guides.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "GuideStep")
data class GuideStepEntity(
    @PrimaryKey(autoGenerate = true)
    val stepId: Long = 0,
    val guideId: Long,
    val stepNo: Int,
    val instruction: String,
    val imagePath: String? = null,
    val sourceUrl: String? = null
)
