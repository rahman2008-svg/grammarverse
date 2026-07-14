package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DashboardUiState(
    val progress: UserProgress = UserProgress(),
    val activeDailyCoachWords: List<DictionaryWord> = emptyList(),
    val activeDailyCoachQuestions: List<Question> = emptyList(),
    val isDailyCoachWordsDone: Boolean = false,
    val isDailyCoachQuestionsDone: Boolean = false,
    val isDailyCoachSpeakingDone: Boolean = false,
    val isDailyCoachWritingDone: Boolean = false
)

class GrammarViewModel(private val repository: GrammarRepository) : ViewModel() {

    // Localization State
    private val _selectedLanguage = MutableStateFlow("Bengali")
    val selectedLanguage = _selectedLanguage.asStateFlow()

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    private val translations = mapOf(
        "Bengali" to mapOf(
            "app_title" to "GrammarVerse (গ্রামারভার্স)",
            "welcome" to "শুভ সকাল 👋",
            "subtitle" to "ব্যাকরণ শিখুন, অনুশীলন করুন, সুন্দর কথা বলুন।",
            "continue_learning" to "শেখা চালিয়ে যান",
            "streak" to "দৈনিক স্ট্রাইক",
            "xp" to "মোট এক্সপি",
            "time" to "ব্যয়িত সময়",
            "level" to "বর্তমান স্তর",
            "daily_coach" to "দৈনিক ইংরেজি কোচ",
            "tasks_desc" to "বিশাল পুরস্কারের জন্য এই ৪টি কাজ সম্পন্ন করুন!",
            "grammar_map" to "আপনার গ্রামার ম্যাপ যাত্রা",
            "badge_room" to "পণ্ডিত ব্যাজ রুম",
            "learn_words" to "৫টি নতুন শব্দ শিখুন",
            "do_practice" to "১০টি গ্রামার প্রশ্ন সমাধান করুন",
            "do_speaking" to "১টি স্পিকিং প্র্যাকটিস সম্পন্ন করুন",
            "do_writing" to "১টি রাইটিং একাডেমি টপিক পড়ুন",
            "nav_home" to "ড্যাশবোর্ড",
            "nav_learn" to "শিখুন",
            "nav_practice" to "অনুশীলন",
            "nav_speak" to "কথা বলুন",
            "nav_words" to "শব্দাবলী"
        ),
        "English" to mapOf(
            "app_title" to "GrammarVerse",
            "welcome" to "Good Morning 👋",
            "subtitle" to "Learn Grammar. Practice. Speak Better.",
            "continue_learning" to "Continue Learning",
            "streak" to "Daily Streak",
            "xp" to "Total XP",
            "time" to "Time Spent",
            "level" to "Current Grade Level",
            "daily_coach" to "DAILY ENGLISH COACH",
            "tasks_desc" to "Complete these 4 tasks for massive rewards!",
            "grammar_map" to "Your Grammar Map Journey",
            "badge_room" to "Scholar Badge Room",
            "learn_words" to "Learn 5 Vocabulary Words",
            "do_practice" to "Attempt 10 Grammar Practice Questions",
            "do_speaking" to "Complete 1 Speaking Workout",
            "do_writing" to "Review 1 Writing Academy Lesson",
            "nav_home" to "Dashboard",
            "nav_learn" to "Learn",
            "nav_practice" to "Practice",
            "nav_speak" to "Speak",
            "nav_words" to "Words"
        ),
        "Hindi" to mapOf(
            "app_title" to "GrammarVerse (व्याकरण)",
            "welcome" to "शुभ प्रभात 👋",
            "subtitle" to "व्याकरण सीखें। अभ्यास करें। बेहतर बोलें।",
            "continue_learning" to "सीखना जारी रखें",
            "streak" to "दैनिक स्ट्रीक",
            "xp" to "कुल एक्सपी",
            "time" to "बिताया गया समय",
            "level" to "वर्तमान ग्रेड स्तर",
            "daily_coach" to "दैनिक अंग्रेजी कोच",
            "tasks_desc" to "भारी पुरस्कारों के लिए इन 4 कार्यों को पूरा करें!",
            "grammar_map" to "आपकी व्याकरण मानचित्र यात्रा",
            "badge_room" to "विद्वान बैज कक्ष",
            "learn_words" to "5 शब्दावली शब्द सीखें",
            "do_practice" to "10 व्याकरण अभ्यास प्रश्नों का प्रयास करें",
            "do_speaking" to "1 स्पीकिंग वर्कआउट पूरा करें",
            "do_writing" to "1 राइटिंग एकेडमी पाठ की समीक्षा करें",
            "nav_home" to "डैशबोर्ड",
            "nav_learn" to "सीखें",
            "nav_practice" to "अभ्यास",
            "nav_speak" to "बोलें",
            "nav_words" to "शब्द"
        ),
        "Arabic" to mapOf(
            "app_title" to "GrammarVerse (القواعد)",
            "welcome" to "صباح الخير 👋",
            "subtitle" to "تعلم القواعد. تدرب. تحدث بشكل أفضل.",
            "continue_learning" to "مواصلة التعلم",
            "streak" to "السلسلة اليومية",
            "xp" to "إجمالي النقاط",
            "time" to "الوقت المستغرق",
            "level" to "مستوى الصف الحالي",
            "daily_coach" to "مدرب اللغة الإنجليزية اليومي",
            "tasks_desc" to "أكمل هذه المهام الأربع للحصول على مكافآت ضخمة!",
            "grammar_map" to "رحلة خريطة القواعد الخاصة بك",
            "badge_room" to "غرفة شارات العلماء",
            "learn_words" to "تعلم 5 كلمات مفردات جديدة",
            "do_practice" to "حاول الإجابة على 10 أسئلة لقواعد اللغة",
            "do_speaking" to "أكمل تمرينًا واحدًا للتحدث",
            "do_writing" to "راجع درسًا واحدًا من أكاديمية الكتابة",
            "nav_home" to "الرئيسية",
            "nav_learn" to "تعلم",
            "nav_practice" to "تدريب",
            "nav_speak" to "تحدث",
            "nav_words" to "القاموس"
        ),
        "Tamil" to mapOf(
            "app_title" to "GrammarVerse (இலக்கணம்)",
            "welcome" to "காலை வணக்கம் 👋",
            "subtitle" to "இலக்கணம் கற்றுக்கொள்ளுங்கள். பயிற்சி செய்யுங்கள். சிறப்பாகப் பேசுங்கள்.",
            "continue_learning" to "தொடர்ந்து கற்கவும்",
            "streak" to "தினசரி தொடர்ச்சி",
            "xp" to "மொத்த எக்ஸ்பி",
            "time" to "செலவிட்ட நேரம்",
            "level" to "தற்போதைய நிலை",
            "daily_coach" to "தினசரி ஆங்கில பயிற்சியாளர்",
            "tasks_desc" to "பெரிய வெகுமதிகளைப் பெற இந்த 4 பணிகளையும் முடிக்கவும்!",
            "grammar_map" to "உங்கள் இலக்கண வரைபடப் பயணம்",
            "badge_room" to "அறிஞர் பேட்ஜ் அறை",
            "learn_words" to "5 புதிய சொற்களைக் கற்றுக்கொள்ளுங்கள்",
            "do_practice" to "10 இலக்கணப் பயிற்சிக் கேள்விகளை முயற்சிக்கவும்",
            "do_speaking" to "1 பேச்சுப் பயிற்சியை முடிக்கவும்",
            "do_writing" to "1 எழுத்துப் பயிற்சிப் பாடத்தை மதிப்பாய்வு செய்யவும்",
            "nav_home" to "டாஷ்போர்டு",
            "nav_learn" to "கற்க",
            "nav_practice" to "பயிற்சி",
            "nav_speak" to "பேச",
            "nav_words" to "சொற்கள்"
        ),
        "Marathi" to mapOf(
            "app_title" to "GrammarVerse (व्याकरण)",
            "welcome" to "शुभ प्रभात 👋",
            "subtitle" to "व्याकरण सराव करा. अधिक चांगले बोला.",
            "continue_learning" to "शिकणे सुरू ठेवा",
            "streak" to "दैनिक स्ट्रीक",
            "xp" to "एकूण एक्सपी",
            "time" to "घालवलेला वेळ",
            "level" to "सध्याची पातळी",
            "daily_coach" to "दैनिक इंग्रजी प्रशिक्षक",
            "tasks_desc" to "मोठ्या बक्षिसांसाठी ही ४ कामे पूर्ण करा!",
            "grammar_map" to "तुमचा व्याकरण नकाशा प्रवास",
            "badge_room" to "स्कॉलर बॅज रूम",
            "learn_words" to "५ नवीन शब्द शिका",
            "do_practice" to "१० व्याकरण सराव प्रश्नांचा प्रयत्न करा",
            "do_speaking" to "१ बोलण्याचा सराव पूर्ण करा",
            "do_writing" to "१ लेखन अकादमीच्या धड्याचे पुनरावलोकन करा",
            "nav_home" to "डॅशबोर्ड",
            "nav_learn" to "शिका",
            "nav_practice" to "सराव",
            "nav_speak" to "बोला",
            "nav_words" to "शब्दसंग्रह"
        )
    )

    fun translate(key: String): String {
        val lang = selectedLanguage.value
        val langMap = translations[lang] ?: translations["English"]!!
        return langMap[key] ?: translations["English"]!![key] ?: key
    }

    fun getLevelTitle(level: Int): String {
        return when {
            level < 5 -> when (selectedLanguage.value) {
                "Bengali" -> "Beginner (শিক্ষানবিস)"
                "Hindi" -> "Beginner (शुरुआती)"
                "Arabic" -> "Beginner (مبتدئ)"
                "Tamil" -> "Beginner (தொடக்கநிலை)"
                "Marathi" -> "Beginner (नवशिक्या)"
                else -> "Beginner"
            }
            level < 20 -> when (selectedLanguage.value) {
                "Bengali" -> "Grammar Student (ব্যাকরণ শিক্ষার্থী)"
                "Hindi" -> "Grammar Student (व्याकरण छात्र)"
                "Arabic" -> "Grammar Student (طالب القواعد)"
                "Tamil" -> "Grammar Student (இலக்கண மாணவர்)"
                "Marathi" -> "Grammar Student (व्याकरण विद्यार्थी)"
                else -> "Grammar Student"
            }
            level < 50 -> when (selectedLanguage.value) {
                "Bengali" -> "Grammar Expert (ব্যাকরণ বিশেষজ্ঞ)"
                "Hindi" -> "Grammar Expert (व्याकरण विशेषज्ञ)"
                "Arabic" -> "Grammar Expert (خبير القواعد)"
                "Tamil" -> "Grammar Expert (இலக்கண நிபுணர்)"
                "Marathi" -> "Grammar Expert (व्याकरण तज्ज्ञ)"
                else -> "Grammar Expert"
            }
            else -> when (selectedLanguage.value) {
                "Bengali" -> "English Master (ইংরেজি মাস্টার)"
                "Hindi" -> "English Master (अंग्रेजी मास्टर)"
                "Arabic" -> "English Master (أستاذ الإنجليزية)"
                "Tamil" -> "English Master (ஆங்கில மாஸ்டர்)"
                "Marathi" -> "English Master (इंग्रजी मास्टर)"
                else -> "English Master"
            }
        }
    }

    // Progress State
    val userProgress: StateFlow<UserProgress> = repository.userProgress
        .map { it ?: UserProgress() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProgress())

    // Mistakes State
    val mistakes: StateFlow<List<GrammarMistake>> = repository.mistakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Custom Quizzes State
    val customQuizzes: StateFlow<List<CustomQuiz>> = repository.customQuizzes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dictionary State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val filteredDictionary: StateFlow<List<DictionaryWord>> = _searchQuery
        .combine(flowOf(repository.dictionary)) { query, words ->
            if (query.isBlank()) {
                words
            } else {
                words.filter {
                    it.word.contains(query, ignoreCase = true) ||
                    it.meaning.contains(query, ignoreCase = true) ||
                    it.synonym.contains(query, ignoreCase = true)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.dictionary)

    // Daily Coach State
    private val _dailyCoachState = MutableStateFlow(DashboardUiState())
    val dailyCoachState = _dailyCoachState.asStateFlow()

    // Test Practice Engine State
    private val _practiceQuestions = MutableStateFlow<List<Question>>(emptyList())
    val practiceQuestions = _practiceQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswer = MutableStateFlow<String?>(null)
    val selectedAnswer = _selectedAnswer.asStateFlow()

    private val _isAnswerChecked = MutableStateFlow(false)
    val isAnswerChecked = _isAnswerChecked.asStateFlow()

    private val _isCorrect = MutableStateFlow(false)
    val isCorrect = _isCorrect.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()

    private val _testCompleted = MutableStateFlow(false)
    val testCompleted = _testCompleted.asStateFlow()

    init {
        // Initialize daily coach elements
        viewModelScope.launch {
            val words = repository.dictionary.shuffled().take(5)
            val ques = repository.questions.shuffled().take(10)
            _dailyCoachState.value = DashboardUiState(
                activeDailyCoachWords = words,
                activeDailyCoachQuestions = ques
            )
            checkAndUpdateStreak()
        }
    }

    private fun checkAndUpdateStreak() {
        viewModelScope.launch {
            val progress = userProgress.value
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            if (progress.lastStreakDate != today) {
                val newStreak = if (progress.lastStreakDate == getYesterdayDate()) {
                    progress.streak + 1
                } else if (progress.lastStreakDate == today) {
                    progress.streak
                } else {
                    1 // Streak reset or started
                }
                
                // Keep progress up to date
                val updated = progress.copy(
                    streak = newStreak,
                    lastStreakDate = today
                )
                repository.saveUserProgress(updated)
            }
        }
    }

    private fun getYesterdayDate(): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DATE, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    // Daily Coach Interactivity
    fun markDailyWordsCompleted() {
        _dailyCoachState.update { it.copy(isDailyCoachWordsDone = true) }
        addXp(50)
    }

    fun markDailySpeakingCompleted() {
        _dailyCoachState.update { it.copy(isDailyCoachSpeakingDone = true) }
        addXp(50)
    }

    fun markDailyWritingCompleted() {
        _dailyCoachState.update { it.copy(isDailyCoachWritingDone = true) }
        addXp(50)
    }

    fun markDailyQuestionsCompleted() {
        _dailyCoachState.update { it.copy(isDailyCoachQuestionsDone = true) }
        addXp(50)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // XP and levels handler
    fun addXp(amount: Int) {
        viewModelScope.launch {
            val current = userProgress.value
            val newXp = current.xp + amount
            val newLevel = (newXp / 250) + 1 // 250 XP per level
            
            // Recompute custom level progress metrics
            val basicProg = (newXp * 100 / 250).coerceAtMost(100)
            val sentProg = if (newLevel > 1) ((newXp - 250) * 100 / 250).coerceIn(0, 100) else 0
            val gramProg = if (newLevel > 2) ((newXp - 500) * 100 / 250).coerceIn(0, 100) else 0
            val champProg = if (newLevel > 3) ((newXp - 750) * 100 / 500).coerceIn(0, 100) else 0

            val updated = current.copy(
                xp = newXp,
                level = newLevel,
                basicProgress = basicProg,
                sentenceMasterProgress = sentProg,
                grammarExpertProgress = gramProg,
                englishChampionProgress = champProg
            )
            repository.saveUserProgress(updated)
        }
    }

    fun completeLesson(lessonId: String) {
        viewModelScope.launch {
            val progress = userProgress.value
            val currentList = progress.completedLessons.split(",").filter { it.isNotBlank() }.toMutableList()
            if (!currentList.contains(lessonId)) {
                currentList.add(lessonId)
                val updatedListString = currentList.joinToString(",")
                val updated = progress.copy(completedLessons = updatedListString)
                repository.saveUserProgress(updated)
                addXp(20) // Lesson complete rewards (+20 XP)
            }
        }
    }

    fun trackLearningTime(minutes: Int) {
        viewModelScope.launch {
            val progress = userProgress.value
            val updated = progress.copy(learningTimeMinutes = progress.learningTimeMinutes + minutes)
            repository.saveUserProgress(updated)
        }
    }

    // Test Engine Logic
    fun startTest(type: QuestionType?, category: String? = null, topic: String? = null) {
        val isInfinite = category == "INFINITE" || category == "SSC" || category == "HSC" || category == "IELTS" || category == "TOEFL" || category == "Job"
        if (isInfinite) {
            val generatedList = mutableListOf<Question>()
            val selectedCat = category ?: "General"
            for (i in 1..25) {
                val seed = (System.currentTimeMillis() + i * 47).toInt()
                generatedList.add(QuestionGenerator.generateQuestion(seed, selectedCat))
            }
            _practiceQuestions.value = generatedList
        } else {
            val filtered = repository.questions.filter {
                (type == null || it.type == type) &&
                (category == null || it.category == category) &&
                (topic == null || it.topic == topic)
            }.shuffled()
            _practiceQuestions.value = filtered.ifEmpty { repository.questions.shuffled() }
        }
        _currentQuestionIndex.value = 0
        _selectedAnswer.value = null
        _isAnswerChecked.value = false
        _isCorrect.value = false
        _score.value = 0
        _testCompleted.value = false
    }

    fun selectAnswer(answer: String) {
        if (!_isAnswerChecked.value) {
            _selectedAnswer.value = answer
        }
    }

    fun checkAnswer() {
        val currentQ = _practiceQuestions.value.getOrNull(_currentQuestionIndex.value) ?: return
        val selected = _selectedAnswer.value ?: return
        
        _isAnswerChecked.value = true
        val correct = selected.trim().equals(currentQ.correctAnswer.trim(), ignoreCase = true)
        _isCorrect.value = correct
        
        if (correct) {
            _score.value = _score.value + 1
            addXp(15)
        } else {
            // Save to Mistake Trainer automatically
            saveMistake(currentQ)
        }
    }

    private fun saveMistake(q: Question) {
        viewModelScope.launch {
            val incorrectOption = _selectedAnswer.value ?: "No answer"
            
            // Build error analysis
            val mistake = GrammarMistake(
                incorrectSentence = if (q.type == QuestionType.ERROR_CORRECTION) q.text else "Input: ${q.text} -> Chosen: $incorrectOption",
                correctSentence = "Correct: ${q.correctAnswer}",
                explanation = q.explanation,
                topic = q.topic
            )
            repository.addMistake(mistake)
        }
    }

    fun nextQuestion() {
        val nextIdx = _currentQuestionIndex.value + 1
        if (nextIdx < _practiceQuestions.value.size) {
            _currentQuestionIndex.value = nextIdx
            _selectedAnswer.value = null
            _isAnswerChecked.value = false
            _isCorrect.value = false
        } else {
            _testCompleted.value = true
        }
    }

    // Teacher mode custom quizzes
    fun publishCustomQuiz(title: String, creator: String, q1Text: String, q1Ans: String, q1Opt: List<String>) {
        viewModelScope.launch {
            // Serialize simple questions as a custom JSON string representation
            val qJson = """
                [
                  {
                    "text": "$q1Text",
                    "options": ${q1Opt.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }},
                    "correctAnswer": "$q1Ans",
                    "explanation": "Custom question prepared by teacher $creator."
                  }
                ]
            """.trimIndent()

            val quiz = CustomQuiz(
                title = title,
                creatorName = creator,
                questionsJson = qJson
            )
            repository.createCustomQuiz(quiz)
            addXp(40) // XP reward for creating materials
        }
    }

    fun deleteMistake(id: Int) {
        viewModelScope.launch {
            repository.removeMistake(id)
        }
    }

    // Static content exposed to UI
    fun getLessonsList(): List<Lesson> = repository.lessons
    fun getBengaliLessonsList(): List<Lesson> = repository.bengaliLessons
    fun getWritingLessonsList(): List<WritingLesson> = repository.writingAcademyLessons
    fun getSpeakingLessonsList(): List<SpeakingLesson> = repository.speakingLessons
}
