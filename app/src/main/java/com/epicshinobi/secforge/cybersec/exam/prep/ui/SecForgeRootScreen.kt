package com.epicshinobi.secforge.cybersec.exam.prep.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecForgeRootScreen(viewModel: SecForgeViewModel = hiltViewModel()) {
    val route by viewModel.route.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("SecForge: Cyber Exam Prep", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("by Epic Shinobi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = route) {
                is ScreenRoute.Home -> HomeDashboard(viewModel)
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
private fun HomeDashboard(viewModel: SecForgeViewModel) {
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
            Text("Certification Tracks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(certs) { cert ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.openCertification(cert.id) },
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
                        AssistChip(onClick = { viewModel.openCertification(cert.id) }, label = { Text("Practice Domains") })
                        AssistChip(onClick = { viewModel.openCertification(cert.id) }, label = { Text("Exam Simulation") })
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "© 2026 Epic Shinobi. All rights reserved.\nIndependent cybersecurity certification preparation tool. Not affiliated with or endorsed by CompTIA.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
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
                Text("Official Blueprint Questions: ${bp.questionCount} (scaled to available bank if smaller)")
                Text("Time Limit: ${bp.durationSeconds / 60} minutes")
                Text("Passing Score: ${bp.passingScorePercent}%")
                Text("Mode Rules: Answers are NOT revealed during the exam. Timer continues across screen rotation and backgrounding.")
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

    val idx = sessionState.session.currentIndex.coerceIn(0, (sessionState.questions.size - 1).coerceAtLeast(0))
    val question = sessionState.questions.getOrNull(idx) ?: return
    val answerRecord = sessionState.answers[question.id]
    val isPractice = sessionState.session.mode == SessionMode.PRACTICE.name
    val isLocked = isPractice && (answerRecord?.isSubmitted == true)
    val savedResponse = remember(answerRecord?.userResponseJson) { viewModel.parseResponse(answerRecord?.userResponseJson) }

    var draftResponse by remember(question.id, savedResponse) { mutableStateOf(savedResponse) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header bar: Progress + Timer + Bookmark + Flag
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Question ${idx + 1} / ${sessionState.questions.size}", fontWeight = FontWeight.Bold)
            remainingSec?.let { sec ->
                val mins = sec / 60
                val remS = sec % 60
                Text(
                    text = "TIME %02d:%02d".format(mins, remS),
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

        Spacer(Modifier.height(8.dp))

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
                            containerColor = if (wasCorrect) Color(0xFF064E3B).copy(alpha = 0.2f) else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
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

        Spacer(Modifier.height(12.dp))

        // Bottom Controls
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!isPractice && idx > 0) {
                OutlinedButton(onClick = { viewModel.moveToQuestion(idx - 1) }, modifier = Modifier.weight(1f)) {
                    Text("Previous")
                }
            }

            if (isPractice && !isLocked) {
                Button(
                    onClick = { draftResponse?.let { viewModel.submitPracticeQuestion(question, it) } },
                    enabled = draftResponse != null,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Submit Answer")
                }
            } else if (idx < sessionState.questions.lastIndex) {
                Button(onClick = { viewModel.moveToQuestion(idx + 1) }, modifier = Modifier.weight(1f)) {
                    Text("Next Question")
                }
            } else {
                Button(onClick = { viewModel.finishActiveSession() }, modifier = Modifier.weight(1f)) {
                    Text(if (isPractice) "Finish Practice" else "Submit Exam")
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
            val targets = remember(payload) { payload.pairs.map { it.target }.shuffled() }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                payload.pairs.forEach { pair ->
                    val chosen = mappings[pair.id] ?: "Tap to cycle match..."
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
                    Text(if (summary.passed) "STATUS: PASS" else "STATUS: NEEDS IMPROVEMENT", fontWeight = FontWeight.Bold, color = if (summary.passed) Color(0xFF10B981) else MaterialTheme.colorScheme.error)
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
