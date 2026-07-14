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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Lesson
import com.example.data.WritingLesson
import com.example.ui.components.geometricGrid
import com.example.viewmodel.GrammarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseScreen(
    viewModel: GrammarViewModel,
    initialTab: String = "Beginner"
) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    val progress by viewModel.userProgress.collectAsState()
    val scrollState = rememberScrollState()

    val tabs = listOf("Beginner", "Intermediate", "Advanced", "Writing", "Translation")
    val displayNames = mapOf(
        "Beginner" to "Beginner",
        "Intermediate" to "Intermediate",
        "Advanced" to "Advanced",
        "Writing" to "Writing Academy",
        "Translation" to "বাংলা থেকে ইংরেজি"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .geometricGrid()
    ) {
        // App Bar
        TopAppBar(
            title = {
                Text(
                    text = "GrammarVerse Course",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        // Scrollable Tabs Row
        ScrollableTabRow(
            selectedTabIndex = tabs.indexOf(selectedTab),
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Text(
                            text = displayNames[tab] ?: tab,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Lessons List Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            when (selectedTab) {
                "Writing" -> {
                    WritingAcademySection(viewModel = viewModel)
                }
                "Translation" -> {
                    BengaliTranslationSection(viewModel = viewModel)
                }
                else -> {
                    StandardLessonsSection(viewModel = viewModel, level = selectedTab)
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun StandardLessonsSection(viewModel: GrammarViewModel, level: String) {
    // Filter standard lessons
    val allLessons = viewModel.getLessonsList().filter { it.level.equals(level, ignoreCase = true) }
    val progress by viewModel.userProgress.collectAsState()
    val completedList = progress.completedLessons.split(",").filter { it.isNotBlank() }

    if (allLessons.isEmpty()) {
        EmptyLessonsState()
    } else {
        allLessons.forEach { lesson ->
            val isCompleted = completedList.contains(lesson.id)
            LessonItemCard(
                lesson = lesson,
                isCompleted = isCompleted,
                onMarkCompleted = { viewModel.completeLesson(lesson.id) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun WritingAcademySection(viewModel: GrammarViewModel) {
    val writingLessons = viewModel.getWritingLessonsList()
    val progress by viewModel.userProgress.collectAsState()
    val completedList = progress.completedLessons.split(",").filter { it.isNotBlank() }

    writingLessons.forEach { lesson ->
        val isCompleted = completedList.contains(lesson.id)
        WritingAcademyCard(
            lesson = lesson,
            isCompleted = isCompleted,
            onMarkCompleted = { viewModel.completeLesson(lesson.id) }
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun BengaliTranslationSection(viewModel: GrammarViewModel) {
    val bngLessons = viewModel.getBengaliLessonsList()
    val progress by viewModel.userProgress.collectAsState()
    val completedList = progress.completedLessons.split(",").filter { it.isNotBlank() }

    bngLessons.forEach { lesson ->
        val isCompleted = completedList.contains(lesson.id)
        BengaliTranslationCard(
            lesson = lesson,
            isCompleted = isCompleted,
            onMarkCompleted = { viewModel.completeLesson(lesson.id) }
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

// Mini Question helper structures
data class MiniQuestion(
    val text: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String
)

fun getBengaliExplanation(id: String): String {
    return when (id) {
        "beg_1" -> "ইংরেজি বর্ণমালায় ২৬টি বর্ণ বা অক্ষর রয়েছে। এদের মধ্যে ৫টি Vowel (A, E, I, O, U) এবং বাকি ২১টি Consonant। নাম, স্থান বা গুরুত্বপূর্ণ শব্দের প্রথম অক্ষর সর্বদা Capital Letter (বড় হাতের) হয়।"
        "beg_2" -> "বাক্যে শব্দগুলির ভূমিকা বা কাজের উপর ভিত্তি করে ৮টি ভাগে ভাগ করা হয়, যাকে Parts of Speech বলা হয়। এগুলো হলো: Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction, এবং Interjection।"
        "beg_3" -> "ইংরেজি বাক্যের মূল কাঠামো হলো Subject (কর্তা) + Verb (ক্রিয়া) + Object (कर्म)। Subject কাজটি করে, Verb কাজটি বোঝায় এবং Object কাজটি গ্রহণ করে।"
        "beg_4" -> "A, An, এবং The-কে Article বলা হয়। অনির্দিষ্ট সাধারণ জিনিসের পূর্বে A বা An বসে, আর নির্দিষ্ট কিছুর পূর্বে The বসে। শব্দের উচ্চারণ Vowel-এর মতো হলে An এবং Consonant-এর মতো হলে A বসে।"
        "beg_5" -> "যেসব Noun গণনা করা যায় সেগুলোকে Countable Noun বলে (जैसे: কলম, বই)। আর যা পরিমাপ করা যায় কিন্তু গণনা করা যায় না, সেগুলোকে Uncountable Noun বলে (যেমন: পানি, চিনি, উপদেশ)।"
        "beg_6" -> "Noun-এর পুনরাবৃত্তি এড়াতে তার পরিবর্তে Pronoun বা সর্বনাম ব্যবহৃত হয় (যেমন: I, He, She, They, We)। বাক্যে Pronoun-এর অবস্থান অনুযায়ী এর রূপ পরিবর্তিত হয় (Subjective, Objective, Possessive)।"
        "int_1" -> "ইংরেজিতে কাল বা Tense মূলত ১২ প্রকার। এটি কোনো কাজ সম্পন্ন হওয়ার সময় নির্ধারণ করে। auxiliary verbs (যেমন: do, have, be) এবং main verb-এর রূপ জানা অত্যন্ত জরুরি।"
        "int_2" -> "কর্তা নিজে কাজ করলে তা Active Voice (যেমন: The boy wrote a letter)। আর কর্মের ওপর জোর দিলে তা Passive Voice (যেমন: A letter was written by the boy)।"
        "int_3" -> "কারও কথা সরাসরি উদ্ধৃত করলে তা Direct Speech (যেমন: He said, 'I am ill')। আর অন্যের কথা নিজের ভাষায় বললে তা Indirect Speech (যেমন: He said that he was ill)।"
        "int_4" -> "स्थान, সময় বা দিক নির্দেশ করতে Preposition (যেমন: in, on, at, under) ব্যবহৃত হয়। নির্দিষ্ট সময়ের পূর্বে At, দিনের পূর্বে On এবং মাস/বছরের পূর্বে In বসে।"
        "int_5" -> "একাধিক শব্দ, ক্লজ বা বাক্যকে যুক্ত করতে Conjunction (যেমন: and, but, or, because, although) ব্যবহৃত হয়।"
        else -> "এই পাঠটি ভালো করে পড়ুন এবং নিয়মগুলো মেনে বাক্য গঠন ও অনুশীলনের মাধ্যমে আপনার ইংরেজি দক্ষতা বৃদ্ধি করুন।"
    }
}

fun getMiniQuestions(id: String): List<MiniQuestion> {
    return when (id) {
        "beg_1" -> listOf(
            MiniQuestion("Identify the vowel in the list:", listOf("B", "K", "E", "Z"), "E", "E is a vowel. Vowels are A, E, I, O, U."),
            MiniQuestion("Which of these should always start with a capital letter?", listOf("river", "country name", "book", "car"), "country name", "Proper nouns (like country names) must start with a capital letter."),
            MiniQuestion("How many letters are in the English alphabet?", listOf("24", "26", "28", "21"), "26", "The English alphabet has exactly 26 letters.")
        )
        "beg_2" -> listOf(
            MiniQuestion("Identify the noun in: 'The happy dog barked.'", listOf("happy", "dog", "barked", "The"), "dog", "Dog is the name of an animal, which is a noun."),
            MiniQuestion("What part of speech is 'quickly' in: 'He ran quickly'?", listOf("Noun", "Verb", "Adjective", "Adverb"), "Adverb", "Quickly modifies the verb 'ran', so it is an adverb."),
            MiniQuestion("Which word is an adjective in: 'She wore a beautiful dress'?", listOf("She", "wore", "beautiful", "dress"), "beautiful", "Beautiful describes the noun 'dress', so it is an adjective.")
        )
        "beg_3" -> listOf(
            MiniQuestion("In 'John kicked the ball', what is the Subject?", listOf("John", "kicked", "ball", "the"), "John", "John is the subject performing the action of kicking."),
            MiniQuestion("What is the correct sentence order in English?", listOf("Subject + Object + Verb", "Subject + Verb + Object", "Verb + Subject + Object", "Object + Verb + Subject"), "Subject + Verb + Object", "The standard order is Subject + Verb + Object (SVO)."),
            MiniQuestion("Identify the object in: 'We love grammar.'", listOf("We", "love", "grammar", "none"), "grammar", "Grammar receives the action of loving, so it is the object.")
        )
        "beg_4" -> listOf(
            MiniQuestion("Choose the correct article: 'He is ___ university student.'", listOf("a", "an", "the", "no article"), "a", "'University' starts with a consonant 'Y' sound, so 'a' is correct."),
            MiniQuestion("Choose the correct article: 'I have ___ apple.'", listOf("a", "an", "the", "no article"), "an", "'Apple' starts with a vowel sound, so 'an' is correct."),
            MiniQuestion("Identify the sentence with correct article usage:", listOf("He is an honest man.", "He is a honest man.", "He is the honest man.", "An university is big."), "He is an honest man.", "'Honest' starts with a vowel sound (silent 'h'), so 'an honest' is correct.")
        )
        "beg_5" -> listOf(
            MiniQuestion("Which of these is an uncountable noun?", listOf("chair", "apple", "information", "pen"), "information", "Information cannot be counted; it is uncountable."),
            MiniQuestion("Select the correct countable noun plural:", listOf("advices", "furnitures", "books", "waters"), "books", "Book is countable, so 'books' is correct. Advice and furniture are uncountable."),
            MiniQuestion("Choose the correct word: 'How ___ milk is in the fridge?'", listOf("many", "much", "few", "more"), "much", "'Milk' is uncountable, so we use 'much'.")
        )
        "beg_6" -> listOf(
            MiniQuestion("Identify the subjective pronoun:", listOf("him", "me", "she", "us"), "she", "'She' is in the subjective case."),
            MiniQuestion("Which is correct?", listOf("Me and John went home.", "John and I went home.", "John and me went home.", "I and John went home."), "John and I went home.", "Subjective pronoun 'I' must be used for subjects. John is placed first for politeness."),
            MiniQuestion("This laptop is _____.", listOf("my", "me", "mine", "I"), "mine", "'Mine' is the possessive pronoun used here.")
        )
        "int_1" -> listOf(
            MiniQuestion("Which tense represents a regular habit?", listOf("Present Continuous", "Present Simple", "Present Perfect", "Past Simple"), "Present Simple", "Present Simple is used to describe habits and routines."),
            MiniQuestion("Identify the Present Perfect tense:", listOf("I had slept.", "I slept.", "I have slept.", "I am sleeping."), "I have slept.", "'have/has + past participle' is Present Perfect."),
            MiniQuestion("By next year, they ___ finished the project.", listOf("will", "will have", "has", "shall"), "will have", "Future Perfect uses 'will have' + past participle.")
        )
        "int_2" -> listOf(
            MiniQuestion("Convert to Passive: 'She writes letters.'", listOf("Letters was written by her.", "Letters are written by her.", "Letters are wrote by her.", "Letters written by her."), "Letters are written by her.", "Letters (plural) + are + past participle (written) + by her."),
            MiniQuestion("What is the past participle of 'fly'?", listOf("flew", "flied", "flown", "flying"), "flown", "The verb forms are fly (V1), flew (V2), flown (V3)."),
            MiniQuestion("Identify the Passive sentence:", listOf("The dog bit me.", "I was bitten by the dog.", "The dog was biting me.", "Dog bit."), "I was bitten by the dog.", "This sentence uses 'was' + past participle + by actor.")
        )
        "int_3" -> listOf(
            MiniQuestion("In indirect narration, 'am' shifts to:", listOf("had been", "was/were", "is", "be"), "was/were", "Present Simple shifts to Past Simple in reported speech."),
            MiniQuestion("Convert: He said, 'I run daily.'", listOf("He said that he ran daily.", "He said that he runs daily.", "He said he run daily.", "He says he ran daily."), "He said that he ran daily.", "Tense shifts from present simple to past simple ('ran')."),
            MiniQuestion("In indirect narration, 'tomorrow' shifts to:", listOf("the next day", "yesterday", "that day", "then"), "the next day", "'Tomorrow' shifts to 'the next day' or 'the following day'.")
        )
        "int_4" -> listOf(
            MiniQuestion("Choose the correct preposition: 'He is proficient ___ English.'", listOf("at", "in", "with", "on"), "in", "'Proficient' is followed by 'in'."),
            MiniQuestion("Choose the correct preposition: 'We will meet ___ Monday.'", listOf("at", "on", "in", "by"), "on", "We use 'on' for days of the week."),
            MiniQuestion("Choose the correct preposition: 'The flight departs ___ 8 AM.'", listOf("on", "at", "in", "for"), "at", "We use 'at' for precise times.")
        )
        "int_5" -> listOf(
            MiniQuestion("Identify the coordinating conjunction (FANBOYS):", listOf("although", "because", "but", "while"), "but", "'But' is a coordinating conjunction."),
            MiniQuestion("Complete: '___ it was raining, we went out.'", listOf("But", "Although", "Because", "Or"), "Although", "'Although' shows contrast between rain and going out."),
            MiniQuestion("Choose: 'Neither John ___ his sister came.'", listOf("or", "nor", "and", "but"), "nor", "'Neither' is paired with 'nor'.")
        )
        else -> listOf(
            MiniQuestion("Choose the correct form: 'He ___ to the office daily.'", listOf("go", "goes", "going", "gone"), "goes", "Singular subject requires 'goes'."),
            MiniQuestion("Choose the correct word: 'I have ___ friends.'", listOf("much", "many", "little", "any"), "many", "'Friends' is countable, so 'many' is used."),
            MiniQuestion("Which sentence is correct?", listOf("She don't like tea.", "She doesn't likes tea.", "She doesn't like tea.", "She not like tea."), "She doesn't like tea.", "'doesn't' is followed by the base verb form 'like'.")
        )
    }
}

@Composable
fun LessonItemCard(
    lesson: Lesson,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var activeQuizType by remember { mutableStateOf<String?>(null) } // null, "PRACTICE", "MINI_TEST"

    // Mini Test States
    val miniQuestions = remember(lesson.id) { getMiniQuestions(lesson.id) }
    var miniTestIndex by remember { mutableStateOf(0) }
    var miniTestScore by remember { mutableStateOf(0) }
    var miniTestCompleted by remember { mutableStateOf(false) }
    var miniSelectedAnswer by remember { mutableStateOf<String?>(null) }
    var miniAnswerChecked by remember { mutableStateOf(false) }

    // Practice States (Quick offline practice generation)
    var practiceIndex by remember { mutableStateOf(0) }
    var practiceScore by remember { mutableStateOf(0) }
    var practiceCompleted by remember { mutableStateOf(false) }
    var practiceSelectedAnswer by remember { mutableStateOf<String?>(null) }
    var practiceAnswerChecked by remember { mutableStateOf(false) }
    val practiceQuestions = remember(lesson.id) {
        val rand = kotlin.random.Random(lesson.id.hashCode())
        List(5) { i -> com.example.data.QuestionGenerator.generateQuestion(rand.nextInt(1000) + i, "LessonPractice") }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("lesson_card_${lesson.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayCircle,
                        contentDescription = "Status",
                        tint = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = lesson.level,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    
                    // SECTION 1: Rule / নিয়ম
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "📜 Rule / নিয়ম:",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lesson.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    // SECTION 2: Examples / উদাহরণ
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "💡 Examples / উদাহরণ:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    lesson.examples.forEach { (label, value) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // SECTION 3: Bengali Explanation / বাংলা ব্যাখ্যা
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        border = BorderStroke(1.dp, Color(0xFF81C784))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "🇧🇩 বাংলা Explanation:",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = getBengaliExplanation(lesson.id),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF1B5E20),
                                lineHeight = 20.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Practice and Mini Test buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                activeQuizType = "PRACTICE"
                                practiceIndex = 0
                                practiceScore = 0
                                practiceCompleted = false
                                practiceSelectedAnswer = null
                                practiceAnswerChecked = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.FitnessCenter, contentDescription = "Practice")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Practice Topic", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                activeQuizType = "MINI_TEST"
                                miniTestIndex = 0
                                miniTestScore = 0
                                miniTestCompleted = false
                                miniSelectedAnswer = null
                                miniAnswerChecked = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.AssignmentTurnedIn, contentDescription = "Mini Test")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mini Test", fontSize = 12.sp)
                        }
                    }

                    // ACTIVE WORKOUT INTERACTIVE PANELS
                    AnimatedVisibility(
                        visible = activeQuizType != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (activeQuizType == "MINI_TEST") "📝 MINI TEST SESSION" else "🎯 PRACTICE WORKOUT",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { activeQuizType = null }) {
                                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close Workout")
                                    }
                                }

                                if (activeQuizType == "MINI_TEST") {
                                    // Mini Test Engine
                                    if (!miniTestCompleted) {
                                        val q = miniQuestions.getOrNull(miniTestIndex)
                                        if (q != null) {
                                            Text(
                                                text = "Question ${miniTestIndex + 1} of ${miniQuestions.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = q.text,
                                                fontWeight = FontWeight.Medium,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))

                                            q.options.forEach { opt ->
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                        .clickable {
                                                            if (!miniAnswerChecked) miniSelectedAnswer = opt
                                                        },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (miniSelectedAnswer == opt) MaterialTheme.colorScheme.primaryContainer
                                                        else MaterialTheme.colorScheme.surface
                                                    ),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (miniSelectedAnswer == opt) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                                    )
                                                ) {
                                                    Text(
                                                        text = opt,
                                                        modifier = Modifier.padding(12.dp),
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            if (miniAnswerChecked) {
                                                val isCorrect = miniSelectedAnswer == q.correctAnswer
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                                    )
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Text(
                                                            text = if (isCorrect) "✅ Correct!" else "❌ Incorrect",
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = q.explanation,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = {
                                                        if (miniSelectedAnswer == q.correctAnswer) {
                                                            miniTestScore++
                                                        }
                                                        if (miniTestIndex + 1 < miniQuestions.size) {
                                                            miniTestIndex++
                                                            miniSelectedAnswer = null
                                                            miniAnswerChecked = false
                                                        } else {
                                                            miniTestCompleted = true
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Next Question")
                                                }
                                            } else {
                                                Button(
                                                    onClick = { miniAnswerChecked = true },
                                                    enabled = miniSelectedAnswer != null,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Check Answer")
                                                }
                                            }
                                        }
                                    } else {
                                        // Completed Test Summary
                                        Text(
                                            text = "Mini Test Completed!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Your Score: $miniTestScore / ${miniQuestions.size}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        if (miniTestScore == miniQuestions.size) {
                                            Text(
                                                text = "Perfect Score! Lesson Mastered! 🎉 (+20 XP Granted)",
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        } else {
                                            Text(
                                                text = "Good job! Try again to score a perfect 100%.",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                if (miniTestScore == miniQuestions.size) {
                                                    onMarkCompleted()
                                                }
                                                activeQuizType = null
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Return to Course")
                                        }
                                    }
                                } else {
                                    // Practice Mode Engine
                                    if (!practiceCompleted) {
                                        val q = practiceQuestions.getOrNull(practiceIndex)
                                        if (q != null) {
                                            Text(
                                                text = "Practice Question ${practiceIndex + 1} of ${practiceQuestions.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = q.text,
                                                fontWeight = FontWeight.Medium,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))

                                            q.options.forEach { opt ->
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                        .clickable {
                                                            if (!practiceAnswerChecked) practiceSelectedAnswer = opt
                                                        },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (practiceSelectedAnswer == opt) MaterialTheme.colorScheme.secondaryContainer
                                                        else MaterialTheme.colorScheme.surface
                                                    ),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (practiceSelectedAnswer == opt) MaterialTheme.colorScheme.secondary
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                                    )
                                                ) {
                                                    Text(
                                                        text = opt,
                                                        modifier = Modifier.padding(12.dp),
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            if (practiceAnswerChecked) {
                                                val isCorrect = practiceSelectedAnswer == q.correctAnswer
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                                    )
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Text(
                                                            text = if (isCorrect) "✅ Correct!" else "❌ Incorrect",
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = q.explanation,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = {
                                                        if (practiceSelectedAnswer == q.correctAnswer) {
                                                            practiceScore++
                                                        }
                                                        if (practiceIndex + 1 < practiceQuestions.size) {
                                                            practiceIndex++
                                                            practiceSelectedAnswer = null
                                                            practiceAnswerChecked = false
                                                        } else {
                                                            practiceCompleted = true
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Next Practice Question")
                                                }
                                            } else {
                                                Button(
                                                    onClick = { practiceAnswerChecked = true },
                                                    enabled = practiceSelectedAnswer != null,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Check Practice")
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Practice Complete!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Score: $practiceScore / ${practiceQuestions.size}",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = { activeQuizType = null },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Finish Practice")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (!isCompleted) {
                        Button(
                            onClick = onMarkCompleted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("complete_lesson_btn_${lesson.id}")
                        ) {
                            Icon(imageVector = Icons.Filled.DoneAll, contentDescription = "Complete")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark Done (+20 XP)")
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF4CAF50).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Filled.Check, contentDescription = "Done", tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lesson Completed!", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WritingAcademyCard(
    lesson: WritingLesson,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("writing_card_${lesson.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Create,
                        contentDescription = "Writing",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Genre: ${lesson.type}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Text(
                        text = "Format & Framework:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = lesson.format,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sample Writing: '${lesson.sampleTitle}'",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = lesson.sampleContent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Golden Rules for Success:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    lesson.keyTips.forEach { tip ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.StarRate,
                                contentDescription = "Tip",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isCompleted) {
                        Button(
                            onClick = onMarkCompleted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Filled.DoneAll, contentDescription = "Complete")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark Academy Topic Done (+30 XP)")
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF4CAF50).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Filled.Check, contentDescription = "Done", tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Topic Completed!", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BengaliTranslationCard(
    lesson: Lesson,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("translation_card_${lesson.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = "Translate",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = lesson.title.split("(").firstOrNull()?.trim() ?: lesson.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "বাংলা থেকে ইংরেজি অনুবাদ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "বাংলা বাক্য:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = lesson.content.substringBefore("ইংরেজি अनुवाद:").replace("বাংলা:", "").trim(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "ইংরেজি অনুবাদ:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = lesson.content.substringAfter("ইংরেজি অনুবাদ:").replace("\"", "").trim(),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Grammar Explanation (ব্যাকরণ বিশ্লেষণ):",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = lesson.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "আরো উদাহরণ:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    lesson.examples.forEach { (bng, eng) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "বাংলা: $bng",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "English: $eng",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isCompleted) {
                        Button(
                            onClick = onMarkCompleted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Filled.DoneAll, contentDescription = "Complete")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark Lesson Done (+30 XP)")
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF4CAF50).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Filled.Check, contentDescription = "Done", tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lesson Completed!", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyLessonsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.MenuBook,
            contentDescription = "No lessons",
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No lessons available under this category.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
