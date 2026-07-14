package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomQuiz
import com.example.data.GrammarMistake
import com.example.data.QuestionType
import com.example.ui.components.geometricGrid
import com.example.viewmodel.GrammarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    viewModel: GrammarViewModel,
    onNavigateToTestPlayer: (String, String?, String?) -> Unit
) {
    val scrollState = rememberScrollState()
    val mistakes by viewModel.mistakes.collectAsState()
    val customQuizzes by viewModel.customQuizzes.collectAsState()

    var showTeacherMode by remember { mutableStateOf(false) }
    var showMistakesTrainer by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Practice Engine",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .geometricGrid()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            // Mistake Trainer Alert & Quick Access
            if (mistakes.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    ),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.error, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReportProblem,
                                contentDescription = "Mistakes",
                                tint = Color.White
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mistake Trainer Alert!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "You have ${mistakes.size} saved mistakes. Train and eliminate them now!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }

                        Button(
                            onClick = { showMistakesTrainer = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text("Fix", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Main Practice Modes Grid
            Text(
                text = "Core Workout Modes",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PracticeModeCard(
                    title = "MCQ Test",
                    description = "Traditional 4-option questions",
                    icon = Icons.Filled.ListAlt,
                    color = Color(0xFF673AB7),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTestPlayer("MCQ", null, null) }
                )
                PracticeModeCard(
                    title = "Fill in Blank",
                    description = "Choose appropriate particles",
                    icon = Icons.Filled.Edit,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTestPlayer("FILL_IN_THE_BLANK", null, null) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PracticeModeCard(
                    title = "Error Repair",
                    description = "Identify and correct bad syntax",
                    icon = Icons.Filled.Spellcheck,
                    color = Color(0xFFF44336),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTestPlayer("ERROR_CORRECTION", null, null) }
                )
                PracticeModeCard(
                    title = "Sentence Build",
                    description = "Rearrange jumbled phrasing",
                    icon = Icons.Filled.AltRoute,
                    color = Color(0xFFFF9800),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToTestPlayer("REARRANGEMENT", null, null) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quiz Battle Against Bot
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToTestPlayer("BATTLE", null, null) }
                    .testTag("quiz_battle_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlashOn,
                            contentDescription = "Battle",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "QUIZ BATTLE (Simulated PvP)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Race against an offline AI bot partner to answer grammar questions! Fast taps win bonus XP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "Go")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Exam Prep Section
            Text(
                text = "Academic Exam Preparation",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExamPrepRow(title = "SSC English Prep", questionsCount = "20 Questions", icon = Icons.Filled.School) {
                    onNavigateToTestPlayer("MCQ", "SSC", null)
                }
                ExamPrepRow(title = "HSC English Grammar", questionsCount = "15 Questions", icon = Icons.Filled.HistoryEdu) {
                    onNavigateToTestPlayer("MCQ", "HSC", null)
                }
                ExamPrepRow(title = "IELTS Basic Builder", questionsCount = "25 Questions", icon = Icons.Filled.Public) {
                    onNavigateToTestPlayer("MCQ", "IELTS", null)
                }
                ExamPrepRow(title = "TOEFL Practice Tests", questionsCount = "30 Questions", icon = Icons.Filled.Analytics) {
                    onNavigateToTestPlayer("MCQ", "TOEFL", null)
                }
                ExamPrepRow(title = "Job Entry Exams Prep", questionsCount = "50 Questions", icon = Icons.Filled.Work) {
                    onNavigateToTestPlayer("MCQ", "Job Exam", null)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Teacher Mode Expandable
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTeacherMode = !showTeacherMode }
                    .testTag("teacher_mode_toggle"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(imageVector = Icons.Filled.CoPresent, contentDescription = "Teacher", tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "TEACHER MODE (Custom Quizzes)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(imageVector = if (showTeacherMode) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = "Expand")
                    }

                    AnimatedVisibility(visible = showTeacherMode) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            Text(
                                text = "Create and distribute custom grammar homework questions offline for your student group here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            TeacherQuizCreator(viewModel = viewModel)

                            if (customQuizzes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Active Homework Quizzes:",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                customQuizzes.forEach { quiz ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = quiz.title, fontWeight = FontWeight.Bold)
                                                Text(text = "Created by: ${quiz.creatorName}", style = MaterialTheme.typography.labelSmall)
                                            }
                                            Button(
                                                onClick = { onNavigateToTestPlayer("MCQ", null, quiz.title) },
                                                contentPadding = PaddingValues(horizontal = 12.dp)
                                            ) {
                                                Text("Solve")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Mistake Trainer Dialog sheet
    if (showMistakesTrainer) {
        AlertDialog(
            onDismissRequest = { showMistakesTrainer = false },
            confirmButton = {
                TextButton(onClick = { showMistakesTrainer = false }) {
                    Text("Close")
                }
            },
            title = {
                Text("Grammar Mistake Trainer", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Here are sentences where you made mistakes previously. Practice matching similar styles to build permanent accuracy!",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    mistakes.forEach { mistake ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = mistake.topic,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteMistake(mistake.id) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = mistake.incorrectSentence, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                                Text(text = mistake.correctSentence, color = Color(0xFF4CAF50), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = mistake.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun PracticeModeCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(130.dp)
            .clickable(onClick = onClick)
            .testTag("practice_mode_$title"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
            }

            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
        }
    }
}

@Composable
fun ExamPrepRow(
    title: String,
    questionsCount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("exam_row_$title"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.secondary)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(text = questionsCount, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Icon(imageVector = Icons.Filled.ArrowForwardIos, contentDescription = "Go", modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun TeacherQuizCreator(viewModel: GrammarViewModel) {
    var quizTitle by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }
    var qText by remember { mutableStateOf("") }
    var qAns by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Compose New Homework Homework Assignment", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            
            OutlinedTextField(
                value = quizTitle,
                onValueChange = { quizTitle = it },
                label = { Text("Quiz Title (e.g., Tense Assignment)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = teacherName,
                onValueChange = { teacherName = it },
                label = { Text("Teacher Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = qText,
                onValueChange = { qText = it },
                label = { Text("Question Text (e.g., He _____ to school yesterday.)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = qAns,
                onValueChange = { qAns = it },
                label = { Text("Correct Answer") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = optionA,
                    onValueChange = { optionA = it },
                    label = { Text("Option A") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = optionB,
                    onValueChange = { optionB = it },
                    label = { Text("Option B") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Button(
                onClick = {
                    if (quizTitle.isNotBlank() && qText.isNotBlank() && qAns.isNotBlank()) {
                        viewModel.publishCustomQuiz(
                            title = quizTitle,
                            creator = teacherName.ifBlank { "Guest Teacher" },
                            q1Text = qText,
                            q1Ans = qAns,
                            q1Opt = listOf(qAns, optionA.ifBlank { "goes" }, optionB.ifBlank { "going" }).shuffled()
                        )
                        // Clear form
                        quizTitle = ""
                        qText = ""
                        qAns = ""
                        optionA = ""
                        optionB = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Create")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publish Homework Quiz")
            }
        }
    }
}
