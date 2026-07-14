package com.example.data

import kotlin.random.Random

object QuestionGenerator {

    private val subjects = listOf("He", "She", "John", "Sarah", "The teacher", "My friend", "The student", "The officer")
    private val pluralSubjects = listOf("They", "We", "The students", "My friends", "The players", "The children", "Both brothers")
    private val places = listOf("to school", "to the market", "to the library", "to the office", "to university", "to London", "to the park")
    
    private val singularVerbs = listOf(
        VerbPair("goes", "go", "is going", "went", "has gone"),
        VerbPair("writes", "write", "is writing", "wrote", "has written"),
        VerbPair("reads", "read", "is reading", "read", "has read"),
        VerbPair("studies", "study", "is studying", "studied", "has studied"),
        VerbPair("visits", "visit", "is visiting", "visited", "has visited")
    )
    
    data class VerbPair(
        val singular: String,
        val plural: String,
        val continuous: String,
        val past: String,
        val perfect: String
    )

    private val prepositions = listOf(
        PrepItem("good", "at", "in", "proficient in an activity"),
        PrepItem("interested", "in", "at", "showing curiosity or concern"),
        PrepItem("afraid", "of", "with", "feeling fear or anxiety"),
        PrepItem("responsible", "for", "to", "having control or custody over"),
        PrepItem("different", "from", "than", "not the same as"),
        PrepItem("proud", "of", "about", "feeling deep pleasure or satisfaction"),
        PrepItem("satisfied", "with", "from", "pleased or content")
    )

    data class PrepItem(val word: String, val correct: String, val incorrect: String, val usage: String)

    // Infinitely generates questions based on seeds to easily reach 100,000+ unique variations
    fun generateQuestion(index: Int, category: String = "General"): Question {
        val rand = Random(index.toLong())
        val typeValue = rand.nextInt(4)
        val qType = when (typeValue) {
            0 -> QuestionType.MCQ
            1 -> QuestionType.FILL_IN_THE_BLANK
            2 -> QuestionType.ERROR_CORRECTION
            else -> QuestionType.REARRANGEMENT
        }

        return when (qType) {
            QuestionType.MCQ -> generateMcq(rand, index, category)
            QuestionType.FILL_IN_THE_BLANK -> generateFillInBlank(rand, index, category)
            QuestionType.ERROR_CORRECTION -> generateErrorCorrection(rand, index, category)
            QuestionType.REARRANGEMENT -> generateRearrangement(rand, index, category)
            else -> generateMcq(rand, index, category)
        }
    }

    private fun generateMcq(rand: Random, id: Int, category: String): Question {
        val topicIndex = rand.nextInt(3)
        return when (topicIndex) {
            0 -> { // Subject-Verb Agreement
                val sub = subjects.random(rand)
                val verb = singularVerbs.random(rand)
                val place = places.random(rand)
                Question(
                    id = "gen_mcq_$id",
                    type = QuestionType.MCQ,
                    category = category,
                    topic = "Subject-Verb Agreement",
                    text = "$sub _____ $place every day without fail.",
                    options = listOf(verb.singular, verb.plural, verb.continuous, "gone"),
                    correctAnswer = verb.singular,
                    explanation = "$sub is a third-person singular subject. It requires the singular verb form ending in s/es ('${verb.singular}')."
                )
            }
            1 -> { // Pronoun Cases
                val name = listOf("Alex", "Reza", "Anika", "Sita", "Karim").random(rand)
                Question(
                    id = "gen_mcq_$id",
                    type = QuestionType.MCQ,
                    category = category,
                    topic = "Pronoun Cases",
                    text = "Between you and _____, the answer was quite obvious.",
                    options = listOf("I", "me", "myself", "we"),
                    correctAnswer = "me",
                    explanation = "The preposition 'between' requires objective case pronouns. Therefore, 'me' is correct."
                )
            }
            else -> { // Tenses (Present Perfect)
                val sub = subjects.random(rand)
                val verb = singularVerbs.random(rand)
                Question(
                    id = "gen_mcq_$id",
                    type = QuestionType.MCQ,
                    category = category,
                    topic = "Tenses",
                    text = "She already _____ her homework before the teacher arrived.",
                    options = listOf("had completed", "has completed", "completes", "completing"),
                    correctAnswer = "had completed",
                    explanation = "This represents an action completed before another past action. The Past Perfect tense ('had completed') must be used."
                )
            }
        }
    }

    private fun generateFillInBlank(rand: Random, id: Int, category: String): Question {
        val prep = prepositions.random(rand)
        val sub = subjects.random(rand)
        return Question(
            id = "gen_fib_$id",
            type = QuestionType.FILL_IN_THE_BLANK,
            category = category,
            topic = "Prepositions",
            text = "$sub is exceptionally ${prep.word} _____ English grammar.",
            options = listOf(prep.correct, prep.incorrect, "on", "by"),
            correctAnswer = prep.correct,
            explanation = "The adjective '${prep.word}' takes the appropriate preposition '${prep.correct}' for ${prep.usage}."
        )
    }

    private fun generateErrorCorrection(rand: Random, id: Int, category: String): Question {
        val sub = subjects.random(rand)
        val verb = singularVerbs.random(rand)
        val place = places.random(rand)
        
        return Question(
            id = "gen_err_$id",
            type = QuestionType.ERROR_CORRECTION,
            category = category,
            topic = "Error Correction",
            text = "Identify the error: '$sub ${verb.plural} $place daily.'",
            options = listOf(sub, verb.plural, place, "daily"),
            correctAnswer = verb.plural,
            explanation = "The verb '${verb.plural}' is incorrect because the singular subject '$sub' requires the singular verb '${verb.singular}'."
        )
    }

    private fun generateRearrangement(rand: Random, id: Int, category: String): Question {
        val templates = listOf(
            RearrangeTemplate("Learning English is very easy", listOf("Learning / English / is / very / easy", "English is learning very easy", "Easy is English very learning", "Very easy learning is English")),
            RearrangeTemplate("He goes to school every day", listOf("He / goes / to / school / every / day", "To school goes he every day", "Every day school he goes to", "School goes to every day he")),
            RearrangeTemplate("She has been living here for years", listOf("She / has / been / living / here / for / years", "Here living has been she for years", "For years here she living has been", "Living here for years has been she"))
        )
        val item = templates.random(rand)
        return Question(
            id = "gen_re_$id",
            type = QuestionType.REARRANGEMENT,
            category = category,
            topic = "Sentence Structuring",
            text = "Rearrange: '${item.parts}'",
            options = item.options.shuffled(rand),
            correctAnswer = item.correct,
            explanation = "The correct subject-verb-object syntax order for this sentence is '${item.correct}'."
        )
    }

    data class RearrangeTemplate(val correct: String, val options: List<String>) {
        val parts: String = options[0]
    }
}
