// Room entity representing official contacts (Banks, EWallets, Agencies) with verification status and remoteId.
package com.pupbn.gabay.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "OfficialContact",
    indices = [Index(value = ["remoteId"], unique = true)]
)
data class OfficialContactEntity(
    @PrimaryKey(autoGenerate = true)
    val contactId: Long = 0,
    val remoteId: String? = null,
    val name: String,
    val category: String, // Bank, EWallet, Agency
    val phoneNumber: String,
    val sourceUrl: String,
    val verifiedOn: String,
    val isVerified: Boolean = false,
    val isActive: Boolean = true
)
