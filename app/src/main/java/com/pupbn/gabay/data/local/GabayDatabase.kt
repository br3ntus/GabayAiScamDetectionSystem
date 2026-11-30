// Room database instance for Gabay with automated initial seeding of scam types, patterns, numbers, contacts, and guides.
package com.pupbn.gabay.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
    version = 1,
    exportSchema = false
)
abstract class GabayDatabase : RoomDatabase() {
    abstract fun scamDao(): ScamDao

    companion object {
        @Volatile
        private var INSTANCE: GabayDatabase? = null

        fun getDatabase(context: Context): GabayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GabayDatabase::class.java,
                    "gabay_db"
                )
                    .addCallback(GabayDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class GabayDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database.scamDao())
                    }
                }
            }

            private suspend fun seedDatabase(dao: ScamDao) {
                // Scam Types S1, S2, S3, S5, S9
                val s1 = dao.insertScamType(ScamTypeEntity(code = "S1", description = "Text message with a link to click (prize, delivery)"))
                val s2 = dao.insertScamType(ScamTypeEntity(code = "S2", description = "Message from bank, GCash, or Maya about an account problem"))
                val s3 = dao.insertScamType(ScamTypeEntity(code = "S3", description = "Message asking for OTP or password"))
                val s5 = dao.insertScamType(ScamTypeEntity(code = "S5", description = "Message or call from a fake relative or friend asking for money"))
                val s9 = dao.insertScamType(ScamTypeEntity(code = "S9", description = "Fake romantic or friendly contact"))

                // Scam Patterns (3 from SQL + 10 more sample Filipino/Taglish patterns)
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s3, patternType = "keyword", patternText = "OTP", severity = 3, reasonFil = "Humihingi ng OTP. Hindi ito hihingin ng totoong bangko."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "keyword", patternText = "claim your prize", severity = 2, reasonFil = "Nagsasabing may premyo ka."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "domain", patternText = "bit.ly", severity = 1, reasonFil = "Pinaikling link. Hindi makita kung saan papunta."))

                // 10 more sample patterns (sample)
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s2, patternType = "keyword", patternText = "i-verify ang account", severity = 3, reasonFil = "Pinipilit kang i-verify ang account sa kahina-hinalang link."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s2, patternType = "keyword", patternText = "banned", severity = 2, reasonFil = "Nagbabalang maba-block o ma-suspend ang iyong account."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "keyword", patternText = "congratulations", severity = 2, reasonFil = "Puro papuri at premyo na kadalasang panlilinlang."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s5, patternType = "keyword", patternText = "emergency", severity = 3, reasonFil = "Nagpapanggap na kamag-anak na may emergency para humingi ng pera."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "keyword", patternText = "free money", severity = 3, reasonFil = "Nangangako ng libreng pera o ayuda kapalit ng impormasyon."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s3, patternType = "keyword", patternText = "password", severity = 3, reasonFil = "Humihingi ng password o MPIN."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "domain", patternText = "tinyurl.com", severity = 1, reasonFil = "Pinaikling link na maaaring mapanganib."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s2, patternType = "keyword", patternText = "kuryente", severity = 2, reasonFil = "Nagbabalang maputulan ng kuryente."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s2, patternType = "keyword", patternText = "padala", severity = 2, reasonFil = "May isyu daw sa padala o package."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s9, patternType = "keyword", patternText = "sugar daddy", severity = 3, reasonFil = "Kakaibang alok ng relasyon na may kapalit na pera."))

                // 8 Sample Scam Numbers (09000000001 to 09000000008)
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000001", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000002", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000003", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000004", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000005", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000006", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000007", note = "SAMPLE ONLY"))
                dao.insertScamNumber(ScamNumberEntity(phoneNumber = "09000000008", note = "SAMPLE ONLY"))

                // Official Contacts
                dao.insertOfficialContact(OfficialContactEntity(name = "Hotline 1326 (CICC)", category = "Agency", phoneNumber = "1326", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))
                dao.insertOfficialContact(OfficialContactEntity(name = "GCash", category = "EWallet", phoneNumber = "2882", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))
                dao.insertOfficialContact(OfficialContactEntity(name = "[Pangalan ng Bangko]", category = "Bank", phoneNumber = "[OFFICIAL NUMBER]", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))
                dao.insertOfficialContact(OfficialContactEntity(name = "Maya", category = "EWallet", phoneNumber = "[OFFICIAL NUMBER]", sourceUrl = "", verifiedOn = "2026-11-29", isVerified = false))

                // Guides
                val reportGuideId = dao.insertGuide(GuideEntity(guideType = "Report", title = "Paano Mag-report ng Scam"))
                val blockGuideId = dao.insertGuide(GuideEntity(guideType = "Block", title = "Paano Mag-block ng Numero"))

                // 3 steps for Report Guide
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 1, instruction = "[Hakbang mula sa opisyal na pinagmulan]"))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 2, instruction = "[Hakbang mula sa opisyal na pinagmulan]"))
                dao.insertGuideStep(GuideStepEntity(guideId = reportGuideId, stepNo = 3, instruction = "[Hakbang mula sa opisyal na pinagmulan]"))

                // 3 steps for Block Guide
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 1, instruction = "[Hakbang mula sa opisyal na pinagmulan]"))
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 2, instruction = "[Hakbang mula sa opisyal na pinagmulan]"))
                dao.insertGuideStep(GuideStepEntity(guideId = blockGuideId, stepNo = 3, instruction = "[Hakbang mula sa opisyal na pinagmulan]"))
            }
        }
    }
}
