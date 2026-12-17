// Data Access Object for querying scam numbers, patterns, official contacts, guides, and check logs.
package com.pupbn.gabay.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pupbn.gabay.data.local.entity.*

@Dao
interface ScamDao {
    @Query("SELECT * FROM ScamNumber WHERE phoneNumber = :num AND isActive = 1")
    suspend fun getScamNumber(num: String): ScamNumberEntity?

    @Query("SELECT p.*, t.code AS scamCode FROM ScamPattern p LEFT JOIN ScamType t ON t.scamTypeId = p.scamTypeId WHERE p.isActive = 1")
    suspend fun getAllActivePatterns(): List<ScamPatternEntity>

    @Query("SELECT * FROM OfficialContact WHERE isActive = 1 ORDER BY category, name")
    suspend fun getAllOfficialContacts(): List<OfficialContactEntity>

    @Query("SELECT g.title, g.guideType, g.footerNote, s.stepNo, s.instruction, s.sourceUrl FROM Guide g JOIN GuideStep s ON s.guideId = g.guideId WHERE g.guideType = :guideType ORDER BY s.stepNo")
    suspend fun getGuideSteps(guideType: String): List<GuideStepInfo>

    @Query("SELECT scamTypeId FROM ScamType WHERE code = :code")
    suspend fun getScamTypeId(code: String): Long?

    @Query("DELETE FROM ScamNumber WHERE remoteId NOT IN (:activeIds) OR remoteId IS NULL")
    suspend fun deleteScamNumbersNotIn(activeIds: List<String>)

    @Query("DELETE FROM ScamNumber")
    suspend fun deleteAllScamNumbers()

    @Query("DELETE FROM OfficialContact WHERE remoteId NOT IN (:activeIds) OR remoteId IS NULL")
    suspend fun deleteOfficialContactsNotIn(activeIds: List<String>)

    @Query("DELETE FROM OfficialContact")
    suspend fun deleteAllOfficialContacts()

    @Query("DELETE FROM ScamPattern WHERE remoteId NOT IN (:activeIds) OR remoteId IS NULL")
    suspend fun deleteScamPatternsNotIn(activeIds: List<String>)

    @Query("DELETE FROM ScamPattern")
    suspend fun deleteAllScamPatterns()

    @Query("DELETE FROM GuideStep WHERE guideId IN (SELECT guideId FROM Guide WHERE guideType = :guideType)")
    suspend fun clearGuideStepsForGuide(guideType: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckLog(log: CheckCountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScamNumber(number: ScamNumberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfficialContact(contact: OfficialContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScamPattern(pattern: ScamPatternEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScamType(type: ScamTypeEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScamNumber(number: ScamNumberEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScamPattern(pattern: ScamPatternEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOfficialContact(contact: OfficialContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGuide(guide: GuideEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGuideStep(step: GuideStepEntity): Long
}

data class GuideStepInfo(
    val title: String,
    val guideType: String,
    val footerNote: String?,
    val stepNo: Int,
    val instruction: String,
    val sourceUrl: String?
)
