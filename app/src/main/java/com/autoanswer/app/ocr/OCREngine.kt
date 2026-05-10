package com.autoanswer.app.ocr

import android.content.Context
import android.graphics.Bitmap
import com.autoanswer.app.data.model.QuestionData
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OCREngine(context: Context) {

    private val recognizer = TextRecognition.getClient(
        ChineseTextRecognizerOptions.Builder().build()
    )

    private val optionPatterns = mapOf(
        "A" to listOf(
            Regex("A[．、.、:：]\\s*(.+?)(?=(?:[B-D][．、.、:：]|$))", RegexOption.DOT_MATCHES_ALL),
            Regex("A[）)]\\s*(.+?)(?=(?:[B-D][）)]|$))", RegexOption.DOT_MATCHES_ALL),
            Regex("A\\s{2,}(.+?)(?=(?:[B-D]\\s{2,}|$))", RegexOption.DOT_MATCHES_ALL)
        ),
        "B" to listOf(
            Regex("B[．、.、:：]\\s*(.+?)(?=(?:[C-D][．、.、:：]|$))", RegexOption.DOT_MATCHES_ALL),
            Regex("B[）)]\\s*(.+?)(?=(?:[C-D][）)]|$))", RegexOption.DOT_MATCHES_ALL),
            Regex("B\\s{2,}(.+?)(?=(?:[C-D]\\s{2,}|$))", RegexOption.DOT_MATCHES_ALL)
        ),
        "C" to listOf(
            Regex("C[．、.、:：]\\s*(.+?)(?=(?:D[．、.、:：]|$))", RegexOption.DOT_MATCHES_ALL),
            Regex("C[）)]\\s*(.+?)(?=(?:D[）)]|$))", RegexOption.DOT_MATCHES_ALL),
            Regex("C\\s{2,}(.+?)(?=(?:D\\s{2,}|$))", RegexOption.DOT_MATCHES_ALL)
        ),
        "D" to listOf(
            Regex("D[．、.、:：]\\s*(.+?)(?=$)", RegexOption.DOT_MATCHES_ALL),
            Regex("D[）)]\\s*(.+?)(?=$)", RegexOption.DOT_MATCHES_ALL),
            Regex("D\\s{2,}(.+?)(?=$)", RegexOption.DOT_MATCHES_ALL)
        )
    )

    private val questionCleanPatterns = listOf(
        Regex("^\\d+[\\.\\u3001\\s]*") to "",
        Regex("^[\\u4e00\\u4e8c\\u4e09\\u56db\\u4e94\\u516d\\u4e03\\u516b\\u4e5d\\u5341\\u767e]+[\\.\\u3001\\s]*") to "",
        Regex("^(题目|问题|请回答)[：:]?\\s*", RegexOption.IGNORE_CASE) to "",
        Regex("^\\s*") to "",
        Regex("\\s*$") to ""
    )

    suspend fun recognize(bitmap: Bitmap): QuestionData {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val visionText = suspendCancellableCoroutine { continuation ->
                recognizer.process(image)
                    .addOnSuccessListener { text ->
                        continuation.resume(text)
                    }
                    .addOnFailureListener { e ->
                        continuation.resumeWithException(e)
                    }
            }

            val texts = visionText.textBlocks.flatMap { block ->
                block.lines.map { it.text }
            }

            if (texts.isEmpty()) {
                return emptyResult("no text detected")
            }

            val fullText = texts.joinToString("\n")
            val parsed = parseQuestion(fullText)
            parsed.copy(confidence = 0.9f)

        } catch (e: Exception) {
            emptyResult(e.message ?: "unknown error")
        }
    }

    private fun parseQuestion(text: String): QuestionData {
        if (text.isBlank()) {
            return emptyResult("text is empty")
        }

        val cleanedText = text.split("\n")
            .map { it.replace(Regex("[^\\S\\n]+"), " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")

        val options = mutableMapOf<String, String>()
        for (letter in listOf("A", "B", "C", "D")) {
            extractOption(cleanedText, letter)?.let { content ->
                options[letter] = content.take(150)
            }
        }

        val question = extractQuestion(cleanedText, options)

        return QuestionData(
            question = question.take(300),
            options = options,
            rawText = cleanedText,
            isValid = options.size >= 2,
            confidence = 0.9f
        )
    }

    private fun extractOption(text: String, letter: String): String? {
        val patterns = optionPatterns[letter] ?: return null
        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null) {
                val content = match.groupValues[1].trim()
                if (content.isNotEmpty()) {
                    return content
                }
            }
        }
        return null
    }

    private fun extractQuestion(text: String, options: Map<String, String>): String {
        if (options.isEmpty()) return text

        var firstPos = text.length
        for (letter in options.keys) {
            for (sep in listOf(".", "\u3001", ":", "：", ")", " ")) {
                val pattern = "$letter${Regex.escape(sep)}"
                val pos = text.indexOf(pattern)
                if (pos != -1 && pos < firstPos) {
                    firstPos = pos
                }
            }
        }

        val question = if (firstPos < text.length) {
            text.substring(0, firstPos).trim()
        } else {
            text
        }

        return questionCleanPatterns.fold(question) { acc, (pattern, replacement) ->
            pattern.replace(acc, replacement)
        }.trim()
    }

    private fun emptyResult(reason: String): QuestionData {
        return QuestionData(
            question = "",
            options = emptyMap(),
            rawText = "",
            isValid = false,
            confidence = 0f,
            error = reason
        )
    }

    fun close() {
        recognizer.close()
    }
}
