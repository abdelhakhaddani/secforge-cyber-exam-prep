package com.epicshinobi.secforge.cybersec.exam.prep.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.Certification
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.DomainBlueprint
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.ExamBlueprint
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.QuestionPayload
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class MultiPackBundleDto(
    val packs: List<ContentPackDto>
)

@Serializable
data class ContentPackDto(
    val certification: Certification,
    val blueprint: ExamBlueprint,
    val domains: List<DomainBlueprint>,
    val questions: List<QuestionSeedDto>
)

@Serializable
data class QuestionSeedDto(
    val id: String,
    val examId: String,
    val domainId: String,
    val objectiveCode: String,
    val topicTag: String,
    val stem: String,
    val exhibitText: String? = null,
    val payload: QuestionPayload,
    val explanation: String,
    val distractorBreakdown: String? = null,
    val difficultyLevel: Int,
    val referenceTag: String? = null,
    val version: Int = 1,
    val isActive: Boolean = true
)

@Database(
    entities = [
        CertificationEntity::class,
        ExamBlueprintEntity::class,
        DomainEntity::class,
        QuestionEntity::class,
        ExamSessionEntity::class,
        SessionAnswerEntity::class,
        BookmarkedQuestionEntity::class,
        MissedQuestionEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SecForgeDatabase : RoomDatabase() {
    abstract fun secForgeDao(): SecForgeDao

    companion object {
        val json = Json {
            ignoreUnknownKeys = true
            classDiscriminator = "type"
        }

        private val seedMutex = Mutex()
        @Volatile
        private var isSeeded = false

        fun build(context: Context): SecForgeDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                SecForgeDatabase::class.java,
                "secforge_cyber_prep.db"
            )
                .fallbackToDestructiveMigration()
                .build()
        }

        suspend fun ensureSeeded(context: Context, dao: SecForgeDao) {
            if (isSeeded) return
            seedMutex.withLock {
                if (isSeeded) return
                runCatching {
                    val rawJson = context.assets
                        .open("content/comptia_security_plus_sy0_701.json")
                        .bufferedReader()
                        .use { it.readText() }

                    val bundle = json.decodeFromString<MultiPackBundleDto>(rawJson)

                    for (pack in bundle.packs) {
                        dao.seedContentPack(
                            certifications = listOf(
                                CertificationEntity(
                                    id = pack.certification.id,
                                    vendor = pack.certification.vendor,
                                    name = pack.certification.name,
                                    shortName = pack.certification.shortName,
                                    description = pack.certification.description,
                                    version = pack.certification.version,
                                    isActive = pack.certification.isActive
                                )
                            ),
                            blueprints = listOf(
                                ExamBlueprintEntity(
                                    id = pack.blueprint.id,
                                    certificationId = pack.blueprint.certificationId,
                                    examCode = pack.blueprint.examCode,
                                    title = pack.blueprint.title,
                                    questionCount = pack.blueprint.questionCount,
                                    durationSeconds = pack.blueprint.durationSeconds,
                                    passingScorePercent = pack.blueprint.passingScorePercent,
                                    allowBackNavigation = pack.blueprint.allowBackNavigation,
                                    disclaimer = pack.blueprint.disclaimer
                                )
                            ),
                            domains = pack.domains.map {
                                DomainEntity(
                                    id = it.id,
                                    examId = it.examId,
                                    code = it.code,
                                    name = it.name,
                                    weightPercent = it.weightPercent,
                                    sortOrder = it.sortOrder
                                )
                            },
                            questions = pack.questions.map { q ->
                                QuestionEntity(
                                    id = q.id,
                                    examId = q.examId,
                                    domainId = q.domainId,
                                    objectiveCode = q.objectiveCode,
                                    topicTag = q.topicTag,
                                    stem = q.stem,
                                    exhibitText = q.exhibitText,
                                    payloadJson = json.encodeToString(QuestionPayload.serializer(), q.payload),
                                    explanation = q.explanation,
                                    distractorBreakdown = q.distractorBreakdown,
                                    difficultyLevel = q.difficultyLevel,
                                    referenceTag = q.referenceTag,
                                    version = q.version,
                                    isActive = q.isActive
                                )
                            }
                        )
                    }
                    isSeeded = true
                }.onFailure {
                    it.printStackTrace()
                }
            }
        }
    }
}
