package com.vttd.onluyenvio.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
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
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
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
            val request = Request.Builder()
                .url(manifestUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 10) Mobile Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val jsonStr = response.body?.string() ?: return@withContext 0
                val manifestObj = JSONObject(jsonStr)
                val keys = manifestObj.keys()

                while (keys.hasNext()) {
                    val examKey = keys.next() // e.g. "l4c1"
                    val remoteVer = manifestObj.optInt(examKey, 1)
                    val localVer = prefs.getInt("ver_$examKey", 1)

                    if (remoteVer > localVer) {
                        val examUrl = "$customGithubRepoUrl/$examKey.json"
                        val examReq = Request.Builder()
                            .url(examUrl)
                            .header("User-Agent", "Mozilla/5.0 (Linux; Android 10) Mobile Safari/537.36")
                            .header("Accept", "application/json, text/plain, */*")
                            .build()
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
        } catch (e: Exception) {
            Log.e("QuestionRepository", "Error syncing manifest from GitHub", e)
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
        questionCount: Int = 30,
        isAdmin: Boolean = false
    ): List<Question> = withContext(Dispatchers.IO) {
        val stageCode = QuestionBank.getStageCode(round)

        // 1. Ưu tiên 1: Tải đề trực tiếp từ GitHub CDN (https://github.com/junvu1707/Vioedu_de)
        var questions = tryFetchFromGitHub(grade, stageCode)

        // 2. Ưu tiên 2: Nếu mất mạng / GitHub lỗi => Lấy file đề trong máy (filesDir hoặc assets)
        if (questions.isEmpty() && context != null) {
            questions = tryFetchFromInternalStorage(context, grade, stageCode)
        }

        if (questions.isEmpty() && context != null) {
            questions = tryFetchFromAssets(context, grade, stageCode)
        }

        val isEnglishOnly = selectedSubjects.isNotEmpty() &&
            selectedSubjects.all { QuestionBank.normalizeSubject(it) == "a" }

        if (isEnglishOnly) {
            val englishPool = collectPureEnglishQuestions(grade, stageCode, questions, round, questionCount)
            return@withContext englishPool.shuffled().take(questionCount)
        }

        // 3. Ưu tiên 3: Dự phòng Test trong mã nguồn (QuestionBank) nếu chưa có đề
        val rawPool = if (questions.isNotEmpty()) {
            if (isAdmin) {
                questions.shuffled()
            } else if (round >= 16) {
                // Vòng onl (16-18 hoặc 19+): lấy câu có độ khó cao, sau đó xáo trộn ngẫu nhiên
                val highDiffQuestions = questions.filter { it.difficulty >= 3 }
                val pool = if (highDiffQuestions.size >= questionCount) highDiffQuestions else questions
                pool.shuffled()
            } else {
                filterAndBalanceQuestions(questions, grade, selectedSubjects, questionCount)
            }
        } else {
            QuestionBank.getQuestionsForGradeAndSubjects(grade, selectedSubjects, round, questionCount).shuffled()
        }

        // Lấy ngẫu nhiên đúng số lượng câu hỏi (questionCount) và xáo trộn vị trí
        return@withContext rawPool.shuffled().take(questionCount)
    }

    private fun collectPureEnglishQuestions(
        grade: Int,
        primaryStage: String,
        primaryLoaded: List<Question>,
        round: Int,
        questionCount: Int
    ): List<Question> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<Question>()

        fun addUnique(items: List<Question>) {
            for (q in items) {
                if (QuestionBank.normalizeSubject(q.subject) != "a") continue
                val key = q.id.ifBlank { q.question }
                if (seen.add(key)) result.add(q)
            }
        }

        val primaryEn = primaryLoaded.filter { QuestionBank.normalizeSubject(it.subject) == "a" }
        if (round >= 16) {
            addUnique(primaryEn.filter { it.difficulty >= 3 }.shuffled())
        }
        addUnique(primaryEn.shuffled())

        if (result.size < questionCount) {
            val otherStages = listOf("c1", "c2", "c3", "c4").filter { it != primaryStage }
            for (stg in otherStages) {
                if (result.size >= questionCount) break
                var extra = tryFetchFromGitHub(grade, stg)
                if (extra.isEmpty() && context != null) extra = tryFetchFromInternalStorage(context, grade, stg)
                if (extra.isEmpty() && context != null) extra = tryFetchFromAssets(context, grade, stg)
                addUnique(extra.shuffled())
            }
        }

        if (result.size < questionCount) {
            val fallbackEn = QuestionBank.getQuestionsForGradeAndSubjects(grade, listOf("a"), round, questionCount)
            addUnique(fallbackEn.shuffled())
        }

        return result
    }

    private fun extractJsonQuestionsArray(jsonStr: String): JSONArray? {
        val trimmed = jsonStr.trim()
        if (trimmed.startsWith("[")) {
            return try { JSONArray(trimmed) } catch (_: Exception) { null }
        }
        if (trimmed.startsWith("{")) {
            return try {
                val rootObj = JSONObject(trimmed)
                rootObj.optJSONArray("questions")
                    ?: rootObj.optJSONArray("data")
                    ?: rootObj.optJSONArray("cau_hoi")
            } catch (_: Exception) { null }
        }
        return null
    }

    private fun tryFetchFromInternalStorage(ctx: Context, grade: Int, stageCode: String): List<Question> {
        val resultList = mutableListOf<Question>()
        val fileName = "l${grade}${stageCode}.json"
        val file = File(ctx.filesDir, fileName)

        if (file.exists()) {
            try {
                val jsonStr = file.readText()
                val jsonArray = extractJsonQuestionsArray(jsonStr) ?: JSONArray()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val q = parseQuestionFromJson(obj, grade, stageCode)
                    resultList.add(q)
                }
                Log.d("QuestionRepository", "Loaded ${resultList.size} questions from Internal Storage ($fileName)")
            } catch (e: Exception) {
                Log.e("QuestionRepository", "Error reading internal storage file $fileName", e)
            }
        }
        return resultList
    }

    private fun tryFetchFromGitHub(grade: Int, stageCode: String): List<Question> {
        val resultList = mutableListOf<Question>()
        val fileName = "l${grade}${stageCode}.json"
        val candidateUrls = listOf(
            "$customGithubRepoUrl/$fileName",
            "https://raw.githubusercontent.com/junvu1707/Vioedu_de/main/$fileName",
            "https://raw.githubusercontent.com/junvu1707/Vioedu_de/master/$fileName",
            "https://raw.githubusercontent.com/junvu1707/Vioedu_de/main/data/$fileName"
        )

        for (url in candidateUrls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 10) Mobile Safari/537.36")
                    .header("Accept", "application/json, text/plain, */*")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val jsonStr = response.body?.string() ?: continue
                    val jsonArray = extractJsonQuestionsArray(jsonStr) ?: continue

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val q = parseQuestionFromJson(obj, grade, stageCode)
                        resultList.add(q)
                    }
                    if (resultList.isNotEmpty()) {
                        saveToInternalStorage(fileName, jsonStr)
                        Log.d("QuestionRepository", "Successfully loaded ${resultList.size} questions from GitHub ($url)")
                        break
                    }
                }
            } catch (e: Exception) {
                Log.e("QuestionRepository", "Error fetching $url from GitHub", e)
            }
        }
        return resultList
    }

    private fun saveToInternalStorage(fileName: String, jsonStr: String) {
        val ctx = context ?: return
        try {
            File(ctx.filesDir, fileName).writeText(jsonStr)
        } catch (e: Exception) {
            Log.e("QuestionRepository", "Error caching $fileName to internal storage", e)
        }
    }

    private fun tryFetchFromAssets(ctx: Context, grade: Int, stageCode: String): List<Question> {
        val resultList = mutableListOf<Question>()
        val fileName = "l${grade}${stageCode}.json"
        try {
            val jsonStr = ctx.assets.open(fileName).bufferedReader().use { it.readText() }
            val jsonArray = extractJsonQuestionsArray(jsonStr) ?: JSONArray()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val q = parseQuestionFromJson(obj, grade, stageCode)
                resultList.add(q)
            }
            Log.d("QuestionRepository", "Loaded ${resultList.size} questions from packaged Assets ($fileName)")
        } catch (e: Exception) {
            Log.e("QuestionRepository", "Assets file $fileName not found or corrupt", e)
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
        val sequenceItemsArr = obj.optJSONArray("sequenceItems")
            ?: obj.optJSONArray("sequence_items")
            ?: obj.optJSONArray("sequence")
            ?: obj.optJSONArray("options")
            ?: obj.optJSONArray("items")

        val sequenceItems = sequenceItemsArr?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        }

        // correctSequence (sx)
        val correctSequenceArr = obj.optJSONArray("correctSequence")
            ?: obj.optJSONArray("correct_sequence")
            ?: obj.optJSONArray("correct")

        val correctSequence = correctSequenceArr?.let { arr ->
            List(arr.length()) { i -> arr.getString(i) }
        } ?: sequenceItems // Fallback to sequenceItems if correctSequence is not specified as a separate array

        // matchingLeft (noi)
        var matchingLeft: List<String>? = obj.optJSONArray("matchingLeft")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }
            ?: obj.optJSONArray("matching_left")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }
            ?: obj.optJSONArray("left")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }
            ?: obj.optJSONArray("columnA")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }

        // matchingRight (noi)
        var matchingRight: List<String>? = obj.optJSONArray("matchingRight")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }
            ?: obj.optJSONArray("matching_right")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }
            ?: obj.optJSONArray("right")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }
            ?: obj.optJSONArray("columnB")?.let { arr -> List(arr.length()) { i -> arr.getString(i) } }

        // correctMatches (noi)
        val correctMatchesObj = obj.optJSONObject("correctMatches")
            ?: obj.optJSONObject("correct_matches")
            ?: obj.optJSONObject("matches")
            ?: obj.optJSONObject("correct_pairs")

        var correctMatches = correctMatchesObj?.let { mapObj ->
            val map = mutableMapOf<String, String>()
            val keys = mapObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = mapObj.getString(k)
            }
            map
        }

        // If matchingLeft is null, attempt parsing pairs/options array of JSONObjects
        val pairsArr = obj.optJSONArray("pairs")
            ?: obj.optJSONArray("options")
            ?: obj.optJSONArray("items")

        if (type == "noi" && matchingLeft.isNullOrEmpty() && pairsArr != null && pairsArr.length() > 0) {
            val pLeft = mutableListOf<String>()
            val pRight = mutableListOf<String>()
            val pMap = mutableMapOf<String, String>()

            for (i in 0 until pairsArr.length()) {
                val itemObj = pairsArr.optJSONObject(i)
                if (itemObj != null) {
                    val lVal = itemObj.optString("left", itemObj.optString("a", itemObj.optString("term", itemObj.optString("question", ""))))
                    val rVal = itemObj.optString("right", itemObj.optString("b", itemObj.optString("definition", itemObj.optString("answer", ""))))
                    if (lVal.isNotBlank() && rVal.isNotBlank()) {
                        pLeft.add(lVal)
                        pRight.add(rVal)
                        pMap[lVal] = rVal
                    }
                }
            }
            if (pLeft.isNotEmpty()) {
                matchingLeft = pLeft
                matchingRight = pRight
                correctMatches = pMap
            }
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
            val allowedSubjects = breakdown.keys
            val remaining = (all - result.toSet())
                .filter { QuestionBank.normalizeSubject(it.subject) in allowedSubjects }
                .shuffled()
            result.addAll(remaining.take(targetCount - result.size))
        }

        return result.shuffled()
    }
}
