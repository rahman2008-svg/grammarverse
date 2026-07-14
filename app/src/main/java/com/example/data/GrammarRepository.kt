package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

enum class QuestionType {
    MCQ, FILL_IN_THE_BLANK, ERROR_CORRECTION, REARRANGEMENT, BATTLE
}

data class Lesson(
    val id: String,
    val title: String,
    val level: String, // "Beginner", "Intermediate", "Advanced", "Writing", "Translation"
    val content: String,
    val examples: List<Pair<String, String>>, // e.g. Left/Right or Bengali/English
    val explanation: String
)

data class Question(
    val id: String,
    val type: QuestionType,
    val category: String, // "SSC", "HSC", "IELTS", "TOEFL", "Job", "General"
    val topic: String,
    val text: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val explanation: String
)

data class DictionaryWord(
    val word: String,
    val partOfSpeech: String,
    val meaning: String,
    val synonym: String,
    val antonym: String,
    val example: String
)

data class SpeakingLesson(
    val id: String,
    val title: String,
    val category: String, // "Conversation", "Common Sentences", "Pronunciation", "Reading"
    val text: String,
    val translation: String = "",
    val details: String = ""
)

data class WritingLesson(
    val id: String,
    val title: String,
    val type: String, // "Paragraph", "Email", "Letter", "Essay", "Story"
    val format: String,
    val sampleTitle: String,
    val sampleContent: String,
    val keyTips: List<String>
)

class GrammarRepository(private val dao: GrammarDao) {

    // Database Ops
    val userProgress: Flow<UserProgress?> = dao.getUserProgress()
    val mistakes: Flow<List<GrammarMistake>> = dao.getAllMistakes()
    val customQuizzes: Flow<List<CustomQuiz>> = dao.getAllCustomQuizzes()

    suspend fun saveUserProgress(progress: UserProgress) = dao.saveUserProgress(progress)
    suspend fun addMistake(mistake: GrammarMistake) = dao.insertMistake(mistake)
    suspend fun removeMistake(id: Int) = dao.deleteMistake(id)
    suspend fun createCustomQuiz(quiz: CustomQuiz) = dao.insertCustomQuiz(quiz)

    // Complete Offline Grammar Course
    val lessons = listOf(
        // Beginner Level
        Lesson(
            id = "beg_1",
            title = "Alphabet & Letter Cases",
            level = "Beginner",
            content = "The English alphabet has 26 letters: 5 vowels (A, E, I, O, U) and 21 consonants. Letters can be written in uppercase (A, B, C) or lowercase (a, b, c).",
            examples = listOf(
                "Vowels" to "A, E, I, O, U are vowels. They produce open sounds.",
                "Consonants" to "B, C, D, F, G, etc. are consonants. They involve friction or blocking of air."
            ),
            explanation = "Every syllable in English must contain a vowel sound. Letter case matters for nouns: proper nouns (names, places) always start with capital letters."
        ),
        Lesson(
            id = "beg_2",
            title = "Parts of Speech",
            level = "Beginner",
            content = "Words are categorized into 8 parts of speech based on their function in a sentence: Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction, and Interjection.",
            examples = listOf(
                "Noun" to "A name of a person, place, or thing. Example: 'London', 'Happiness', 'John'.",
                "Verb" to "An action or state of being. Example: 'run', 'is', 'speak'.",
                "Adjective" to "Describes or modifies a noun. Example: 'beautiful', 'blue', 'smart'."
            ),
            explanation = "Understanding parts of speech is the absolute foundation of sentence structure. A single word can act as different parts of speech depending on its context."
        ),
        Lesson(
            id = "beg_3",
            title = "Basic Sentence Structure",
            level = "Beginner",
            content = "The simplest sentence structure in English consists of a Subject and a Verb (S + V) or Subject, Verb, and Object (S + V + O).",
            examples = listOf(
                "Subject + Verb" to "The baby sleeps.",
                "Subject + Verb + Object" to "She reads a magazine."
            ),
            explanation = "The Subject is who or what does the action, while the Verb is the action itself. The Object receives the action of the verb."
        ),
        Lesson(
            id = "beg_4",
            title = "Articles (A, An, The)",
            level = "Beginner",
            content = "Articles define nouns as specific or unspecific. 'A' and 'An' are indefinite (general), whereas 'The' is definite (specific). Use 'an' before vowel sounds.",
            examples = listOf(
                "General Noun" to "I saw an elephant at the zoo. (Any elephant)",
                "Specific Noun" to "The elephant looked tired. (The specific elephant we just saw)",
                "Sound Rule" to "A useful tool (starts with consonant 'Y' sound), An hour (starts with silent 'H', vowel sound)."
            ),
            explanation = "Always focus on the pronunciation sound, not just the starting letter. An honest man, a university."
        ),
        Lesson(
            id = "beg_5",
            title = "Nouns (Countable & Uncountable)",
            level = "Beginner",
            content = "Countable nouns are things you can count (e.g., pen, books). Uncountable nouns cannot be counted and have no plural form (e.g., water, advice, furniture).",
            examples = listOf(
                "Countable Plural" to "She has three apples.",
                "Uncountable singular" to "Could you give me some advice? (Not 'advices')"
            ),
            explanation = "Use 'many' or 'few' for countable nouns. Use 'much' or 'little' for uncountable nouns."
        ),
        Lesson(
            id = "beg_6",
            title = "Pronouns & Cases",
            level = "Beginner",
            content = "Pronouns replace nouns to avoid repetition. They have three cases: Subjective (I, he, she), Objective (me, him, her), and Possessive (my, his, hers, mine).",
            examples = listOf(
                "Subjective" to "She is a teacher.",
                "Objective" to "The teacher called her.",
                "Possessive" to "This book is hers."
            ),
            explanation = "Never say 'Me and John went'. Since 'Me' is in objective case, it cannot be a subject. The correct phrase is 'John and I went'."
        ),

        // Intermediate Level
        Lesson(
            id = "int_1",
            title = "All Tenses Masterclass",
            level = "Intermediate",
            content = "English has 12 tenses based on Present, Past, and Future combined with Simple, Continuous, Perfect, and Perfect Continuous aspects.",
            examples = listOf(
                "Present Simple" to "She works daily. (Habit)",
                "Present Perfect" to "I have finished my homework. (Action complete, effect current)",
                "Past Continuous" to "They were playing when it started raining. (Interrupted action)"
            ),
            explanation = "Tenses define the time frame of actions. Pay attention to auxiliary verbs like 'do', 'have', 'be', and how they pair with the main verb's participle form."
        ),
        Lesson(
            id = "int_2",
            title = "Voice Change (Active to Passive)",
            level = "Intermediate",
            content = "Active voice emphasizes the subject performing the action. Passive voice emphasizes the object receiving the action. Formula: Object + Auxiliary 'Be' + Past Participle + By + Subject.",
            examples = listOf(
                "Active" to "The cat chased the mouse.",
                "Passive" to "The mouse was chased by the cat."
            ),
            explanation = "Use passive voice when the actor is unknown, obvious, or less important than the action itself."
        ),
        Lesson(
            id = "int_3",
            title = "Narration (Direct & Indirect Speech)",
            level = "Intermediate",
            content = "Direct speech quotes actual words. Indirect speech reports words with tense shifts (e.g., Present Simple shifts to Past Simple, 'now' shifts to 'then').",
            examples = listOf(
                "Direct" to "He said, 'I am happy.'",
                "Indirect" to "He said that he was happy."
            ),
            explanation = "If the reporting verb (said) is in the past tense, the tenses in reported speech shift backward: present becomes past, past becomes past perfect."
        ),
        Lesson(
            id = "int_4",
            title = "Prepositions (Preposition of Place & Time)",
            level = "Intermediate",
            content = "Prepositions show relationship in time, space, or direction. Common prepositions include 'in', 'on', 'at', 'between', 'among', and appropriate prepositions.",
            examples = listOf(
                "Time" to "At 5 PM, On Monday, In December.",
                "Place" to "At the bus stop, On the table, In the classroom.",
                "Appropriate" to "He is good at mathematics (not 'in'). She agreed with me."
            ),
            explanation = "In refers to enclosed spaces/longer periods. On refers to surfaces/specific days. At refers to precise coordinates/exact times."
        ),
        Lesson(
            id = "int_5",
            title = "Conjunctions & Connectors",
            level = "Intermediate",
            content = "Conjunctions link words, phrases, or clauses. They are Coordinating (FANBOYS), Subordinating (although, because, if), or Correlative (either/or, neither/nor).",
            examples = listOf(
                "Coordinating" to "I like coffee, but she prefers tea.",
                "Subordinating" to "Although it was raining, we went for a run.",
                "Correlative" to "Neither the teacher nor the students were present."
            ),
            explanation = "Correlative conjunctions require subject-verb agreement with the closest noun. In 'Neither John nor his friends are', 'friends' is plural, so 'are' is used."
        ),
        Lesson(
            id = "int_6",
            title = "Modal Auxiliaries",
            level = "Intermediate",
            content = "Modals express ability, permission, obligation, or possibility: can, could, may, might, must, shall, should, will, would.",
            examples = listOf(
                "Ability" to "I can speak three languages.",
                "Obligation" to "You must wear a helmet.",
                "Advice" to "You should sleep early."
            ),
            explanation = "Modal verbs are always followed by the base form of the main verb without 'to' (except for 'ought to' and 'have to')."
        ),

        // Advanced Level
        Lesson(
            id = "adv_1",
            title = "Complex & Compound Sentences",
            level = "Advanced",
            content = "Complex sentences contain one independent clause and at least one dependent clause linked by a subordinating conjunction (since, because, although). Compound sentences join two independent clauses.",
            examples = listOf(
                "Compound" to "He worked hard, and he succeeded.",
                "Complex" to "Because he worked hard, he succeeded."
            ),
            explanation = "A dependent clause cannot stand alone as a sentence. Linking clauses correctly avoids run-on sentences and fragments."
        ),
        Lesson(
            id = "adv_2",
            title = "Idioms & Conversational Metaphors",
            level = "Advanced",
            content = "Idioms are expressions whose meanings cannot be understood from the literal words. They add color, depth, and cultural nuance to speech.",
            examples = listOf(
                "Piece of cake" to "The test was a piece of cake. (Very easy)",
                "Spill the beans" to "Don't spill the beans! (Reveal a secret)",
                "Once in a blue moon" to "She visits once in a blue moon. (Rarely)"
            ),
            explanation = "Advanced speakers use idioms naturally to sound native. Use them selectively; overusing idioms makes writing sound informal or cluttered."
        ),
        Lesson(
            id = "adv_3",
            title = "Phrases vs. Clauses",
            level = "Advanced",
            content = "A phrase is a group of words without a subject-verb pair (e.g., 'in the morning'). A clause contains both a subject and a verb (e.g., 'she laughed').",
            examples = listOf(
                "Noun Phrase" to "The warm, cozy blanket is mine.",
                "Prepositional Phrase" to "He ran into the building."
            ),
            explanation = "Phrases act as single parts of speech. Identifying phrases helps in constructing complex, rhythmically balanced sentences."
        ),
        Lesson(
            id = "adv_4",
            title = "Writing Style & Syntactic Variety",
            level = "Advanced",
            content = "Polished writing combines simple, compound, and complex sentences. Utilizing transitional phrases (furthermore, however, consequently) enhances readability.",
            examples = listOf(
                "Monotonous" to "I woke up. I ate bread. I went to work. (Repetitive)",
                "Polished" to "After waking up, I ate bread and quickly headed to work."
            ),
            explanation = "Avoid repeating the same sentence structure. Start with participial phrases or adverbial clauses to introduce cadence and elegance."
        ),
        Lesson(
            id = "adv_5",
            title = "Academic & Formal Grammar",
            level = "Advanced",
            content = "Academic grammar requires precision. This includes Subject-Verb Agreement with collective nouns, avoiding Dangling Modifiers, and maintaining Parallel Structure.",
            examples = listOf(
                "Faulty Parallelism" to "She likes swimming, dancing, and to cook.",
                "Parallel Structure" to "She likes swimming, dancing, and cooking.",
                "Dangling Modifier" to "Walking down the street, the trees looked green. (Incorrect - trees don't walk!)"
            ),
            explanation = "Parallel structure means using the same pattern of words for two or more ideas of equal importance. This ensures clarity and rhythmic flow."
        )
    )

    // বাংলা থেকে ইংরেজি শেখা - Special Feature (Bengali to English translation & logic)
    val bengaliLessons = listOf(
        Lesson(
            id = "bng_1",
            title = "আমি স্কুলে যাই (Present Simple)",
            level = "Translation",
            content = "বাংলা: \"আমি স্কুলে যাই\"\nইংরেজি অনুবাদ: \"I go to school.\"",
            examples = listOf(
                "সে স্কুলে যায়" to "He goes to school. (Subject He হওয়াই verb-এর সাথে 'es' যুক্ত হয়েছে।)",
                "তারা স্কুলে যায়" to "They go to school."
            ),
            explanation = "গঠনপ্রণালী: Subject + Verb (Present Form) + Object/Extension. কর্তাবাচক (Subject) যদি Third Person Singular (He, She, It, বা কোনো একক নাম) হয়, তবে Verb-এর শেষে s/es বসে।"
        ),
        Lesson(
            id = "bng_2",
            title = "সে একটি বই পড়ছে (Present Continuous)",
            level = "Translation",
            content = "বাংলা: \"সে একটি বই পড়ছে\"\nইংরেজি অনুবাদ: \"He is reading a book.\"",
            examples = listOf(
                "আমি একটি বই পড়ছি" to "I am reading a book.",
                "আমরা বই পড়ছি" to "We are reading books."
            ),
            explanation = "গঠনপ্রণালী: Subject + Am/Is/Are + Verb-ing + Object. বর্তমানে কোনো কাজ চলছে বোঝাতে Present Continuous Tense ব্যবহৃত হয়। I-এর সাথে am, Singular-এর সাথে is, এবং Plural-এর সাথে are বসে।"
        ),
        Lesson(
            id = "bng_3",
            title = "আমি কাজটা করেছি (Present Perfect)",
            level = "Translation",
            content = "বাংলা: \"আমি কাজটা করেছি\"\nইংরেজি অনুবাদ: \"I have done the work.\"",
            examples = listOf(
                "সে কাজটা করেছে" to "He has done the work.",
                "তারা কাজটা করেছে" to "They have done the work."
            ),
            explanation = "গঠনপ্রণালী: Subject + Have/Has + Verb (Past Participle Form) + Object. কোনো কাজ এইমাত্র শেষ হয়েছে কিন্তু তার ফল এখনও বিদ্যমান আছে বোঝালে Present Perfect Tense হয়।"
        ),
        Lesson(
            id = "bng_4",
            title = "আমি সাঁতার কাটতে পারি (Modals)",
            level = "Translation",
            content = "বাংলা: \"আমি সাঁতার কাটতে পারি\"\nইংরেজি অনুবাদ: \"I can swim.\"",
            examples = listOf(
                "তুমি কি আমাকে সাহায্য করতে পারো?" to "Can you help me? (অনুরোধ বা সক্ষমতা জানতে Can ব্যবহৃত হয়।)",
                "সে দ্রুত দৌড়াতে পারে" to "He can run fast."
            ),
            explanation = "গঠনপ্রণালী: Subject + Modal (Can) + Verb (Base Form) + Object. শারীরিক বা মানসিক সক্ষমতা প্রকাশে 'can' ব্যবহৃত হয়। মনে রাখবেন, মডাল ভার্ব-এর পর সরাসরি মূল ভার্ব বসে।"
        ),
        Lesson(
            id = "bng_5",
            title = "আজ বৃষ্টি হতে পারে (Probability)",
            level = "Translation",
            content = "বাংলা: \"আজ বৃষ্টি হতে পারে\"\nইংরেজি অনুবাদ: \"It may rain today.\"",
            examples = listOf(
                "সে আসতে পারে" to "He may come.",
                "আমি কি ভিতরে আসতে পারি?" to "May I come in? (অনুমতি প্রার্থনায় May অত্যন্ত মার্জিত রূপ।)"
            ),
            explanation = "গঠনপ্রণালী: Subject + May + Verb (Base Form). সম্ভাবনা বা নম্র অনুমতি প্রার্থনায় 'may' ব্যবহৃত হয়।"
        ),
        Lesson(
            id = "bng_6",
            title = "কখনো মিথ্যা বলো না (Imperative)",
            level = "Translation",
            content = "বাংলা: \"কখনো মিথ্যা বলো না\"\nইংরেজি অনুবাদ: \"Never tell a lie.\"",
            examples = listOf(
                "সবদা সত্য কথা বলবে" to "Always speak the truth.",
                "এখানে এসো" to "Come here."
            ),
            explanation = "গঠনপ্রণালী: Adverb/Verb + Rest of sentence. আদেশ, উপদেশ, বা অনুরোধমূলক বাক্যে (Imperative Sentence) সরাসরি মূল ভার্ব দিয়ে বাক্য শুরু হয়, এবং Subject (You) সাধারণত উহ্য থাকে।"
        )
    )

    // Practice Questions (Offline engine)
    val questions = listOf(
        Question(
            id = "q_1",
            type = QuestionType.MCQ,
            category = "SSC",
            topic = "Subject-Verb Agreement",
            text = "Neither of the two students _____ selected for the debate competition.",
            options = listOf("was", "were", "are", "have been"),
            correctAnswer = "was",
            explanation = "The pronoun 'neither' is singular and takes a singular verb. Therefore, 'was' is the correct choice."
        ),
        Question(
            id = "q_2",
            type = QuestionType.FILL_IN_THE_BLANK,
            category = "SSC",
            topic = "Prepositions",
            text = "He is exceptionally good _____ painting landscapes.",
            options = listOf("at", "in", "with", "on"),
            correctAnswer = "at",
            explanation = "The adjective 'good' pairs with the preposition 'at' when expressing skill or proficiency. Example: Good at drawing."
        ),
        Question(
            id = "q_3",
            type = QuestionType.ERROR_CORRECTION,
            category = "IELTS",
            topic = "Noun Cases & Quantifiers",
            text = "Identify the incorrect part: 'She gave me some useful advices.'",
            options = listOf("She gave", "me some", "useful", "advices"),
            correctAnswer = "advices",
            explanation = "The word 'advice' is an uncountable noun. It cannot be pluralized as 'advices'. You should say 'some useful advice' or 'some pieces of advice'."
        ),
        Question(
            id = "q_4",
            type = QuestionType.REARRANGEMENT,
            category = "HSC",
            topic = "Sentence Structuring",
            text = "Rearrange: 'is / difficult / English / grammar / not / learning'",
            options = listOf(
                "English grammar is not learning difficult",
                "Learning English grammar is not difficult",
                "Not difficult is learning English grammar",
                "Grammar English is not learning difficult"
            ),
            correctAnswer = "Learning English grammar is not difficult",
            explanation = "'Learning English grammar' acts as the gerund subject phrase, followed by the verb 'is' and the adjective complement 'not difficult'."
        ),
        Question(
            id = "q_5",
            type = QuestionType.MCQ,
            category = "TOEFL",
            topic = "Conditionals",
            text = "If I _____ his number, I would have called him immediately.",
            options = listOf("had", "have", "had had", "would have"),
            correctAnswer = "had had",
            explanation = "This is a Third Conditional sentence expressing an imaginary past scenario. The structure is: If + Past Perfect (had had), would have + past participle."
        ),
        Question(
            id = "q_6",
            type = QuestionType.FILL_IN_THE_BLANK,
            category = "Job Exam",
            topic = "Articles",
            text = "He is _____ honorable officer of the state administrative wing.",
            options = listOf("a", "an", "the", "no article"),
            correctAnswer = "an",
            explanation = "'Honorable' starts with a silent 'h', producing a vowel sound ('ah-norable'). Hence, 'an' is appropriate."
        ),
        Question(
            id = "q_7",
            type = QuestionType.BATTLE,
            category = "General",
            topic = "Tenses",
            text = "By the time the train arrived, we _____ at the station for two hours.",
            options = listOf("had been waiting", "have been waiting", "waited", "were waiting"),
            correctAnswer = "had been waiting",
            explanation = "An action that occurred before another past event over a duration of time is expressed in the Past Perfect Continuous tense ('had been waiting')."
        ),
        Question(
            id = "q_8",
            type = QuestionType.BATTLE,
            category = "General",
            topic = "Voice",
            text = "What is the passive form of 'The boy is playing football'?",
            options = listOf(
                "Football was being played by the boy",
                "Football is played by the boy",
                "Football is being played by the boy",
                "Football played by the boy"
            ),
            correctAnswer = "Football is being played by the boy",
            explanation = "For Present Continuous, active voice becomes passive with 'is/am/are + being + past participle'."
        )
    )

    // Offline Dictionary / Vocabulary Builder
    val dictionary = listOf(
        DictionaryWord(
            word = "Acumen",
            partOfSpeech = "Noun",
            meaning = "The ability to make good judgments and quick decisions, typically in a particular domain.",
            synonym = "Astuteness, sharpness, shrewdness, wisdom",
            antonym = "Stupidity, ignorance, ineptness",
            example = "She demonstrated remarkable business acumen during the corporate acquisition negotiations."
        ),
        DictionaryWord(
            word = "Capricious",
            partOfSpeech = "Adjective",
            meaning = "Given to sudden and unaccountable changes of mood or behavior.",
            synonym = "Fickle, inconstant, variable, erratic",
            antonym = "Stable, consistent, predictable",
            example = "The capricious weather in spring makes planning outdoor events extremely risky."
        ),
        DictionaryWord(
            word = "Ebullient",
            partOfSpeech = "Adjective",
            meaning = "Cheerful and full of energy; overflowing with enthusiasm.",
            synonym = "Exuberant, buoyant, animated, vivacious",
            antonym = "Depressed, gloomy, listless",
            example = "The team was in an ebullient mood after winning the grand championship trophy."
        ),
        DictionaryWord(
            word = "Frugal",
            partOfSpeech = "Adjective",
            meaning = "Sparing or economical with regard to money or food.",
            synonym = "Thrifty, economical, prudent, abstemious",
            antonym = "Extravagant, lavish, spendthrift",
            example = "Her frugal lifestyle enabled her to save enough funds to travel around the world."
        ),
        DictionaryWord(
            word = "Garrulous",
            partOfSpeech = "Adjective",
            meaning = "Excessively talkative, especially on trivial matters.",
            synonym = "Loquacious, chatty, verbose, mouthy",
            antonym = "Taciturn, quiet, silent, reserved",
            example = "The garrulous passenger in the seat next to me spoke continuously during the four-hour flight."
        ),
        DictionaryWord(
            word = "Ineffable",
            partOfSpeech = "Adjective",
            meaning = "Too great or extreme to be expressed or described in words.",
            synonym = "Indescribable, unutterable, inexpressible",
            antonym = "Definable, expressible, ordinary",
            example = "The beauty of the mountain valley at sunrise was of an ineffable quality."
        ),
        DictionaryWord(
            word = "Meticulous",
            partOfSpeech = "Adjective",
            meaning = "Showing great attention to detail; very careful and precise.",
            synonym = "Conscientious, diligent, scrupulous, detailed",
            antonym = "Careless, sloppy, negligent",
            example = "The research scholar kept a meticulous record of all experimental variations in her lab notebook."
        ),
        DictionaryWord(
            word = "Pragmatic",
            partOfSpeech = "Adjective",
            meaning = "Dealing with things sensibly and realistically in a way that is based on practical rather than theoretical considerations.",
            synonym = "Practical, realistic, down-to-earth, sensible",
            antonym = "Idealistic, impractical, visionary",
            example = "The management took a pragmatic decision to cut prices to stay competitive in the market."
        ),
        DictionaryWord(
            word = "Sycophant",
            partOfSpeech = "Noun",
            meaning = "A person who acts obsequiously toward someone important in order to gain advantage; a flatterer.",
            synonym = "Toady, flatterer, yes-man, bootlicker",
            antonym = "Detractor, critic, truth-teller",
            example = "The CEO was surrounded by sycophants who praised his every minor decision without criticism."
        ),
        DictionaryWord(
            word = "Transient",
            partOfSpeech = "Adjective",
            meaning = "Lasting only for a short time; impermanent.",
            synonym = "Fleeting, ephemeral, brief, temporary",
            antonym = "Permanent, lasting, perpetual, eternal",
            example = "The morning dew is transient, disappearing quickly under the warmth of the ascending sun."
        )
    )

    // Speaking Practice Lessons
    val speakingLessons = listOf(
        SpeakingLesson(
            id = "spk_1",
            title = "Ordering Food in a Restaurant",
            category = "Conversation",
            text = "Customer: Hi! I would like to order a chicken steak with garlic sauce, please.\nWaiter: Absolutely! Would you like that with mashed potatoes or steamed veggies?\nCustomer: Mashed potatoes, please. And could I get a glass of iced lemon tea?\nWaiter: Sure thing! Your order will be served in about fifteen minutes.",
            translation = "গ্রাহক: হ্যালো! আমি রসুন সসের সাথে চিকেন স্টেক অর্ডার করতে চাই।\nওয়েটার: অবশ্যই! আপনি কি আলু ভর্তা নাকি ভাপানো সবজি দিয়ে চান?\nগ্রাহক: আলু ভর্তা, প্লিজ। আর এক গ্লাস ঠাণ্ডা লেবু চা পেতে পারি?\nওয়েটার: নিশ্চয়ই! আপনার খাবার পনের মিনিটের মধ্যে পরিবেশন করা হবে।",
            details = "Focus on polite requests using 'I would like to...', 'Could I get...', and 'Please'."
        ),
        SpeakingLesson(
            id = "spk_2",
            title = "Common Everyday Greetings",
            category = "Common Sentences",
            text = "- How is everything going with you?\n- I haven't seen you in ages! How have you been?\n- Could you please direct me to the nearest subway entrance?\n- It was wonderful chatting with you, let's catch up soon!",
            translation = "- আপনার সবকিছু কেমন চলছে?\n- আমি আপনাকে কতদিন দেখিনি! আপনি কেমন আছেন?\n- অনুগ্রহ করে কি আমাকে কাছের সাবওয়ে প্রবেশদ্বারে যাওয়ার পথ দেখাতে পারেন?\n- আপনার সাথে আড্ডা দেওয়া চমৎকার ছিল, শীঘ্রই আবার কথা হবে!",
            details = "Speak with natural rising-falling intonations on greetings and questions."
        ),
        SpeakingLesson(
            id = "spk_3",
            title = "Tough Pronunciation Exercises",
            category = "Pronunciation",
            text = "- Six slippery snails slid slowly seaward.\n- She sells seashells by the seashore.\n- He threw three free throws in the final seconds.",
            translation = "জিহ্বার জড়তা কাটানোর অনুশীলনী (Tongue Twisters)",
            details = "Focus on clearly enunciating 'S' versus 'SH', and 'TH' dental sounds. Repeat 5 times rapidly!"
        ),
        SpeakingLesson(
            id = "spk_4",
            title = "Aesthetic Reading Practice",
            category = "Reading",
            text = "Nature does not hurry, yet everything is accomplished. When we slow down our breath and observe the serene motion of clouds floating across the azure canvas, we find a deep, ineffable rhythm of peace that connects us all.",
            translation = "প্রাকৃতিক ধীরস্থিরতা এবং অভ্যন্তরীণ প্রশান্তি নিয়ে রিডিং পড়ার অভ্যাস।",
            details = "Read slowly. Pause briefly at commas, and take longer breath pauses at periods. Emphasize keywords."
        )
    )

    // Writing Academy Guides
    val writingAcademyLessons = listOf(
        WritingLesson(
            id = "wrt_1",
            title = "Standard Paragraph Writing",
            type = "Paragraph",
            format = "A good paragraph consists of three main elements:\n1. Topic Sentence: States the main idea clearly.\n2. Supporting Sentences: Provide details, facts, or examples.\n3. Concluding Sentence: Summarizes the point or transitions to the next idea.",
            sampleTitle = "The Power of Consistency",
            sampleContent = "Consistency is the absolute key to achieving long-term goals in any area of life. When an individual commits to practicing a skill daily, even for just fifteen minutes, they build neural pathways and positive habits. Over time, these small actions compound, leading to dramatic improvement that outshines short-lived bursts of extreme effort. Therefore, progress is not defined by massive occasional steps, but by the relentless, daily practice of small disciplines.",
            keyTips = listOf(
                "Keep a singular focus. Do not mix unrelated ideas in a single paragraph.",
                "Use transitional words like 'However', 'Furthermore', 'Consequently' to connect sentences.",
                "Maintain consistent verb tenses throughout."
            )
        ),
        WritingLesson(
            id = "wrt_2",
            title = "Formal Email Writing",
            type = "Email",
            format = "Format:\n- Subject Line: Clear and professional\n- Salutation: Dear [Name],\n- Opening: State the purpose of writing\n- Body Paragraphs: Detailed details\n- Closing: Thank them and add call to action\n- Sign-off: Sincerely, [Your Name]",
            sampleTitle = "Request for Schedule Modification",
            sampleContent = "Subject: Request for Leave Approval: John Doe (July 16th)\n\nDear Mr. Smith,\n\nI am writing to formally request leave of absence for one day, on Thursday, July 16th, 2026, due to pre-scheduled medical appointments. I have ensured that all my pending assignments for the week will be completed by Wednesday evening, and Sarah has kindly agreed to cover my urgent client emails in my absence. Thank you for your understanding. I look forward to your approval.\n\nSincerely,\nJohn Doe",
            keyTips = listOf(
                "Write a highly specific subject line.",
                "Avoid colloquial language or contractions (e.g. use 'do not' instead of 'don't').",
                "Proofread twice for spelling and grammatical errors."
            )
        ),
        WritingLesson(
            id = "wrt_3",
            title = "Personal Letter Writing",
            type = "Letter",
            format = "Format:\n- Heading: Date and your city\n- Salutation: Dear [Friend/Name],\n- Body: Friendly, conversational tone\n- Closing: Warm sign-off (Best wishes, Love, Warmly,)\n- Signature: Your Name",
            sampleTitle = "Inviting a Friend to Your Village",
            sampleContent = "Dear Rafiq,\n\nI hope you're doing well and enjoying the monsoon rains! I am writing to ask if you'd like to spend the next weekend with us at our countryside village home. The fields are incredibly green now, and we can go boat riding on the river at sunset. My mother has promised to cook traditional duck curry with rice cakes. Let me know if you can make it. I can't wait to catch up!\n\nWarmly,\nAdnan",
            keyTips = listOf(
                "Use active, highly descriptive verbs to bring the scenery to life.",
                "It is perfectly fine to use contractions like 'can't', 'you'll' in letters.",
                "Ask questions about the friend's life to show mutual care."
            )
        )
    )
}
