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
import com.example.data.Question
import com.example.data.QuestionType
import com.example.ui.components.geometricGrid
import com.example.viewmodel.GrammarViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestPlayerScreen(
    viewModel: GrammarViewModel,
    questionType: String,
    category: String? = null,
    customQuizTitle: String? = null,
    onNavigateBack: () -> Unit
) {
    val typeEnum = try {
        QuestionType.valueOf(questionType)
    } catch (e: Exception) {
        null
    }

    // Load active questions on enter
    LaunchedEffect(key1 = questionType, key2 = category, key3 = customQuizTitle) {
        if (customQuizTitle != null) {
            // Teacher Custom homework mode
            viewModel.startTest(null, null, null)
        } else {
            viewModel.startTest(typeEnum, category)
        }
    }

    val questions by viewModel.practiceQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswer by viewModel.selectedAnswer.collectAsState()
    val isChecked by viewModel.isAnswerChecked.collectAsState()
    val isCorrect by viewModel.isCorrect.collectAsState()
    val score by viewModel.score.collectAsState()
    val isCompleted by viewModel.testCompleted.collectAsState()

    // Simulated PvP Battle scores
    var rivalScore by remember { mutableStateOf(0) }
    var battleTimerSeconds by remember { mutableStateOf(15) }
    val isBattleMode = questionType == "BATTLE"

    // Rivals AI automated climber loop
    LaunchedEffect(key1 = isBattleMode, key2 = currentIndex, key3 = isCompleted) {
        if (isBattleMode && !isCompleted && questions.isNotEmpty()) {
            battleTimerSeconds = 15
            // Rival bot has a chance to answer correctly every question!
            delay(4000 + (1000..5000).random().toLong())
            if (!isChecked && !isCompleted) {
                rivalScore += if (listOf(true, true, false).random()) 1 else 0
            }
        }
    }

    // Battle Timer countdown
    LaunchedEffect(key1 = isBattleMode, key2 = currentIndex, key3 = isCompleted) {
        if (isBattleMode && !isCompleted && questions.isNotEmpty()) {
            while (battleTimerSeconds > 0 && !isChecked) {
                delay(1000)
                battleTimerSeconds--
            }
            if (battleTimerSeconds == 0 && !isChecked) {
                // Auto check as incorrect on timeout
                viewModel.selectAnswer("Time Out!")
                viewModel.checkAnswer()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isBattleMode) "⚔️ QUIZ BATTLE Arena" else "Practice workout",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .geometricGrid()
        ) {
            if (questions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (isCompleted) {
                TestResultsSummary(
                    score = score,
                    rivalScore = rivalScore,
                    isBattleMode = isBattleMode,
                    totalQuestions = questions.size,
                    onClose = onNavigateBack
                )
            } else {
                val currentQ = questions.getOrNull(currentIndex) ?: return@Scaffold

                // Progress Bar Indicator
                LinearProgressIndicator(
                    progress = { (currentIndex.toFloat() / questions.size.toFloat()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                )

                // Battle Arena Status Header
                if (isBattleMode) {
                    BattleArenaHeader(
                        yourScore = score,
                        rivalScore = rivalScore,
                        timerSeconds = battleTimerSeconds
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1} of ${questions.size}",
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Score: $score",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                // Question Card & Options
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Topic: ${currentQ.topic}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentQ.text,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 28.sp
                            )
                        }
                    }

                    // Options List
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val options = if (currentQ.type == QuestionType.FILL_IN_THE_BLANK) currentQ.options else currentQ.options
                        options.forEach { option ->
                            val isSelected = selectedAnswer == option
                            val optionColor = when {
                                isChecked && option == currentQ.correctAnswer -> Color(0xFF4CAF50)
                                isChecked && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }

                            val optionTextColor = when {
                                isChecked && option == currentQ.correctAnswer -> Color.White
                                isChecked && isSelected && !isCorrect -> Color.White
                                isSelected -> Color.White
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isChecked) { viewModel.selectAnswer(option) }
                                    .testTag("option_$option"),
                                colors = CardDefaults.cardColors(containerColor = optionColor),
                                border = if (!isSelected && !isChecked) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = optionTextColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isChecked && option == currentQ.correctAnswer) {
                                        Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Correct", tint = Color.White)
                                    } else if (isChecked && isSelected && !isCorrect) {
                                        Icon(imageVector = Icons.Filled.Cancel, contentDescription = "Incorrect", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // Explanation & Feedback Area
                    AnimatedVisibility(
                        visible = isChecked,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                        contentDescription = "Feedback",
                                        tint = if (isCorrect) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = if (isCorrect) "Correct Match!" else "Incorrect. Let's learn:",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentQ.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }

                    // Actions Button
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (!isChecked) {
                                viewModel.checkAnswer()
                            } else {
                                viewModel.nextQuestion()
                            }
                        },
                        enabled = selectedAnswer != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("action_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (!isChecked) "CHECK ANSWER" else "NEXT QUESTION",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun BattleArenaHeader(
    yourScore: Int,
    rivalScore: Int,
    timerSeconds: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("YOU", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Text("$yourScore pts", fontWeight = FontWeight.Black, fontSize = 22.sp)
            }

            // Countdown Timer ring
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        if (timerSeconds <= 5) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$timerSeconds",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = if (timerSeconds <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AI SCHOLAR", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                Text("$rivalScore pts", fontWeight = FontWeight.Black, fontSize = 22.sp, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun TestResultsSummary(
    score: Int,
    rivalScore: Int,
    isBattleMode: Boolean,
    totalQuestions: Int,
    onClose: () -> Unit
) {
    val scorePercentage = (score.toFloat() / totalQuestions.toFloat() * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (scorePercentage >= 60) Icons.Filled.EmojiEvents else Icons.Filled.SentimentDissatisfied,
                contentDescription = "Result Icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = if (scorePercentage >= 80) "Exceptional Performance!"
            else if (scorePercentage >= 60) "Good Progress!"
            else "Keep Practicing!",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )

        if (isBattleMode) {
            val won = score > rivalScore
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (won) "🏆 YOU WON THE BATTLE!" else "💀 RIVAL BOT OUT-SOLVED YOU!",
                fontWeight = FontWeight.Black,
                color = if (won) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Final Battle Score: $score vs $rivalScore",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(0.9f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "ACCURACY SCORE", style = MaterialTheme.typography.labelSmall)
                Text(text = "$scorePercentage%", style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.primary)
                Text(text = "Answered $score out of $totalQuestions correctly", style = MaterialTheme.typography.bodyMedium)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                val xpAward = score * 15 + (if (isBattleMode && score > rivalScore) 100 else 0)
                Text(
                    text = "+$xpAward XP Gained",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(50.dp)
                .testTag("close_results_btn")
        ) {
            Text("RETURN TO PRACTICE", fontWeight = FontWeight.Bold)
        }
    }
}
