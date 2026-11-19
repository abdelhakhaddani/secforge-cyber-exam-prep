package com.epicshinobi.secforge.cybersec.exam.prep.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class SessionMode {
    PRACTICE,
    EXAM_SIMULATION
}

enum class SessionStatus {
    IN_PROGRESS,
    COMPLETED,
    EXPIRED
}

@Serializable
sealed interface UserResponse {
    @Serializable
    @SerialName("resp_single")
    data class Single(val selectedOptionId: String) : UserResponse

    @Serializable
    @SerialName("resp_multiple")
    data class Multiple(val selectedOptionIds: List<String>) : UserResponse

    @Serializable
    @SerialName("resp_boolean")
    data class BooleanChoice(val answer: Boolean) : UserResponse

    @Serializable
    @SerialName("resp_ordered")
    data class OrderedList(val orderedIds: List<String>) : UserResponse

    @Serializable
    @SerialName("resp_matched")
    data class MatchedMap(val mappings: Map<String, String>) : UserResponse
}

data class DomainScoreBreakdown(
    val domainId: String,
    val domainCode: String,
    val domainName: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val accuracyPercent: Int
)

data class SessionSummary(
    val sessionId: String,
    val examTitle: String,
    val mode: SessionMode,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val scorePercent: Int,
    val passingScorePercent: Int,
    val passed: Boolean,
    val timeUsedSeconds: Int,
    val domainBreakdowns: List<DomainScoreBreakdown>,
    val weakTopics: List<String>
)
