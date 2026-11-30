// Room database instance for Gabay version 2 with automated initial seeding of scam types, patterns, 8 fake sample numbers, official contacts, and detailed report/block guides.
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
    version = 2,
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
                    .fallbackToDestructiveMigration()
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

                // Scam Patterns
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s3, patternType = "keyword", patternText = "OTP", severity = 3, reasonFil = "Humihingi ng OTP. Hindi ito hihingin ng totoong bangko."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "keyword", patternText = "claim your prize", severity = 2, reasonFil = "Nagsasabing may premyo ka."))
                dao.insertScamPattern(ScamPatternEntity(scamTypeId = s1, patternType = "domain", patternText = "bit.ly", severity = 1, reasonFil = "Pinaikling link. Hindi makita kung saan papunta."))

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
            }
        }
    }
}
