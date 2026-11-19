package com.epicshinobi.secforge.cybersec.exam.prep.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SecForgeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertifications(items: List<CertificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamBlueprints(items: List<ExamBlueprintEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDomains(items: List<DomainEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(items: List<QuestionEntity>)

    @Query("SELECT * FROM certifications WHERE isActive = 1 ORDER BY name ASC")
    fun observeActiveCertifications(): Flow<List<CertificationEntity>>

    @Query("SELECT * FROM exam_blueprints WHERE certificationId = :certId LIMIT 1")
    suspend fun getBlueprintForCertification(certId: String): ExamBlueprintEntity?

    @Query("SELECT * FROM exam_blueprints WHERE id = :examId LIMIT 1")
    suspend fun getBlueprintById(examId: String): ExamBlueprintEntity?

    @Query("SELECT * FROM domains WHERE examId = :examId ORDER BY sortOrder ASC")
    fun observeDomainsForExam(examId: String): Flow<List<DomainEntity>>

    @Query("SELECT * FROM domains WHERE examId = :examId ORDER BY sortOrder ASC")
    suspend fun getDomainsForExam(examId: String): List<DomainEntity>

    @Query("SELECT * FROM questions WHERE examId = :examId AND isActive = 1 ORDER BY id ASC")
    suspend fun getActiveQuestionsForExam(examId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE domainId = :domainId AND isActive = 1")
    suspend fun getActiveQuestionsForDomain(domainId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<String>): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: ExamSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessionAnswers(answers: List<SessionAnswerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessionAnswer(answer: SessionAnswerEntity)

    @Query("SELECT * FROM exam_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): ExamSessionEntity?

    @Query("SELECT * FROM exam_sessions WHERE examId = :examId AND mode = :mode ORDER BY startedAtEpochMs DESC")
    suspend fun getCompletedOrInProgressSessionsForExam(examId: String, mode: String): List<ExamSessionEntity>

    @Query("SELECT * FROM exam_sessions WHERE status = 'IN_PROGRESS' ORDER BY startedAtEpochMs DESC LIMIT 1")
    fun observeActiveSession(): Flow<ExamSessionEntity?>

    @Query("SELECT * FROM exam_sessions WHERE status = 'COMPLETED' ORDER BY completedAtEpochMs DESC")
    fun observeCompletedSessions(): Flow<List<ExamSessionEntity>>

    @Query("SELECT * FROM session_answers WHERE sessionId = :sessionId ORDER BY questionOrder ASC")
    suspend fun getAnswersForSession(sessionId: String): List<SessionAnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun bookmarkQuestion(item: BookmarkedQuestionEntity)

    @Query("DELETE FROM bookmarked_questions WHERE questionId = :questionId")
    suspend fun removeBookmark(questionId: String)

    @Query("SELECT questionId FROM bookmarked_questions")
    fun observeBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissedQuestion(item: MissedQuestionEntity)

    @Query("SELECT * FROM missed_questions WHERE questionId = :questionId LIMIT 1")
    suspend fun getMissedQuestion(questionId: String): MissedQuestionEntity?

    @Query("SELECT questionId FROM missed_questions WHERE mastered = 0")
    fun observeUnmasteredMissedIds(): Flow<List<String>>

    @Transaction
    suspend fun seedContentPack(
        certifications: List<CertificationEntity>,
        blueprints: List<ExamBlueprintEntity>,
        domains: List<DomainEntity>,
        questions: List<QuestionEntity>
    ) {
        insertCertifications(certifications)
        insertExamBlueprints(blueprints)
        insertDomains(domains)
        insertQuestions(questions)
    }
}
