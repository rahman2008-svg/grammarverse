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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.geometricGrid
import com.example.viewmodel.GrammarViewModel
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.geometry.Offset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: GrammarViewModel,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToPractice: (String) -> Unit,
    onNavigateToDictionary: () -> Unit,
    onNavigateToSpeaking: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val progress by viewModel.userProgress.collectAsState()
    val dailyCoach by viewModel.dailyCoachState.collectAsState()
    val scrollState = rememberScrollState()
    val currentLang by viewModel.selectedLanguage.collectAsState()
    var showLanguageMenu by remember { mutableStateOf(false) }

    val languages = listOf("English", "Bengali", "Hindi", "Arabic", "Tamil", "Marathi")
    val flagMap = mapOf(
        "English" to "🇺🇸 English",
        "Bengali" to "🇧🇩 বাংলা",
        "Hindi" to "🇮🇳 हिन्दी",
        "Arabic" to "🇸🇦 العربية",
        "Tamil" to "🇮🇳 தமிழ்",
        "Marathi" to "🇮🇳 मराठी"
    )

    val primaryGrad = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .geometricGrid()
            .verticalScroll(scrollState)
    ) {
        // Hero Header Layer with overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.grammar_universe_1784042792190),
                contentDescription = "Cosmic Universe",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
                        )
                    )
            )

            // Header Control Row (About App & Dynamic Language Selector)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Info / About App Button (Top Left)
                IconButton(
                    onClick = onNavigateToAbout,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("about_app_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "About App",
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Language Selector (Top Right)
                Box {
                    Button(
                        onClick = { showLanguageMenu = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("language_selector_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = "Language",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = flagMap[currentLang] ?: currentLang,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        languages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(text = flagMap[lang] ?: lang) },
                                onClick = {
                                    viewModel.setLanguage(lang)
                                    showLanguageMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Header Content Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = viewModel.translate("app_title"),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = viewModel.translate("subtitle"),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                )
            }
        }

        // Stats Quick Overview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatsCard(
                title = viewModel.translate("streak"),
                value = "${progress.streak} ${if (currentLang == "Bengali") "দিন" else "Days"}",
                icon = Icons.Filled.LocalFireDepartment,
                color = Color(0xFFFF5722),
                modifier = Modifier.weight(1f)
            )
            StatsCard(
                title = viewModel.translate("xp"),
                value = "${progress.xp} XP",
                icon = Icons.Filled.Star,
                color = Color(0xFFFFC107),
                modifier = Modifier.weight(1f)
            )
            StatsCard(
                title = viewModel.translate("time"),
                value = "${progress.learningTimeMinutes} ${if (currentLang == "Bengali") "মি." else "min"}",
                icon = Icons.Filled.Timer,
                color = Color(0xFF00BCD4),
                modifier = Modifier.weight(1f)
            )
        }

        // Level Gauge with XP Slider
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = viewModel.translate("level"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = viewModel.getLevelTitle(progress.level),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(primaryGrad, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${progress.level}",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                val currentLevelXp = progress.xp % 250
                val progressFloat = currentLevelXp.toFloat() / 250f
                
                LinearProgressIndicator(
                    progress = { progressFloat },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "$currentLevelXp / 250 XP ${if (currentLang == "Bengali") "পরবর্তী স্তরের জন্য" else "to Next Level"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }

        // UNIQUE FEATURE: Daily English Coach Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = "Coach",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = viewModel.translate("daily_coach"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = viewModel.translate("tasks_desc"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                DailyTaskRow(
                    title = viewModel.translate("learn_words"),
                    isDone = dailyCoach.isDailyCoachWordsDone,
                    xpReward = "+50 XP",
                    onClick = {
                        onNavigateToDictionary()
                        viewModel.markDailyWordsCompleted()
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                DailyTaskRow(
                    title = viewModel.translate("do_practice"),
                    isDone = dailyCoach.isDailyCoachQuestionsDone,
                    xpReward = "+50 XP",
                    onClick = {
                        onNavigateToPractice("MCQ")
                        viewModel.markDailyQuestionsCompleted()
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                DailyTaskRow(
                    title = viewModel.translate("do_speaking"),
                    isDone = dailyCoach.isDailyCoachSpeakingDone,
                    xpReward = "+50 XP",
                    onClick = {
                        onNavigateToSpeaking()
                        viewModel.markDailySpeakingCompleted()
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                DailyTaskRow(
                    title = viewModel.translate("do_writing"),
                    isDone = dailyCoach.isDailyCoachWritingDone,
                    xpReward = "+50 XP",
                    onClick = {
                        onNavigateToCourse("Writing")
                        viewModel.markDailyWritingCompleted()
                    }
                )
            }
        }

        // UNIQUE FEATURE: Grammar Map (Skill Tree)
        Text(
            text = viewModel.translate("grammar_map"),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GrammarMapNode(
                    title = "Basic English",
                    subtitle = "Alphabet, Parts of Speech, Articles",
                    progress = progress.basicProgress,
                    isUnlocked = true,
                    onClick = { onNavigateToCourse("Beginner") }
                )
                
                GrammarMapConnector()

                GrammarMapNode(
                    title = "Sentence Master",
                    subtitle = "Tenses, Voice, Modals",
                    progress = progress.sentenceMasterProgress,
                    isUnlocked = progress.level >= 2,
                    onClick = { if (progress.level >= 2) onNavigateToCourse("Intermediate") }
                )

                GrammarMapConnector()

                GrammarMapNode(
                    title = "Grammar Expert",
                    subtitle = "Complex Sentences, Clauses, Styles",
                    progress = progress.grammarExpertProgress,
                    isUnlocked = progress.level >= 3,
                    onClick = { if (progress.level >= 3) onNavigateToCourse("Advanced") }
                )

                GrammarMapConnector()

                GrammarMapNode(
                    title = "English Champion",
                    subtitle = "Writing Academy & Academic Prep",
                    progress = progress.englishChampionProgress,
                    isUnlocked = progress.level >= 4,
                    onClick = { if (progress.level >= 4) onNavigateToCourse("Writing") }
                )
            }
        }

        // Gamification Achievements: Badge Room
        Text(
            text = "Scholar Badge Room",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BadgeItem(
                name = "Bronze Novice",
                description = "Started learning journey",
                icon = Icons.Filled.School,
                color = Color(0xFFCD7F32),
                isUnlocked = progress.level >= 1
            )
            BadgeItem(
                name = "Silver Scholar",
                description = "Unlocked level 2+",
                icon = Icons.Filled.MenuBook,
                color = Color(0xFFC0C0C0),
                isUnlocked = progress.level >= 2
            )
            BadgeItem(
                name = "Golden Guru",
                description = "Unlocked level 3+",
                icon = Icons.Filled.EmojiEvents,
                color = Color(0xFFFFD700),
                isUnlocked = progress.level >= 3
            )
            BadgeItem(
                name = "Streak Hero",
                description = "Maintained a streak",
                icon = Icons.Filled.LocalFireDepartment,
                color = Color(0xFFFF5722),
                isUnlocked = progress.streak > 0
            )
            BadgeItem(
                name = "Master Mind",
                description = "Completed 3 lessons",
                icon = Icons.Filled.WorkspacePremium,
                color = Color(0xFF9C27B0),
                isUnlocked = progress.completedLessons.split(",").filter { it.isNotBlank() }.size >= 3
            )
        }
    }
}

@Composable
fun StatsCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DailyTaskRow(
    title: String,
    isDone: Boolean,
    xpReward: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .testTag("daily_task_$title"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = "Status",
                tint = if (isDone) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = if (isDone) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                )
            )
        }
        
        Text(
            text = xpReward,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun GrammarMapNode(
    title: String,
    subtitle: String,
    progress: Int,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("map_node_$title"),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
        ),
        border = BorderStroke(
            width = if (isUnlocked) 1.5.dp else 1.dp,
            color = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 1.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isUnlocked) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                    contentDescription = "Status",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
                if (isUnlocked) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress.toFloat() / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f)
                    )
                }
            }
        }
    }
}

@Composable
fun GrammarMapConnector() {
    val strokeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    Canvas(
        modifier = Modifier
            .width(2.dp)
            .height(32.dp)
    ) {
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        drawLine(
            color = strokeColor,
            start = Offset(size.width / 2, 0f),
            end = Offset(size.width / 2, size.height),
            strokeWidth = 3f,
            pathEffect = pathEffect
        )
    }
}

@Composable
fun BadgeItem(
    name: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    isUnlocked: Boolean
) {
    Card(
        modifier = Modifier
            .width(130.dp)
            .height(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) color.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        if (isUnlocked) color.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = if (isUnlocked) color else Color.Gray.copy(alpha = 0.4f),
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                color = if (isUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    }
}
