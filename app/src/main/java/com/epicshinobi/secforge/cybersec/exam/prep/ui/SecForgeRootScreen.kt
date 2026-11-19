package com.epicshinobi.secforge.cybersec.exam.prep.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.epicshinobi.secforge.cybersec.exam.prep.core.model.*

private enum class BottomTab(val label: String) {
    HOME("Home"),
    CERTS("Certifications"),
    REVIEW("Weak & Saved"),
    HISTORY("History")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecForgeRootScreen(viewModel: SecForgeViewModel = hiltViewModel()) {
    val route by viewModel.route.collectAsState()
    var selectedTab by remember { mutableStateOf(BottomTab.HOME) }

    LaunchedEffect(route) {
        if (route is ScreenRoute.Home &&
            selectedTab != BottomTab.HOME &&
            selectedTab != BottomTab.CERTS &&
            selectedTab != BottomTab.REVIEW &&
            selectedTab != BottomTab.HISTORY
        ) {
            selectedTab = BottomTab.HOME
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SecForge: Cyber Exam Prep",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "by Epic Shinobi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    if (route !is ScreenRoute.Home) {
                        IconButton(onClick = { viewModel.navigateHome() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Home")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (route is ScreenRoute.Home) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == BottomTab.HOME,
                        onClick = { selectedTab = BottomTab.HOME },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == BottomTab.CERTS,
                        onClick = { selectedTab = BottomTab.CERTS },
                        icon = { Icon(Icons.Default.School, contentDescription = "Certifications") },
                        label = { Text("Certs") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == BottomTab.REVIEW,
                        onClick = { selectedTab = BottomTab.REVIEW },
                        icon = { Icon(Icons.Default.Bookmarks, contentDescription = "Weak & Saved") },
                        label = { Text("Review") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == BottomTab.HISTORY,
                        onClick = { selectedTab = BottomTab.HISTORY },
                        icon = { Icon(Icons.Default.History, contentDescription = "History") },
                        label = { Text("History") }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = route) {
                is ScreenRoute.Home -> {
                    when (selectedTab) {
                        BottomTab.HOME -> HomeDashboard(viewModel, onBrowseCerts = { selectedTab = BottomTab.CERTS })
                        BottomTab.CERTS -> CertificationsListTab(viewModel)
                        BottomTab.REVIEW -> WeakAndSavedTab(viewModel)
                        BottomTab.HISTORY -> HistoryTab(viewModel)
                    }
                }
                is ScreenRoute.CertDetail -> CertificationDetailView(viewModel)
                is ScreenRoute.ExamBriefing -> ExamBriefingView(viewModel)
                is ScreenRoute.ActiveSession -> ActiveSessionView(viewModel)
                is ScreenRoute.Results -> ResultsView(current.summary, current.sessionId, viewModel)
                is ScreenRoute.Review -> ReviewQuestionsView(viewModel)
            }
        }
    }
}

@Composable
private fun HomeDashboard(viewModel: SecForgeViewModel, onBrowseCerts: () -> Unit) {
    val certs by viewModel.certifications.collectAsState()
    val resumeSession by viewModel.activeResumeSession.collectAsState()
    val completed by viewModel.completedSessions.collectAsState()
    val missedIds by viewModel.missedIds.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        resumeSession?.let { active ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CONTINUE SESSION", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("In-progress ${active.mode.replace('_', ' ')}", style = MaterialTheme.typography.titleMedium)
                        }
                        Button(onClick = { viewModel.openSession(active.id) }) {
                            Text("Resume")
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatChipCard("Completed", "${completed.size}", Modifier.weight(1f))
                StatChipCard("Best Score", "${completed.maxOfOrNull { it.scorePercent ?: 0 } ?: 0}%", Modifier.weight(1f))
                StatChipCard("Missed Pool", "${missedIds.size}", Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Certification Tracks (${certs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onBrowseCerts) { Text("View All") }
            }
        }

        items(certs) { cert ->
            CertificationCardItem(cert = cert, onClick = { viewModel.openCertification(cert.id) })
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "© 2026 Epic Shinobi. All rights reserved.\nIndependent cybersecurity certification preparation tool. Not affiliated with or endorsed by CompTIA.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun CertificationsListTab(viewModel: SecForgeViewModel) {
    val certs by viewModel.certifications.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("All Available Certifications", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Select any track to practice individual domains or launch a timed exam simulation.", style = MaterialTheme.typography.bodySmall)
        }
        items(certs) { cert ->
            CertificationCardItem(cert = cert, onClick = { viewModel.openCertification(cert.id) })
        }
    }
}

@Composable
private fun CertificationCardItem(cert: Certification, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(cert.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(cert.description, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = onClick, label = { Text("Practice Domains") })
                AssistChip(onClick = onClick, label = { Text("Exam Simulation") })
            }
        }
    }
}

@Composable
private fun WeakAndSavedTab(viewModel: SecForgeViewModel) {
    val missedIds by viewModel.missedIds.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val certs by viewModel.certifications.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Weak Areas & Saved Bank", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Missed Questions Pool: ${missedIds.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Questions you answered incorrectly are queued here until you master them.")
                Button(
                    onClick = { viewModel.startMissedQuestionsPractice("exam_sy0_701") },
                    enabled = missedIds.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Practice Missed Questions (${missedIds.size})")
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Bookmarked Questions: ${bookmarkedIds.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Tap the bookmark icon during any Practice or Exam session to save tricky questions for later review.")
            }
        }
        if (certs.isNotEmpty()) {
            Text("Jump to Track:", fontWeight = FontWeight.SemiBold)
            certs.forEach { cert ->
                OutlinedButton(onClick = { viewModel.openCertification(cert.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text(cert.name)
                }
            }
        }
    }
}

@Composable
private fun HistoryTab(viewModel: SecForgeViewModel) {
    val completed by viewModel.completedSessions.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("My Exams & Practice History", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (completed.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No completed sessions yet. Finish a Practice or Exam Simulation to see your score history here.", modifier = Modifier.padding(16.dp))
                }
            }
        }
        items(completed) { session ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.openReview(session.id) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.mode.replace('_', ' '), fontWeight = FontWeight.Bold)
                        Text("Exam ID: ${session.examId}", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${session.scorePercent ?: 0}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            if (session.passed == true) "PASS" else "NEEDS WORK",
                            color = if (session.passed == true) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChipCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CertificationDetailView(viewModel: SecForgeViewModel) {
    val blueprint by viewModel.selectedBlueprint.collectAsState()
    val domains by viewModel.selectedDomains.collectAsState()
    val missedIds by viewModel.missedIds.collectAsState()
    val bp = blueprint ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(bp.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Exam Code: ${bp.examCode} • Passing Target: ${bp.passingScorePercent}%", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.startPractice(bp.id, null, 20) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Quick Practice")
                }
                OutlinedButton(
                    onClick = { viewModel.openExamBriefing(bp.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Take Exam")
                }
            }
            if (missedIds.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = { viewModel.startMissedQuestionsPractice(bp.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Review Missed Questions (${missedIds.size})")
                }
            }
        }

        item {
            Text("Exam Domains & Weighting", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(domains) { domain ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${domain.code} ${domain.name}", fontWeight = FontWeight.SemiBold)
                        Text("Official Weight: ${domain.weightPercent}%", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = { viewModel.startPractice(bp.id, domain.id, 10) }) {
                        Text("Practice")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamBriefingView(viewModel: SecForgeViewModel) {
    val blueprint by viewModel.selectedBlueprint.collectAsState()
    val bp = blueprint ?: return

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Certification Exam Simulation", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Exam Code: ${bp.examCode}", fontWeight = FontWeight.Bold)
                Text("Official Blueprint Questions: ${bp.questionCount} (scaled to current local question bank)")
                Text("Time Limit: ${bp.durationSeconds / 60} minutes")
                Text("Passing Score: ${bp.passingScorePercent}%")
                Text("Mode Rules: Answers are hidden during the exam. Tap any question number in the Grid Navigator or tap Submit Exam at any time.")
            }
        }
        Text(bp.disclaimer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.startExam(bp.id) },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("START EXAM SIMULATION", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ActiveSessionView(viewModel: SecForgeViewModel) {
    val loaded by viewModel.loadedSession.collectAsState()
    val remainingSec by viewModel.remainingSeconds.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val sessionState = loaded ?: return

    if (sessionState.questions.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Loading question bank...", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { viewModel.navigateHome() }) { Text("Back to Home") }
        }
        return
    }

    val idx = sessionState.session.currentIndex.coerceIn(0, sessionState.questions.lastIndex)
    val question = sessionState.questions[idx]
    val answerRecord = sessionState.answers[question.id]
    val isPractice = sessionState.session.mode == SessionMode.PRACTICE.name
    val isLocked = isPractice && (answerRecord?.isSubmitted == true)
    val savedResponse = remember(question.id, answerRecord?.userResponseJson) {
        viewModel.parseResponse(answerRecord?.userResponseJson)
    }

    val initialDraft = remember(question.id, savedResponse) {
        savedResponse ?: (question.payload as? QuestionPayload.Ordering)?.let {
            UserResponse.OrderedList(it.items.map { item -> item.id })
        }
    }
    var draftResponse by remember(question.id, initialDraft) { mutableStateOf(initialDraft) }
    var showNavigatorDialog by remember { mutableStateOf(false) }

    if (showNavigatorDialog) {
        AlertDialog(
            onDismissRequest = { showNavigatorDialog = false },
            title = { Text("Question Navigator") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    items(sessionState.questions.size) { qIndex ->
                        val qItem = sessionState.questions[qIndex]
                        val ansItem = sessionState.answers[qItem.id]
                        val answered = ansItem?.userResponseJson != null
                        val flagged = ansItem?.isFlagged == true
                        OutlinedButton(
                            onClick = {
                                viewModel.moveToQuestion(qIndex)
                                showNavigatorDialog = false
                            },
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Text(
                                text = "${qIndex + 1}${if (flagged) "*" else if (answered) "✓" else ""}",
                                fontWeight = if (qIndex == idx) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showNavigatorDialog = false
                    viewModel.finishActiveSession()
                }) {
                    Text("Submit & Finish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNavigatorDialog = false }) { Text("Close") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { showNavigatorDialog = true }) {
                Icon(Icons.Default.GridView, contentDescription = "Navigator")
                Spacer(Modifier.width(4.dp))
                Text("Q ${idx + 1}/${sessionState.questions.size}", fontWeight = FontWeight.Bold)
            }
            remainingSec?.let { sec ->
                val mins = sec / 60
                val remS = sec % 60
                Text(
                    text = "%02d:%02d".format(mins, remS),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (sec < 300) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
            Row {
                IconButton(onClick = { viewModel.toggleBookmark(question.id) }) {
                    Icon(
                        if (question.id in bookmarkedIds) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark Question"
                    )
                }
                if (!isPractice) {
                    IconButton(onClick = { viewModel.toggleFlag(question.id) }) {
                        Icon(
                            Icons.Default.Flag,
                            contentDescription = "Flag for review",
                            tint = if (answerRecord?.isFlagged == true) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("${question.topicTag} • ${question.difficulty.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(question.stem, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                question.exhibitText?.let { exhibit ->
                    Spacer(Modifier.height(8.dp))
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                        Text(exhibit, modifier = Modifier.padding(10.dp), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                QuestionInteractionCard(
                    payload = question.payload,
                    currentResponse = draftResponse,
                    enabled = !isLocked,
                    onResponseChanged = { newResp ->
                        draftResponse = newResp
                        if (!isPractice) {
                            viewModel.selectAnswerDraft(question.id, newResp)
                        }
                    }
                )
            }

            if (isLocked) {
                item {
                    val wasCorrect = answerRecord?.isCorrect == true
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (wasCorrect) Color(0xFF064E3B).copy(alpha = 0.25f) else MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                if (wasCorrect) "✓ CORRECT" else "✕ INCORRECT",
                                fontWeight = FontWeight.Bold,
                                color = if (wasCorrect) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                            )
                            Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                            question.distractorBreakdown?.let {
                                Text("Why other options are wrong: $it", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!isPractice && idx > 0) {
                OutlinedButton(onClick = { viewModel.moveToQuestion(idx - 1) }, modifier = Modifier.weight(1f)) {
                    Text("Prev")
                }
            }

            if (isPractice && !isLocked) {
                Button(
                    onClick = {
                        val resp = draftResponse ?: return@Button
                        viewModel.submitPracticeQuestion(question, resp)
                    },
                    enabled = draftResponse != null,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Submit Answer")
                }
            } else if (idx < sessionState.questions.lastIndex) {
                Button(onClick = { viewModel.moveToQuestion(idx + 1) }, modifier = Modifier.weight(1f)) {
                    Text("Next Question")
                }
            }

            if (idx == sessionState.questions.lastIndex && (!isPractice || isLocked)) {
                Button(
                    onClick = { viewModel.finishActiveSession() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isPractice) "See Results" else "Submit Exam")
                }
            } else if (!isPractice) {
                OutlinedButton(
                    onClick = { viewModel.finishActiveSession() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Finish Exam")
                }
            }
        }
    }
}

@Composable
private fun QuestionInteractionCard(
    payload: QuestionPayload,
    currentResponse: UserResponse?,
    enabled: Boolean,
    onResponseChanged: (UserResponse) -> Unit
) {
    when (payload) {
        is QuestionPayload.SingleChoice -> {
            val selected = (currentResponse as? UserResponse.Single)?.selectedOptionId
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                payload.options.forEach { opt ->
                    SelectableOptionRow(
                        text = opt.text,
                        selected = selected == opt.id,
                        enabled = enabled,
                        onClick = { onResponseChanged(UserResponse.Single(opt.id)) }
                    )
                }
            }
        }

        is QuestionPayload.MultipleResponse -> {
            val selectedSet = (currentResponse as? UserResponse.Multiple)?.selectedOptionIds?.toSet().orEmpty()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select ${payload.requiredSelections} answers:", style = MaterialTheme.typography.labelMedium)
                payload.options.forEach { opt ->
                    val isChecked = opt.id in selectedSet
                    SelectableOptionRow(
                        text = opt.text,
                        selected = isChecked,
                        enabled = enabled,
                        onClick = {
                            val updated = if (isChecked) selectedSet - opt.id else selectedSet + opt.id
                            onResponseChanged(UserResponse.Multiple(updated.toList()))
                        }
                    )
                }
            }
        }

        is QuestionPayload.TrueFalse -> {
            val selected = (currentResponse as? UserResponse.BooleanChoice)?.answer
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectableOptionRow("True", selected == true, enabled) { onResponseChanged(UserResponse.BooleanChoice(true)) }
                SelectableOptionRow("False", selected == false, enabled) { onResponseChanged(UserResponse.BooleanChoice(false)) }
            }
        }

        is QuestionPayload.LogAnalysisPbq -> {
            val selectedSet = (currentResponse as? UserResponse.Multiple)?.selectedOptionIds?.toSet().orEmpty()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(payload.exhibitTitle, fontWeight = FontWeight.Bold)
                payload.logLines.forEach { line ->
                    val isSelected = line.id in selectedSet
                    SelectableOptionRow(
                        text = line.text,
                        selected = isSelected,
                        enabled = enabled,
                        monospace = true,
                        onClick = {
                            val updated = if (isSelected) selectedSet - line.id else selectedSet + line.id
                            onResponseChanged(UserResponse.Multiple(updated.toList()))
                        }
                    )
                }
            }
        }

        is QuestionPayload.Ordering -> {
            val currentOrder = (currentResponse as? UserResponse.OrderedList)?.orderedIds
                ?: payload.items.map { it.id }
            val itemMap = payload.items.associateBy { it.id }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Use Up/Down arrows to set the proper order:", style = MaterialTheme.typography.labelMedium)
                currentOrder.forEachIndexed { index, id ->
                    val item = itemMap[id] ?: return@forEachIndexed
                    Card(border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${index + 1}. ${item.text}", modifier = Modifier.weight(1f))
                            Row {
                                IconButton(
                                    enabled = enabled && index > 0,
                                    onClick = {
                                        val mutable = currentOrder.toMutableList()
                                        val tmp = mutable[index - 1]
                                        mutable[index - 1] = mutable[index]
                                        mutable[index] = tmp
                                        onResponseChanged(UserResponse.OrderedList(mutable))
                                    }
                                ) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up") }
                                IconButton(
                                    enabled = enabled && index < currentOrder.lastIndex,
                                    onClick = {
                                        val mutable = currentOrder.toMutableList()
                                        val tmp = mutable[index + 1]
                                        mutable[index + 1] = mutable[index]
                                        mutable[index] = tmp
                                        onResponseChanged(UserResponse.OrderedList(mutable))
                                    }
                                ) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down") }
                            }
                        }
                    }
                }
            }
        }

        is QuestionPayload.Matching -> {
            val mappings = (currentResponse as? UserResponse.MatchedMap)?.mappings.orEmpty()
            val targets = remember(payload) { payload.pairs.map { it.target } }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                payload.pairs.forEach { pair ->
                    val chosen = mappings[pair.id] ?: "Tap card to cycle match..."
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled) {
                            val nextIdx = (targets.indexOf(mappings[pair.id]) + 1) % targets.size
                            val updated = mappings + (pair.id to targets[nextIdx])
                            onResponseChanged(UserResponse.MatchedMap(updated))
                        }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(pair.prompt, fontWeight = FontWeight.Bold)
                            Text("Matched: $chosen", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableOptionRow(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    monospace: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(14.dp),
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            style = if (monospace) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ResultsView(summary: SessionSummary, sessionId: String, viewModel: SecForgeViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (summary.passed) "STATUS: PASS" else "STATUS: NEEDS IMPROVEMENT",
                        fontWeight = FontWeight.Bold,
                        color = if (summary.passed) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                    )
                    Text("Score: ${summary.scorePercent}% (${summary.correctCount} / ${summary.totalQuestions})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Time Used: ${summary.timeUsedSeconds / 60}m ${summary.timeUsedSeconds % 60}s")
                }
            }
        }

        item {
            Text("Performance by Domain", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(summary.domainBreakdowns) { dom ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${dom.domainCode} ${dom.domainName}", modifier = Modifier.weight(1f))
                    Text("${dom.accuracyPercent}%", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (summary.weakTopics.isNotEmpty()) {
            item {
                Text("Recommended Study Topics: ${summary.weakTopics.joinToString()}", color = MaterialTheme.colorScheme.error)
            }
        }

        item {
            Button(onClick = { viewModel.openReview(sessionId) }, modifier = Modifier.fillMaxWidth()) {
                Text("Review Every Question")
            }
        }
        item {
            OutlinedButton(onClick = { viewModel.navigateHome() }, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Home")
            }
        }
    }
}

@Composable
private fun ReviewQuestionsView(viewModel: SecForgeViewModel) {
    val loaded by viewModel.loadedSession.collectAsState()
    val state = loaded ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(state.questions.size) { i ->
            val q = state.questions[i]
            val ans = state.answers[q.id]
            val correct = ans?.isCorrect == true
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Question #${i + 1} • ${if (correct) "CORRECT" else "INCORRECT"}",
                        fontWeight = FontWeight.Bold,
                        color = if (correct) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                    )
                    Text(q.stem, fontWeight = FontWeight.SemiBold)
                    Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
