package com.example.quizapp.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class QuizRepository(private val context: Context) {

    suspend fun getQuestions(): Result<List<Question>> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.assets.open(ASSET_FILE)
                .bufferedReader()
                .use { it.readText() }
            parse(raw)
        }
    }

    private fun parse(raw: String): List<Question> {
        val array = JSONArray(raw)
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val optionsJson = obj.getJSONArray("options")
            val options = (0 until optionsJson.length()).map { optionsJson.getString(it) }
            val correctIndex = obj.getInt("correctOptionIndex")
            require(correctIndex in options.indices) {
                "correctOptionIndex $correctIndex out of range for question ${obj.optInt("id")}"
            }
            Question(
                id = obj.getInt("id"),
                text = obj.getString("question"),
                options = options,
                correctIndex = correctIndex,
            )
        }.also { require(it.isNotEmpty()) { "No questions found in $ASSET_FILE" } }
    }

    private companion object {
        const val ASSET_FILE = "questions.json"
    }
}
