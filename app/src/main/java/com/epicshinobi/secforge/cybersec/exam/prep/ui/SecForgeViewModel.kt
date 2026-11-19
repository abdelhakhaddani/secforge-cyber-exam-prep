package com.epicshinobi.secforge.cybersec.exam.prep.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.*
import com.epicshinobi.secforge.cybersec.exam.prep.data.local.ExamSessionEntity
import com.epicshinobi.secforge.cybersec.exam.prep.data.local.SecForgeDatabase
import com.epicshinobi.secforge.cybersec.exam.prep.data.repository.LoadedSession
import com.epicshinobi.secforge.cybersec.exam.prep.data.repository.SecForgeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data class CertDetail(val certId: String) : ScreenRoute
    data class ActiveSession(val sessionId: String) : ScreenRoute
    data class Results(val summary: SessionSummary, val sessionId: String) : ScreenRoute
    data class Review(val sessionId: String) : ScreenRoute
}

@HiltViewModel
class SecForgeViewModel @Inject constructor(
    private val repository: SecForgeRepository
) : ViewModel() {

    private val json = SecForgeDatabase.json

    private val _route = MutableStateFlow<ScreenRoute>(ScreenRoute.Home)
    val route: StateFlow<ScreenRoute> = _route.asStateFlow()

    val certifications: StateFlow<List<Certification>> = repository.observeCertifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedSessions: StateFlow<List<ExamSessionEntity>> = repository.observeCompletedSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeResumeSession: StateFlow<ExamSessionEntity?> = repository.observeActiveSession()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val bookmarkedIds: StateFlow<Set<String>> = repository.observeBookmarkedIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val missedIds: StateFlow<Set<String>> = repository.observeUnmasteredMissedIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _selectedCert = MutableStateFlow<Certification?>(null)
    val selectedCert: StateFlow<Certification?> = _selectedCert.asStateFlow()

    private val _selectedBlueprint = MutableStateFlow<ExamBlueprint?>(null)
    val selectedBlueprint: StateFlow<ExamBlueprint?> = _selectedBlueprint.asStateFlow()

    private val _selectedDomains = MutableStateFlow<List<DomainBlueprint>>(emptyList())
    val selectedDomains: StateFlow<List<DomainBlueprint>> = _selectedDomains.asStateFlow()

    private val _savedPracticeSession = MutableStateFlow<LoadedSession?>(null)
    val savedPracticeSession: StateFlow<LoadedSession?> = _savedPracticeSession.asStateFlow()

    private val _savedExamSession = MutableStateFlow<LoadedSession?>(null)
    val savedExamSession: StateFlow<LoadedSession?> = _savedExamSession.asStateFlow()

    private val _loadedSession = MutableStateFlow<LoadedSession?>(null)
    val loadedSession: StateFlow<LoadedSession?> = _loadedSession.asStateFlow()

    private val _remainingSeconds = MutableStateFlow<Int?>(null)
    val remainingSeconds: StateFlow<Int?> = _remainingSeconds.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initContent()
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _loadedSession.value ?: continue
                if (current.session.mode == SessionMode.EXAM_SIMULATION.name &&
                    current.session.status == SessionStatus.IN_PROGRESS.name
                ) {
                    val elapsedMs = current.session.accumulatedActiveMs +
                        (SystemClock.elapsedRealtime() - current.session.lastResumedElapsedRealtimeMs).coerceAtLeast(0L)
                    val rem = (current.session.durationLimitSeconds - (elapsedMs / 1000L).toInt()).coerceAtLeast(0)
                    _remainingSeconds.value = rem
                    if (rem == 0) {
                        finishActiveSession()
                    }
                }
            }
        }
    }

    fun navigateHome() {
        _route.value = ScreenRoute.Home
    }

    fun openCertification(certId: String) {
        viewModelScope.launch {
            repository.initContent()
            val cert = certifications.value.firstOrNull { it.id == certId }
            val bp = repository.getBlueprintForCertification(certId) ?: return@launch
            val doms = repository.getDomainsForExam(bp.id)
            _selectedCert.value = cert
            _selectedBlueprint.value = bp
            _selectedDomains.value = doms
            refreshSavedSessionsForExam(bp.id)
            _route.value = ScreenRoute.CertDetail(certId)
        }
    }

    private suspend fun refreshSavedSessionsForExam(examId: String) {
        val inProgPractice = repository.getInProgressSessionForExam(examId, SessionMode.PRACTICE)
        _savedPracticeSession.value = inProgPractice?.let { repository.loadSessionState(it.id) }

        val inProgExam = repository.getInProgressSessionForExam(examId, SessionMode.EXAM_SIMULATION)
        _savedExamSession.value = inProgExam?.let { repository.loadSessionState(it.id) }
    }

    fun startOrResetPractice(examId: String, forceNew: Boolean) {
        viewModelScope.launch {
            val existing = if (!forceNew) repository.getInProgressSessionForExam(examId, SessionMode.PRACTICE) else null
            val sessionId = existing?.id ?: repository.startNewPracticeSession(examId)
            openSession(sessionId)
        }
    }

    fun startMissedQuestionsPractice(examId: String) {
        viewModelScope.launch {
            val missed = missedIds.value
            if (missed.isEmpty()) return@launch
            val id = repository.startNewPracticeSession(examId, missed)
            openSession(id)
        }
    }

    fun startOrResetExam(examId: String, forceNew: Boolean) {
        viewModelScope.launch {
            val existing = if (!forceNew) repository.getInProgressSessionForExam(examId, SessionMode.EXAM_SIMULATION) else null
            val sessionId = existing?.id ?: repository.startNewExamSimulation(examId)
            openSession(sessionId)
        }
    }

    fun openSession(sessionId: String) {
        viewModelScope.launch {
            repository.onSessionResumed(sessionId)
            refreshSession(sessionId)
            _route.value = ScreenRoute.ActiveSession(sessionId)
        }
    }

    private suspend fun refreshSession(sessionId: String) {
        val loaded = repository.loadSessionState(sessionId) ?: return
        _loadedSession.value = loaded
        if (loaded.session.mode == SessionMode.EXAM_SIMULATION.name) {
            val elapsedMs = loaded.session.accumulatedActiveMs +
                (SystemClock.elapsedRealtime() - loaded.session.lastResumedElapsedRealtimeMs).coerceAtLeast(0L)
            _remainingSeconds.value = (loaded.session.durationLimitSeconds - (elapsedMs / 1000L).toInt()).coerceAtLeast(0)
        } else {
            _remainingSeconds.value = null
        }
    }

    fun selectAnswerDraft(questionId: String, response: UserResponse) {
        val sessionId = _loadedSession.value?.session?.id ?: return
        viewModelScope.launch {
            repository.saveExamDraftResponse(sessionId, questionId, response)
            refreshSession(sessionId)
        }
    }

    fun submitPracticeQuestion(question: Question, response: UserResponse) {
        val sessionId = _loadedSession.value?.session?.id ?: return
        viewModelScope.launch {
            repository.submitPracticeAnswer(sessionId, question, response)
            refreshSession(sessionId)
        }
    }

    fun moveToQuestion(index: Int) {
        val loaded = _loadedSession.value ?: return
        if (index !in loaded.questions.indices) return
        viewModelScope.launch {
            repository.updateCurrentIndex(loaded.session.id, index)
            refreshSession(loaded.session.id)
        }
    }

    fun toggleFlag(questionId: String) {
        val sessionId = _loadedSession.value?.session?.id ?: return
        viewModelScope.launch {
            repository.toggleFlag(sessionId, questionId)
            refreshSession(sessionId)
        }
    }

    fun toggleBookmark(questionId: String) {
        val isSaved = questionId in bookmarkedIds.value
        viewModelScope.launch {
            repository.toggleBookmark(questionId, isSaved)
        }
    }

    fun finishActiveSession() {
        val sessionId = _loadedSession.value?.session?.id ?: return
        viewModelScope.launch {
            val summary = repository.finalizeSession(sessionId) ?: return@launch
            refreshSession(sessionId)
            _route.value = ScreenRoute.Results(summary, sessionId)
        }
    }

    fun openReview(sessionId: String) {
        viewModelScope.launch {
            refreshSession(sessionId)
            _route.value = ScreenRoute.Review(sessionId)
        }
    }

    fun onAppBackgrounded() {
        val sessionId = _loadedSession.value?.session?.id ?: return
        viewModelScope.launch {
            repository.onSessionPaused(sessionId)
        }
    }

    fun onAppForegrounded() {
        val sessionId = _loadedSession.value?.session?.id ?: return
        viewModelScope.launch {
            repository.onSessionResumed(sessionId)
            refreshSession(sessionId)
        }
    }

    fun parseResponse(raw: String?): UserResponse? =
        raw?.let { runCatching { json.decodeFromString(UserResponse.serializer(), it) }.getOrNull() }
}
