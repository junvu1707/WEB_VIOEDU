package com.vttd.onluyenvio.data.repository

import com.vttd.onluyenvio.data.local.QuestionBank
import com.vttd.onluyenvio.data.model.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class QuestionRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    // Configurable GitHub repo endpoint
    var customGithubRepoUrl: String = "https://raw.githubusercontent.com/junvu1707/Vioedu_de/main/data"

    suspend fun getQuestions(
        grade: Int,
        selectedSubjects: List<String>,
        round: Int,
        questionCount: Int = 30
    ): List<Question> = withContext(Dispatchers.IO) {
        // Attempt fetch from GitHub repository first
        val remoteQuestions = tryFetchFromGitHub(grade, selectedSubjects)

        if (remoteQuestions.isNotEmpty()) {
            filterAndBalanceQuestions(remoteQuestions, selectedSubjects, questionCount)
        } else {
            // Fallback to local QuestionBank (Offline-First)
            QuestionBank.getQuestionsForGradeAndSubjects(grade, selectedSubjects, round, questionCount)
        }
    }

    private fun tryFetchFromGitHub(grade: Int, subjects: List<String>): List<Question> {
        val resultList = mutableListOf<Question>()
        val targetSubjects = if (subjects.isNotEmpty()) subjects else listOf("toan", "tv", "tta", "ta")

        for (subj in targetSubjects) {
            val url = "$customGithubRepoUrl/k$grade/$subj.json"
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val jsonStr = response.body?.string() ?: continue
                    val jsonArray = JSONArray(jsonStr)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val q = Question(
                            id = obj.optString("id", "c1-k$grade-$subj-$i"),
                            grade = grade,
                            subject = subj,
                            difficulty = obj.optInt("difficulty", 1),
                            type = obj.optString("type", "tn"),
                            question = obj.optString("question", "Câu hỏi"),
                            answer = obj.optString("answer", ""),
                            explanation = obj.optString("explanation", "Giải thích chi tiết.")
                        )
                        resultList.add(q)
                    }
                }
            } catch (e: Exception) {
                // Silently fallback to offline mode if network is unavailable or URL fails
            }
        }
        return resultList
    }

    private fun filterAndBalanceQuestions(
        all: List<Question>,
        selectedSubjects: List<String>,
        targetCount: Int
    ): List<Question> {
        val actualSubjects = if (selectedSubjects.isNotEmpty()) selectedSubjects else listOf("toan", "tv", "tta", "ta")
        val perSubjectCount = (targetCount / actualSubjects.size).coerceAtLeast(1)

        val result = mutableListOf<Question>()
        for (subj in actualSubjects) {
            val subList = all.filter { it.subject == subj }
            result.addAll(subList.shuffled().take(perSubjectCount))
        }

        val strictlySelectedPool = all.filter { it.subject in actualSubjects }
        if (result.size < targetCount) {
            val remaining = (strictlySelectedPool - result.toSet()).shuffled()
            result.addAll(remaining.take(targetCount - result.size))
        }

        return result.shuffled()
    }
}
