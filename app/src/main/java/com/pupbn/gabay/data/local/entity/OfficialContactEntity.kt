// Room entity representing official contacts (Banks, EWallets, Agencies) with verification status.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "OfficialContact")
data class OfficialContactEntity(
    @PrimaryKey(autoGenerate = true)
    val contactId: Long = 0,
    val name: String,
    val category: String, // Bank, EWallet, Agency
    val phoneNumber: String,
    val sourceUrl: String,
    val verifiedOn: String,
    val isVerified: Boolean = false,
    val isActive: Boolean = true
)
