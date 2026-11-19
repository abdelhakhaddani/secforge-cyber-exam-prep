package com.epicshinobi.secforge.cybersec.exam.prep.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Certification(
    val id: String,
    val vendor: String,
    val name: String,
    val shortName: String,
    val description: String,
    val version: String,
    val isActive: Boolean = true
)

@Serializable
data class ExamBlueprint(
    val id: String,
    val certificationId: String,
    val examCode: String,
    val title: String,
    val questionCount: Int,
    val durationSeconds: Int,
    val passingScorePercent: Int,
    val allowBackNavigation: Boolean = true,
    val disclaimer: String
)

@Serializable
data class DomainBlueprint(
    val id: String,
    val examId: String,
    val code: String,
    val name: String,
    val weightPercent: Int,
    val sortOrder: Int
)

enum class Difficulty(val level: Int, val label: String) {
    EASY(1, "Easy"),
    MEDIUM(2, "Medium"),
    HARD(3, "Hard"),
    EXPERT(4, "Expert");

    companion object {
        fun fromLevel(level: Int): Difficulty = entries.firstOrNull { it.level == level } ?: MEDIUM
    }
}

@Serializable
data class AnswerOption(
    val id: String,
    val text: String
)

@Serializable
data class MatchPair(
    val id: String,
    val prompt: String,
    val target: String
)

@Serializable
sealed interface QuestionPayload {
    @Serializable
    @SerialName("single_choice")
    data class SingleChoice(
        val options: List<AnswerOption>,
        val correctOptionId: String
    ) : QuestionPayload

    @Serializable
    @SerialName("multiple_response")
    data class MultipleResponse(
        val options: List<AnswerOption>,
        val correctOptionIds: List<String>,
        val requiredSelections: Int = correctOptionIds.size
    ) : QuestionPayload

    @Serializable
    @SerialName("true_false")
    data class TrueFalse(
        val correctAnswer: Boolean
    ) : QuestionPayload

    @Serializable
    @SerialName("ordering")
    data class Ordering(
        val items: List<AnswerOption>,
        val correctOrderIds: List<String>
    ) : QuestionPayload

    @Serializable
    @SerialName("matching")
    data class Matching(
        val pairs: List<MatchPair>
    ) : QuestionPayload

    @Serializable
    @SerialName("log_analysis_pbq")
    data class LogAnalysisPbq(
        val exhibitTitle: String,
        val logLines: List<AnswerOption>,
        val suspiciousLineIds: List<String>
    ) : QuestionPayload
}

data class Question(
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
    val difficulty: Difficulty,
    val referenceTag: String? = null,
    val version: Int = 1,
    val isActive: Boolean = true
)
