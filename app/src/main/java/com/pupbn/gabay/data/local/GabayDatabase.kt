// Room database instance for Gabay version 4 with exportSchema = true, migration 3->4 adding remoteId to OfficialContact and ScamPattern, and hasSyncedOnce seeding guard.
package com.pupbn.gabay.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pupbn.gabay.data.local.dao.ScamDao
import com.pupbn.gabay.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ScamTypeEntity::class,
        ScamNumberEntity::class,
        ScamPatternEntity::class,
        OfficialContactEntity::class,
        GuideEntity::class,
        GuideStepEntity::class,
        CheckCountEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class GabayDatabase : RoomDatabase() {
    abstract fun scamDao(): ScamDao

    companion object {
        @Volatile
        private var INSTANCE: GabayDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE ScamNumber ADD COLUMN remoteId TEXT")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_ScamNumber_remoteId ON ScamNumber(remoteId)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE OfficialContact ADD COLUMN remoteId TEXT")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_OfficialContact_remoteId ON OfficialContact(remoteId)")
                database.execSQL("ALTER TABLE ScamPattern ADD COLUMN remoteId TEXT")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_ScamPattern_remoteId ON ScamPattern(remoteId)")
            }
        }

        fun getDatabase(context: Context): GabayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GabayDatabase::class.java,
                    "gabay_db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(false)
                    .addCallback(GabayDatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedDatabaseIfEmpty(context: Context, dao: ScamDao) {
            val prefs = context.getSharedPreferences("gabay_prefs", Context.MODE_PRIVATE)
            if (prefs.getBoolean("has_synced_once", false)) return

            try {
                val existingContacts = dao.getAllOfficialContacts()
                if (existingContacts.isNotEmpty()) return

                // Scam Types S1, S2, S3, S5, S9
                val s1 = dao.insertScamType(ScamTypeEntity(code = "S1", description = "Text message with a link to click (prize, delivery)"))
                val s2 = dao.insertScamType(ScamTypeEntity(code = "S2", description = "Message from bank, GCash, or Maya about an account problem"))
                val s3 = dao.insertScamType(ScamTypeEntity(code = "S3", description = "Message asking for OTP or password"))
                val s5 = dao.insertScamType(ScamTypeEntity(code = "S5", description = "Message or call from a fake relative or friend asking for money"))
                val s9 = dao.insertScamType(ScamTypeEntity(code = "S9", description = "Fake romantic or friendly contact"))

                // Scam Patterns
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-1", scamTypeId = s3, patternType = "keyword", patternText = "OTP", severity = 3, reasonFil = "Humihingi ng OTP. Hindi ito hihingin ng totoong bangko."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-2", scamTypeId = s1, patternType = "keyword", patternText = "claim your prize", severity = 2, reasonFil = "Nagsasabing may premyo ka."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-3", scamTypeId = s1, patternType = "domain", patternText = "bit.ly", severity = 1, reasonFil = "Pinaikling link. Hindi makita kung saan papunta."))

                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-4", scamTypeId = s2, patternType = "keyword", patternText = "i-verify ang account", severity = 3, reasonFil = "Pinipilit kang i-verify ang account sa kahina-hinalang link."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-5", scamTypeId = s2, patternType = "keyword", patternText = "banned", severity = 2, reasonFil = "Nagbabalang maba-block o ma-suspend ang iyong account."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-6", scamTypeId = s1, patternType = "keyword", patternText = "congratulations", severity = 2, reasonFil = "Puro papuri at premyo na kadalasang panlilinlang."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-7", scamTypeId = s5, patternType = "keyword", patternText = "emergency", severity = 3, reasonFil = "Nagpapanggap na kamag-anak na may emergency para humingi ng pera."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-8", scamTypeId = s1, patternType = "keyword", patternText = "free money", severity = 3, reasonFil = "Nangangako ng libreng pera o ayuda kapalit ng impormasyon."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-9", scamTypeId = s3, patternType = "keyword", patternText = "password", severity = 3, reasonFil = "Humihingi ng password o MPIN."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-10", scamTypeId = s1, patternType = "domain", patternText = "tinyurl.com", severity = 1, reasonFil = "Pinaikling link na maaaring mapanganib."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-11", scamTypeId = s2, patternType = "keyword", patternText = "kuryente", severity = 2, reasonFil = "Nagbabalang maputulan ng kuryente."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-12", scamTypeId = s2, patternType = "keyword", patternText = "padala", severity = 2, reasonFil = "May isyu daw sa padala o package."))
                dao.insertScamPattern(ScamPatternEntity(remoteId = "pat-13", scamTypeId = s9, patternType = "keyword", patternText = "sugar daddy", severity = 3, reasonFil = "Kakaibang alok ng relasyon na may kapalit na pera."))

                // 8 Sample Scam Numbers (09000000001 to 09000000008)
                for (i in 1..8) {
                    dao.insertScamNumber(ScamNumberEntity(remoteId = "seed-$i", phoneNumber = "0900000000$i", note = "SAMPLE ONLY"))
                }

                // Official Contacts
                dao.insertOfficialContact(OfficialContactEntity(remoteId = "con-1", name = "Hotline 1326 (CICC)", category = "Agency", phoneNumber = "1326", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))
                dao.insertOfficialContact(OfficialContactEntity(remoteId = "con-2", name = "GCash", category = "EWallet", phoneNumber = "2882", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))
                dao.insertOfficialContact(OfficialContactEntity(remoteId = "con-3", name = "[Pangalan ng Bangko]", category = "Bank", phoneNumber = "[OFFICIAL NUMBER]", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))
                dao.insertOfficialContact(OfficialContactEntity(remoteId = "con-4", name = "Maya", category = "EWallet", phoneNumber = "[OFFICIAL NUMBER]", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))

                // Guides
                val reportFooter = "Galing ang mga hakbang na ito sa mga ulat ng balita. Hindi pa verified sa opisyal na pahina."
                val reportGuideId = dao.insertGuide(GuideEntity(guideType = "Report", title = "Paano Mag-report ng Scam", footerNote = reportFooter))

                val reportSourceUrl = "https://mb.com.ph/2024/7/3/cicc-scam-watch-pilipinas-urge-public-to-report-fraudulent-numbers-through-dict-s-e-gov-app"
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 1, instruction = "Huwag sagutin ang mensahe at huwag pindutin ang link."))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 2, instruction = "Kunan ng screenshot ang mensahe. Dapat kita ang numero ng nagpadala."))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 3, instruction = "Kung may nawalang pera, tawagan agad ang bangko o e-wallet mo."))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 4, instruction = "Para sa agarang tulong, tawagan ang Hotline 1326. Libre ito at bukas 24 oras.", sourceUrl = reportSourceUrl))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 5, instruction = "O gamitin ang eGovPH app. I-download ito at mag-register kung wala ka pa. Buksan ang app, pindutin ang More, tapos Report.", sourceUrl = reportSourceUrl))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 6, instruction = "Piliin ang Scam, tapos Text Scam. Ilagay ang hanggang 5 screenshot, isulat ang nangyari, at pindutin ang Submit.", sourceUrl = reportSourceUrl))

                val blockFooter = "Maaaring iba ang itsura sa phone mo. Kung hindi mo makita ang mga ito, hanapin ang Blocked numbers sa settings ng Phone app."
                val blockGuideId = dao.insertGuide(GuideEntity(guideType = "Block", title = "Paano Mag-block ng Numero", footerNote = blockFooter))

                val blockSourceUrl = "https://support.google.com/phoneapp/answer/6325463"
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 1, instruction = "Buksan ang Phone app, ang app na ginagamit mo sa pagtawag.", sourceUrl = blockSourceUrl))
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 2, instruction = "Pindutin ang tatlong tuldok (More), tapos Call history o Recents.", sourceUrl = blockSourceUrl))
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 3, instruction = "Hanapin at pindutin ang tawag mula sa numerong gusto mong i-block.", sourceUrl = blockSourceUrl))
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 4, instruction = "Pindutin ang Block o Block / report spam.", sourceUrl = blockSourceUrl))
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 5, instruction = "Pindutin ang Block para kumpirmahin.", sourceUrl = blockSourceUrl))
            } catch (e: Exception) {
                Log.e("GabayDatabase", "Seeding error", e)
            }
        }

        private class GabayDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                triggerSeed()
            }

            override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                super.onDestructiveMigration(db)
                triggerSeed()
            }

            private fun triggerSeed() {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = getDatabase(context)
                        seedDatabaseIfEmpty(context, db.scamDao())
                    } catch (e: Exception) {
                        Log.e("GabayDatabase", "Callback seeding failed", e)
                    }
                }
            }
        }
    }
}
