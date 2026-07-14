package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val lastStreakDate: String = "",
    val learningTimeMinutes: Int = 0,
    val completedLessons: String = "", // Comma-separated lesson IDs
    val basicProgress: Int = 0,
    val sentenceMasterProgress: Int = 0,
    val grammarExpertProgress: Int = 0,
    val englishChampionProgress: Int = 0
)

@Entity(tableName = "grammar_mistakes")
data class GrammarMistake(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val incorrectSentence: String,
    val correctSentence: String,
    val explanation: String,
    val topic: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_quizzes")
data class CustomQuiz(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val questionsJson: String, // JSON list of custom questions
    val creatorName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface GrammarDao {
    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun getUserProgress(): Flow<UserProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProgress(progress: UserProgress)

    @Query("SELECT * FROM grammar_mistakes ORDER BY timestamp DESC")
    fun getAllMistakes(): Flow<List<GrammarMistake>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: GrammarMistake)

    @Query("DELETE FROM grammar_mistakes WHERE id = :id")
    suspend fun deleteMistake(id: Int)

    @Query("SELECT * FROM custom_quizzes ORDER BY createdAt DESC")
    fun getAllCustomQuizzes(): Flow<List<CustomQuiz>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuiz(quiz: CustomQuiz)
}

@Database(
    entities = [UserProgress::class, GrammarMistake::class, CustomQuiz::class],
    version = 1,
    exportSchema = false
)
abstract class GrammarDatabase : RoomDatabase() {
    abstract fun grammarDao(): GrammarDao
}
