package com.epicshinobi.secforge.cybersec.exam.prep.domain.engine

import com.epicshinobi.secforge.cybersec.exam.prep.core.model.QuestionPayload
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.UserResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScoringEngine @Inject constructor() {

    fun evaluate(payload: QuestionPayload, response: UserResponse?): Boolean {
        if (response == null) return false

        return when (payload) {
            is QuestionPayload.SingleChoice -> {
                response is UserResponse.Single &&
                    response.selectedOptionId == payload.correctOptionId
            }

            is QuestionPayload.MultipleResponse -> {
                response is UserResponse.Multiple &&
                    response.selectedOptionIds.toSet() == payload.correctOptionIds.toSet()
            }

            is QuestionPayload.TrueFalse -> {
                response is UserResponse.BooleanChoice &&
                    response.answer == payload.correctAnswer
            }

            is QuestionPayload.Ordering -> {
                response is UserResponse.OrderedList &&
                    response.orderedIds == payload.correctOrderIds
            }

            is QuestionPayload.Matching -> {
                response is UserResponse.MatchedMap &&
                    payload.pairs.all { pair -> response.mappings[pair.id] == pair.target }
            }

            is QuestionPayload.LogAnalysisPbq -> {
                response is UserResponse.Multiple &&
                    response.selectedOptionIds.toSet() == payload.suspiciousLineIds.toSet()
            }
        }
    }
}
