package com.epicshinobi.secforge.cybersec.exam.prep.data.repository

import android.content.Context
import android.os.SystemClock
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.*
import com.epicshinobi.secforge.cybersec.exam.prep.data.local.*
import com.epicshinobi.secforge.cybersec.exam.prep.domain.engine.ExamBlueprintSelector
import com.epicshinobi.secforge.cybersec.exam.prep.domain.engine.ScoringEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.encodeToString
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecForgeRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: SecForgeDao,
    private val scoringEngine: ScoringEngine,
    private val blueprintSelector: ExamBlueprintSelector
) {
    private val json = SecForgeDatabase.json

    suspend fun initContent() {
        SecForgeDatabase.ensureSeeded(context, dao)
    }

    fun observeCertifications(): Flow<List<Certification>> =
        dao.observeActiveCertifications()
            .onStart { initContent() }
            .map { list ->
                list.map {
                    Certification(
                        id = it.id,
                        vendor = it.vendor,
                        name = it.name,
                        shortName = it.shortName,
                        description = it.description,
                        version = it.version,
                        isActive = it.isActive
                    )
                }
            }

    fun observeCompletedSessions(): Flow<List<ExamSessionEntity>> = dao.observeCompletedSessions()

    fun observeActiveSession(): Flow<ExamSessionEntity?> = dao.observeActiveSession()

    fun observeBookmarkedIds(): Flow<Set<String>> = dao.observeBookmarkedIds().map { it.toSet() }

    fun observeUnmasteredMissedIds(): Flow<Set<String>> = dao.observeUnmasteredMissedIds().map { it.toSet() }

    suspend fun getBlueprintForCertification(certId: String): ExamBlueprint? {
        initContent()
        return dao.getBlueprintForCertification(certId)?.toDomain()
    }

    suspend fun getDomainsForExam(examId: String): List<DomainBlueprint> {
        initContent()
        return dao.getDomainsForExam(examId).map {
            DomainBlueprint(it.id, it.examId, it.code, it.name, it.weightPercent, it.sortOrder)
        }
    }

    suspend fun getInProgressSessionForExam(examId: String, mode: SessionMode): ExamSessionEntity? {
        initContent()
        return dao.getCompletedOrInProgressSessionsForExam(examId, mode.name)
            .firstOrNull { it.status == SessionStatus.IN_PROGRESS.name }
    }

    /**
     * Starts or resets a full-certification Practice session containing ALL questions
     * across every section (Hardware, Networking, Security, etc.), ordered cleanly.
     */
    suspend fun startNewPracticeSession(
        examId: String,
        missedOnlyIds: Set<String>? = null
    ): String {
        initContent()
        val rawPool = if (missedOnlyIds != null) {
            dao.getQuestionsByIds(missedOnlyIds.toList())
        } else {
            dao.getActiveQuestionsForExam(examId)
        }
        val orderedQuestions = rawPool.map { it.toDomain() }
        return createSession(
            examId = examId,
            domainFilterId = null,
            mode = SessionMode.PRACTICE,
            questions = orderedQuestions,
            durationSeconds = 0
        )
    }

    suspend fun startNewExamSimulation(examId: String): String {
        initContent()
        val blueprint = dao.getBlueprintById(examId)?.toDomain()
            ?: error("Blueprint not found: $examId")
        val domains = getDomainsForExam(examId)
        val allQuestions = dao.getActiveQuestionsForExam(examId).map { it.toDomain() }
        val selected = blueprintSelector.selectQuestionsForBlueprint(
            targetCount = maxOf(blueprint.questionCount, allQuestions.size),
            domains = domains,
            allQuestions = allQuestions
        )
        return createSession(
            examId = examId,
            domainFilterId = null,
            mode = SessionMode.EXAM_SIMULATION,
            questions = selected,
            durationSeconds = blueprint.durationSeconds
        )
    }

    private suspend fun createSession(
        examId: String,
        domainFilterId: String?,
        mode: SessionMode,
        questions: List<Question>,
        durationSeconds: Int
    ): String {
        val sessionId = UUID.randomUUID().toString()
        val nowEpoch = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()

        val session = ExamSessionEntity(
            id = sessionId,
            examId = examId,
            domainFilterId = domainFilterId,
            mode = mode.name,
            status = SessionStatus.IN_PROGRESS.name,
            questionIdsJson = json.encodeToString(questions.map { it.id }),
            currentIndex = 0,
            durationLimitSeconds = durationSeconds,
            accumulatedActiveMs = 0L,
            lastResumedElapsedRealtimeMs = nowElapsed,
            startedAtEpochMs = nowEpoch,
            completedAtEpochMs = null,
            scorePercent = null,
            passed = null
        )
        dao.upsertSession(session)

        val answers = questions.mapIndexed { index, question ->
            SessionAnswerEntity(
                sessionId = sessionId,
                questionId = question.id,
                questionOrder = index,
                userResponseJson = null,
                isCorrect = null,
                isSubmitted = false,
                isFlagged = false
            )
        }
        dao.upsertSessionAnswers(answers)
        return sessionId
    }

    suspend fun loadSessionState(sessionId: String): LoadedSession? {
        initContent()
        val session = dao.getSessionById(sessionId) ?: return null
        val blueprint = dao.getBlueprintById(session.examId)?.toDomain() ?: return null
        val domains = getDomainsForExam(session.examId)
        val questionIds = json.decodeFromString<List<String>>(session.questionIdsJson)
        val questionMap = dao.getQuestionsByIds(questionIds).associate { it.id to it.toDomain() }
        val orderedQuestions = questionIds.mapNotNull { questionMap[it] }
        val answers = dao.getAnswersForSession(sessionId).associateBy { it.questionId }
        return LoadedSession(session, blueprint, domains, orderedQuestions, answers)
    }

    suspend fun saveExamDraftResponse(sessionId: String, questionId: String, response: UserResponse) {
        val existing = dao.getAnswersForSession(sessionId).firstOrNull { it.questionId == questionId } ?: return
        dao.upsertSessionAnswer(
            existing.copy(userResponseJson = json.encodeToString(UserResponse.serializer(), response))
        )
    }

    suspend fun submitPracticeAnswer(
        sessionId: String,
        question: Question,
        response: UserResponse
    ): Boolean {
        val existing = dao.getAnswersForSession(sessionId).firstOrNull { it.questionId == question.id }
            ?: return false
        if (existing.isSubmitted) return existing.isCorrect ?: false

        val isCorrect = scoringEngine.evaluate(question.payload, response)
        dao.upsertSessionAnswer(
            existing.copy(
                userResponseJson = json.encodeToString(UserResponse.serializer(), response),
                isCorrect = isCorrect,
                isSubmitted = true
            )
        )
        recordMissedOrMastered(question.id, isCorrect)
        return isCorrect
    }

    suspend fun toggleFlag(sessionId: String, questionId: String) {
        val existing = dao.getAnswersForSession(sessionId).firstOrNull { it.questionId == questionId } ?: return
        dao.upsertSessionAnswer(existing.copy(isFlagged = !existing.isFlagged))
    }

    suspend fun updateCurrentIndex(sessionId: String, index: Int) {
        val session = dao.getSessionById(sessionId) ?: return
        dao.upsertSession(session.copy(currentIndex = index))
    }

    suspend fun onSessionPaused(sessionId: String) {
        val session = dao.getSessionById(sessionId) ?: return
        if (session.status != SessionStatus.IN_PROGRESS.name) return
        val delta = (SystemClock.elapsedRealtime() - session.lastResumedElapsedRealtimeMs).coerceAtLeast(0L)
        dao.upsertSession(
            session.copy(
                accumulatedActiveMs = session.accumulatedActiveMs + delta,
                lastResumedElapsedRealtimeMs = SystemClock.elapsedRealtime()
            )
        )
    }

    suspend fun onSessionResumed(sessionId: String) {
        val session = dao.getSessionById(sessionId) ?: return
        if (session.status != SessionStatus.IN_PROGRESS.name) return
        dao.upsertSession(session.copy(lastResumedElapsedRealtimeMs = SystemClock.elapsedRealtime()))
    }

    suspend fun finalizeSession(sessionId: String): SessionSummary? {
        val loaded = loadSessionState(sessionId) ?: return null
        val nowElapsed = SystemClock.elapsedRealtime()
        val totalElapsedMs = loaded.session.accumulatedActiveMs +
            (nowElapsed - loaded.session.lastResumedElapsedRealtimeMs).coerceAtLeast(0L)

        var correctCount = 0
        val updatedAnswers = loaded.questions.mapIndexed { idx, question ->
            val ans = loaded.answers[question.id]
            val parsedResponse = ans?.userResponseJson?.let {
                runCatching { json.decodeFromString(UserResponse.serializer(), it) }.getOrNull()
            }
            val isCorrect = ans?.isCorrect ?: scoringEngine.evaluate(question.payload, parsedResponse)
            if (isCorrect) correctCount++
            if (ans?.isSubmitted != true) {
                recordMissedOrMastered(question.id, isCorrect)
            }
            SessionAnswerEntity(
                sessionId = sessionId,
                questionId = question.id,
                questionOrder = idx,
                userResponseJson = ans?.userResponseJson,
                isCorrect = isCorrect,
                isSubmitted = true,
                isFlagged = ans?.isFlagged ?: false
            )
        }
        dao.upsertSessionAnswers(updatedAnswers)

        val total = loaded.questions.size.coerceAtLeast(1)
        val scorePct = ((correctCount.toDouble() / total) * 100).toInt()
        val passed = scorePct >= loaded.blueprint.passingScorePercent

        dao.upsertSession(
            loaded.session.copy(
                status = SessionStatus.COMPLETED.name,
                accumulatedActiveMs = totalElapsedMs,
                completedAtEpochMs = System.currentTimeMillis(),
                scorePercent = scorePct,
                passed = passed
            )
        )

        return buildSummary(loaded, updatedAnswers, scorePct, passed, (totalElapsedMs / 1000L).toInt())
    }

    private suspend fun recordMissedOrMastered(questionId: String, isCorrect: Boolean) {
        val existing = dao.getMissedQuestion(questionId)
        if (!isCorrect) {
            dao.upsertMissedQuestion(
                MissedQuestionEntity(
                    questionId = questionId,
                    missCount = (existing?.missCount ?: 0) + 1,
                    lastMissedAtEpochMs = System.currentTimeMillis(),
                    mastered = false
                )
            )
        } else if (existing != null) {
            dao.upsertMissedQuestion(existing.copy(mastered = true))
        }
    }

    suspend fun toggleBookmark(questionId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.removeBookmark(questionId)
        } else {
            dao.bookmarkQuestion(BookmarkedQuestionEntity(questionId, System.currentTimeMillis()))
        }
    }

    private fun buildSummary(
        loaded: LoadedSession,
        answers: List<SessionAnswerEntity>,
        scorePct: Int,
        passed: Boolean,
        timeUsedSeconds: Int
    ): SessionSummary {
        val answerMap = answers.associateBy { it.questionId }
        val breakdowns = loaded.domains.mapNotNull { domain ->
            val domainQs = loaded.questions.filter { it.domainId == domain.id }
            if (domainQs.isEmpty()) return@mapNotNull null
            val correct = domainQs.count { answerMap[it.id]?.isCorrect == true }
            DomainScoreBreakdown(
                domainId = domain.id,
                domainCode = domain.code,
                domainName = domain.name,
                totalQuestions = domainQs.size,
                correctCount = correct,
                accuracyPercent = ((correct.toDouble() / domainQs.size) * 100).toInt()
            )
        }
        val weakTopics = loaded.questions
            .filter { answerMap[it.id]?.isCorrect != true }
            .map { q ->
                val domName = loaded.domains.firstOrNull { it.id == q.domainId }?.name
                if (domName != null) "$domName (${q.topicTag})" else q.topicTag
            }
            .distinct()

        return SessionSummary(
            sessionId = loaded.session.id,
            examTitle = loaded.blueprint.title,
            mode = SessionMode.valueOf(loaded.session.mode),
            totalQuestions = loaded.questions.size,
            correctCount = answers.count { it.isCorrect == true },
            incorrectCount = answers.count { it.isCorrect != true },
            scorePercent = scorePct,
            passingScorePercent = loaded.blueprint.passingScorePercent,
            passed = passed,
            timeUsedSeconds = timeUsedSeconds,
            domainBreakdowns = breakdowns,
            weakTopics = weakTopics
        )
    }

    private fun ExamBlueprintEntity.toDomain() = ExamBlueprint(
        id = id,
        certificationId = certificationId,
        examCode = examCode,
        title = title,
        questionCount = questionCount,
        durationSeconds = durationSeconds,
        passingScorePercent = passingScorePercent,
        allowBackNavigation = allowBackNavigation,
        disclaimer = disclaimer
    )

    private fun QuestionEntity.toDomain() = Question(
        id = id,
        examId = examId,
        domainId = domainId,
        objectiveCode = objectiveCode,
        topicTag = topicTag,
        stem = stem,
        exhibitText = exhibitText,
        payload = json.decodeFromString(QuestionPayload.serializer(), payloadJson),
        explanation = explanation,
        distractorBreakdown = distractorBreakdown,
        difficulty = Difficulty.fromLevel(difficultyLevel),
        referenceTag = referenceTag,
        version = version,
        isActive = isActive
    )
}

data class LoadedSession(
    val session: ExamSessionEntity,
    val blueprint: ExamBlueprint,
    val domains: List<DomainBlueprint>,
    val questions: List<Question>,
    val answers: Map<String, SessionAnswerEntity>
)
