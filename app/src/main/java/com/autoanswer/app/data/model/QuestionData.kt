package com.autoanswer.app.data.model

data class QuestionData(
    val question: String = "",
    val options: Map<String, String> = emptyMap(),
    val rawText: String = "",
    val isValid: Boolean = false,
    val confidence: Float = 0f,
    val error: String? = null
)
