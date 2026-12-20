package com.vttd.onluyenvio.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.vttd.onluyenvio.data.local.QuestionBank
import com.vttd.onluyenvio.data.model.Question
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class QuestionRepository(private val context: Context? = null) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val prefs: SharedPreferences? = context?.getSharedPreferences("exam_versions_prefs", Context.MODE_PRIVATE)

    /**
     * Base GitHub raw repository endpoint for VioEdu exam files.
     * Repo URL: https://github.com/junvu1707/Vioedu_de
     * Raw URL format: https://raw.githubusercontent.com/junvu1707/Vioedu_de/main/l{grade}c{stage}.json (e.g. l4c1.json)
     */
    var customGithubRepoUrl: String = "https://raw.githubusercontent.com/junvu1707/Vioedu_de/main"

    fun getManifestFileName(userProfile: UserProfile): String {
        return if (userProfile.isAdmin || userProfile.vipTier == VipTier.VIP_LEVEL_2 || userProfile.vipTier == VipTier.SIEU_VIP) {
            "manifest_vip.json"
        } else {
            "manifest_free.json"
        }
    }

    /**
     * Logic Kiểm tra & Đồng bộ Manifest từ GitHub:
     * - Đọc file manifest (manifest_free.json / manifest_vip.json).
     * - So sánh remoteVer trên GitHub với localVer trong máy.
     * - Nếu remoteVer == localVer (version trùng): Không cần update.
     * - Nếu remoteVer > localVer: Tải đề mới về máy (filesDir), cập nhật version và báo tin.
     */
    suspend fun checkAndSyncQuestions(userProfile: UserProfile): Int = withContext(Dispatchers.IO) {
        if (context == null || prefs == null) return@withContext 0

        val manifestName = getManifestFileName(userProfile)
        val manifestUrl = "$customGithubRepoUrl/$manifestName"
        var updatedCount = 0

        try {
            val request = Request.Builder().url(manifestUrl).build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: return@withContext 0
                val manifestObj = JSONObject(jsonStr)
                val keys = manifestObj.keys()

                while (keys.hasNext()) {
                    val examKey = keys.next() // e.g. "l4c1"
                    val remoteVer = manifestObj.optInt(examKey, 1)
                    val localVer = prefs.getInt("ver_$examKey", 1)

                    // Version trùng (remoteVer == localVer) hoặc nhỏ hơn => KHÔNG update
                    if (remoteVer > localVer) {
                        val examUrl = "$customGithubRepoUrl/$examKey.json"
                        val examReq = Request.Builder().url(examUrl).build()
                        val examResp = client.newCall(examReq).execute()

                        if (examResp.isSuccessful) {
                            val examJson = examResp.body?.string()
                            if (!examJson.isNullOrBlank()) {
                                // Lưu file vào bộ nhớ máy (filesDir)
                                val file = File(context.filesDir, "$examKey.json")
                                file.writeText(examJson)
                                // Cập nhật version mới
                                prefs.edit().putInt("ver_$examKey", remoteVer).apply()
                                updatedCount++
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Không có mạng hoặc URL lỗi -> Giữ nguyên dữ liệu trong máy
        }

        return@withContext updatedCount
    }

    /**
     * Logic Lấy Đề Thi:
     * 1. Ưu tiên 1: Tải đề trực tiếp từ GitHub CDN (raw.githubusercontent.com)
     * 2. Ưu tiên 2: Nếu mất mạng / GitHub lỗi => Lấy đề trong máy (filesDir hoặc assets)
     * 3. Ưu tiên 3: Dự phòng Test trong mã nguồn (QuestionBank)
     */
    suspend fun getQuestions(
        grade: Int,
        selectedSubjects: List<String>,
        round: Int,
        questionCount: Int = 30
    ): List<Question> = withContext(Dispatchers.IO) {
        val stageCode = QuestionBank.getStageCode(round)

        // 1. Ưu tiên 1: Tải đề trực tiếp từ GitHub CDN
        var questions = tryFetchFromGitHub(grade, stageCode)

        // 2. Ưu tiên 2: Nếu mất mạng / GitHub lỗi => Lấy file đề trong máy (filesDir hoặc assets)
        if (questions.isEmpty() && context != null) {
            questions = tryFetchFromInternalStorage(context, grade, stageCode)
        }

        if (questions.isEmpty() && context != null) {
            questions = tryFetchFromAssets(context, grade, stageCode)
        }

        // 3. Ưu tiên 3: Dự phòng Test trong mã nguồn (QuestionBank)
        if (questions.isNotEmpty()) {
            filterAndBalanceQuestions(questions, grade, selectedSubjects, questionCount)
        } else {
            QuestionBank.getQuestionsForGradeAndSubjects(grade, selectedSubjects, round, questionCount)
        }
    }

    private fun tryFetchFromInternalStorage(ctx: Context, grade: Int, stageCode: String): List<Question> {
        val resultList = mutableListOf<Question>()
        val fileName = "l${grade}${stageCode}.json"
        val file = File(ctx.filesDir, fileName)

        if (file.exists()) {
            try {
                val jsonStr = file.readText()
                val jsonArray = JSONArray(jsonStr)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val q = parseQuestionFromJson(obj, grade, stageCode)
                    resultList.add(q)
                }
            } catch (_: Exception) {
                // Ignore corrupt file
            }
        }
        return resultList
    }

    private fun tryFetchFromGitHub(grade: Int, stageCode: String): List<Question> {
        val resultList = mutableListOf<Question>()
        val fileName = "l${grade}${stageCode}.json"
        val candidateUrls = listOf(
            "$customGithubRepoUrl/$fileName",
            "$customGithubRepoUrl/data/$fileName"
        )

        for (url in candidateUrls) {
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val jsonStr = response.body?.string() ?: continue
                    val jsonArray = JSONArray(jsonStr)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val q = parseQuestionFromJson(obj, grade, stageCode)
                        resultList.add(q)
                    }
                    if (resultList.isNotEmpty()) break
                }
            } catch (_: Exception) {
                // Silently try next URL or fallback
            }
        }
        return resultList
    }

    private fun tryFetchFromAssets(ctx: Context, grade: Int, stageCode: String): List<Question> {
        val resultList = mutableListOf<Question>()
        val fileName = "l${grade}${stageCode}.json"
        try {
            val jsonStr = ctx.assets.open(fileName).bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val q = parseQuestionFromJson(obj, grade, stageCode)
                resultList.add(q)
            }
        } catch (_: Exception) {
            // Silently fallback to QuestionBank
        }
        return resultList
    }

    private fun parseQuestionFromJson(obj: JSONObject, defaultGrade: Int, stageCode: String): Question {
        val id = obj.optString("id", "")
        val grade = obj.optInt("grade", defaultGrade)
        val rawSubject = obj.optString("subject", obj.optString("mon", "t"))
        val subject = QuestionBank.normalizeSubject(rawSubject)
        val type = obj.optString("type", obj.optString("loai", "tn")).lowercase()
        val questionText = obj.optString("question", obj.optString("cau_hoi", "Câu hỏi"))
        val explanation = obj.optString("explanation", obj.optString("giai_thich", "Giải thích chi tiết."))
        val difficulty = obj.optInt("difficulty", when (stageCode) {
            "c1" -> 1
            "c2" -> 2
            "c3" -> 3
            else -> 4
        })

        // options (tn, chon)
        val options = obj.optJSONArray("options")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // Resolves answer whether integer index (0, 1, 2) or option text string ("400 000")
        val rawAnswer = obj.opt("answer")
        val answerStr = when (rawAnswer) {
            is Int -> {
                if (options != null && rawAnswer in options.indices) options[rawAnswer] else rawAnswer.toString()
            }
            is String -> {
                val parsedInt = rawAnswer.toIntOrNull()
                if (parsedInt != null && options != null && parsedInt in options.indices) {
                    options[parsedInt]
                } else {
                    rawAnswer
                }
            }
            else -> obj.optString("answer", "")
        }

        // correctAnswersList (chon)
        val correctAnswersList = obj.optJSONArray("correctAnswersList")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        } ?: obj.optJSONArray("correct_answers")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // sequenceItems (sx)
        val sequenceItems = obj.optJSONArray("sequenceItems")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        } ?: obj.optJSONArray("sequence_items")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // correctSequence (sx)
        val correctSequence = obj.optJSONArray("correctSequence")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        } ?: obj.optJSONArray("correct_sequence")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // matchingLeft (noi)
        val matchingLeft = obj.optJSONArray("matchingLeft")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        } ?: obj.optJSONArray("matching_left")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // matchingRight (noi)
        val matchingRight = obj.optJSONArray("matchingRight")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        } ?: obj.optJSONArray("matching_right")?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // correctMatches (noi)
        val correctMatchesObj = obj.optJSONObject("correctMatches") ?: obj.optJSONObject("correct_matches")
        val correctMatches = correctMatchesObj?.let { mapObj ->
            val map = mutableMapOf<String, String>()
            val keys = mapObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = mapObj.getString(k)
            }
            map
        }

        return Question(
            id = id,
            grade = grade,
            subject = subject,
            difficulty = difficulty,
            type = type,
            question = questionText,
            options = options,
            answer = answerStr,
            correctAnswersList = correctAnswersList,
            sequenceItems = sequenceItems,
            correctSequence = correctSequence,
            matchingLeft = matchingLeft,
            matchingRight = matchingRight,
            correctMatches = correctMatches,
            explanation = explanation
        )
    }

    private fun filterAndBalanceQuestions(
        all: List<Question>,
        grade: Int,
        selectedSubjects: List<String>,
        targetCount: Int
    ): List<Question> {
        val breakdown = QuestionBank.getSubjectBreakdown(grade, selectedSubjects, targetCount)
        val result = mutableListOf<Question>()

        breakdown.forEach { (subj, reqCount) ->
            if (reqCount > 0) {
                val subList = all.filter { QuestionBank.normalizeSubject(it.subject) == subj }
                if (subList.isNotEmpty()) {
                    result.addAll(subList.shuffled().take(reqCount.coerceAtMost(subList.size)))
                }
            }
        }

        if (result.size < targetCount) {
            val remaining = (all - result.toSet()).shuffled()
            result.addAll(remaining.take(targetCount - result.size))
        }

        return result.shuffled()
    }
}
