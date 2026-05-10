package com.autoanswer.app.ai

import android.util.Log
import com.autoanswer.app.api.ChatCompletionRequest
import com.autoanswer.app.api.DeepSeekApi
import com.autoanswer.app.api.Message
import com.autoanswer.app.api.RetrofitClient
import com.autoanswer.app.data.model.AnswerResult
import com.autoanswer.app.data.model.QuestionData
import kotlinx.coroutines.delay

class DeepSeekSolver(
    private val apiKey: String,
    private val baseUrl: String,
    private val model: String,
    private val enableSearch: Boolean = false
) {

    private val api: DeepSeekApi = RetrofitClient.create(baseUrl, apiKey)
    private val localKnowledge = mutableMapOf<String, KnowledgeItem>()

    companion object {
        private const val TAG = "DeepSeekSolver"
        private const val MAX_RETRIES = 3
        private const val RETRY_DELAY_MS = 1000L
        private const val TIMEOUT_MS = 15000L
    }

    data class KnowledgeItem(
        val keys: List<String>,
        val answer: String,
        val detail: String
    )

    suspend fun solve(questionData: QuestionData): AnswerResult {
        if (!questionData.isValid || questionData.question.isBlank()) {
            return AnswerResult("?", "未识别题目", "error")
        }

        val question = questionData.question
        val options = questionData.options

        Log.d(TAG, "开始解题: ${question.take(50)}...")

        // 第1步：查本地知识库
        val localResult = checkLocal(question)
        if (localResult != null) {
            Log.d(TAG, "命中本地知识库")
            return localResult.copy(source = "本地库")
        }

        // 第2步：调用 DeepSeek API（带重试）
        return callApiWithRetry(question, options)
    }

    private fun checkLocal(questionText: String): AnswerResult? {
        if (localKnowledge.isEmpty()) return null

        for ((_, item) in localKnowledge) {
            val matchedCount = item.keys.count { it in questionText }
            if (matchedCount >= 1) {
                Log.d(TAG, "本地库匹配: ${item.keys} ($matchedCount/${item.keys.size} 关键词)")
                return AnswerResult(item.answer, item.detail, "")
            }
        }
        return null
    }

    private suspend fun callApiWithRetry(question: String, options: Map<String, String>): AnswerResult {
        var lastError: String? = null

        for (attempt in 1..MAX_RETRIES) {
            try {
                val result = callApi(question, options)
                if (result.source != "api_error") {
                    return result
                }
                lastError = result.detail
            } catch (e: Exception) {
                lastError = e.message ?: "未知错误"
                Log.w(TAG, "API调用失败 (尝试 $attempt/$MAX_RETRIES): $lastError")
            }

            if (attempt < MAX_RETRIES) {
                val waitTime = RETRY_DELAY_MS * attempt
                Log.d(TAG, "等待 ${waitTime}ms 后重试...")
                delay(waitTime)
            }
        }

        Log.e(TAG, "API调用全部失败: $lastError")
        return AnswerResult("?", "API失败: ${lastError?.take(30)}", "error")
    }

    private suspend fun callApi(question: String, options: Map<String, String>): AnswerResult {
        val optionsText = formatOptions(options)
        val prompt = buildPrompt(question, optionsText)

        Log.d(TAG, "调用API，问题长度: ${question.length}，联网: $enableSearch")

        val request = ChatCompletionRequest(
            model = model,
            messages = listOf(
                Message(
                    role = "system",
                    content = "你是时政知识专家，只输出答案字母和一句话解析，不要多说。请以最快的速度，只输出答案，无需多次检查，越快越好！！！！"
                ),
                Message(
                    role = "user",
                    content = prompt
                )
            ),
            temperature = 0.0f,
            max_tokens = 50
        )

        return try {
            val response = api.chatCompletion(request)
            val content = response.choices.firstOrNull()?.message?.content?.trim() ?: ""
            Log.d(TAG, "API响应: ${content.take(100)}")
            parseResponse(content)
        } catch (e: Exception) {
            Log.e(TAG, "API调用异常: ${e.message}")
            AnswerResult("?", "API错误: ${e.message?.take(30)}", "api_error")
        }
    }

    private fun formatOptions(options: Map<String, String>): String {
        if (options.isEmpty()) return "无选项"
        return options.toSortedMap().map { (key, value) ->
            val displayValue = if (value.length > 80) value.take(77) + "..." else value
            "$key. $displayValue"
        }.joinToString("\n")
    }

    private fun buildPrompt(question: String, optionsText: String): String {
        return """题目：$question

选项：
$optionsText

请直接回答案字母和一句话解析，越快越好！
格式：答案：X | 解析：XXX
只输出答案，无需多写。"""
    }

    private fun parseResponse(text: String): AnswerResult {
        if (text.isBlank()) {
            return AnswerResult("?", "空响应", "api_error")
        }

        var answer = "?"
        var detail = ""

        // 模式1：标准格式 "答案：X" 或 "答案:X"
        val answerMatch1 = Regex("答案[：:]\\s*([A-Da-d])", RegexOption.IGNORE_CASE).find(text)
        // 模式2：只有单个字母
        val answerMatch2 = Regex("^([A-Da-d])\\s*[．、.。]?").find(text.trim())
        // 模式3："答案是A" 或 "我选B"
        val answerMatch3 = Regex("(?:答案|选|选择)[是为]?\\s*([A-Da-d])", RegexOption.IGNORE_CASE).find(text)

        answer = when {
            answerMatch1 != null -> answerMatch1.groupValues[1].uppercase()
            answerMatch2 != null -> answerMatch2.groupValues[1].uppercase()
            answerMatch3 != null -> answerMatch3.groupValues[1].uppercase()
            else -> "?"
        }

        // 提取解析
        val detailPatterns = listOf(
            Regex("解析[：:]\\s*(.+?)(?:\n|$)", RegexOption.DOT_MATCHES_ALL),
            Regex("原因[：:]\\s*(.+?)(?:\n|$)", RegexOption.DOT_MATCHES_ALL),
            Regex("因为[：:]\\s*(.+?)(?:\n|$)", RegexOption.DOT_MATCHES_ALL)
        )

        for (pattern in detailPatterns) {
            val match = pattern.find(text)
            if (match != null) {
                detail = match.groupValues[1].trim()
                break
            }
        }

        if (detail.isEmpty()) {
            val colonMatch = Regex("[：:](.+?)(?:\n|$)").find(text)
            if (colonMatch != null) {
                val potential = colonMatch.groupValues[1].trim()
                if (potential.isNotEmpty() && potential.uppercase() !in listOf("A", "B", "C", "D")) {
                    detail = potential
                }
            }
        }

        return AnswerResult(
            answer = answer,
            detail = detail.take(50),
            source = "DeepSeek"
        )
    }

    fun addLocalKnowledge(key: String, item: KnowledgeItem) {
        localKnowledge[key] = item
    }
}
