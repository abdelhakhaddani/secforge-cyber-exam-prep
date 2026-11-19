package com.epicshinobi.secforge.cybersec.exam.prep.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "certifications")
data class CertificationEntity(
    @PrimaryKey val id: String,
    val vendor: String,
    val name: String,
    val shortName: String,
    val description: String,
    val version: String,
    val isActive: Boolean
)

@Entity(
    tableName = "exam_blueprints",
    foreignKeys = [
        ForeignKey(
            entity = CertificationEntity::class,
            parentColumns = ["id"],
            childColumns = ["certificationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("certificationId")]
)
data class ExamBlueprintEntity(
    @PrimaryKey val id: String,
    val certificationId: String,
    val examCode: String,
    val title: String,
    val questionCount: Int,
    val durationSeconds: Int,
    val passingScorePercent: Int,
    val allowBackNavigation: Boolean,
    val disclaimer: String
)

@Entity(
    tableName = "domains",
    foreignKeys = [
        ForeignKey(
            entity = ExamBlueprintEntity::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("examId")]
)
data class DomainEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val code: String,
    val name: String,
    val weightPercent: Int,
    val sortOrder: Int
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ExamBlueprintEntity::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DomainEntity::class,
            parentColumns = ["id"],
            childColumns = ["domainId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("examId"), Index("domainId"), Index("difficultyLevel"), Index("isActive")]
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val domainId: String,
    val objectiveCode: String,
    val topicTag: String,
    val stem: String,
    val exhibitText: String?,
    val payloadJson: String,
    val explanation: String,
    val distractorBreakdown: String?,
    val difficultyLevel: Int,
    val referenceTag: String?,
    val version: Int,
    val isActive: Boolean
)

@Entity(tableName = "exam_sessions")
data class ExamSessionEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val domainFilterId: String?,
    val mode: String,
    val status: String,
    val questionIdsJson: String,
    val currentIndex: Int,
    val durationLimitSeconds: Int,
    val accumulatedActiveMs: Long,
    val lastResumedElapsedRealtimeMs: Long,
    val startedAtEpochMs: Long,
    val completedAtEpochMs: Long?,
    val scorePercent: Int?,
    val passed: Boolean?
)

@Entity(
    tableName = "session_answers",
    primaryKeys = ["sessionId", "questionId"],
    foreignKeys = [
        ForeignKey(
            entity = ExamSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("questionId")]
)
data class SessionAnswerEntity(
    val sessionId: String,
    val questionId: String,
    val questionOrder: Int,
    val userResponseJson: String?,
    val isCorrect: Boolean?,
    val isSubmitted: Boolean,
    val isFlagged: Boolean
)

@Entity(tableName = "bookmarked_questions")
data class BookmarkedQuestionEntity(
    @PrimaryKey val questionId: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = "missed_questions")
data class MissedQuestionEntity(
    @PrimaryKey val questionId: String,
    val missCount: Int,
    val lastMissedAtEpochMs: Long,
    val mastered: Boolean
)
