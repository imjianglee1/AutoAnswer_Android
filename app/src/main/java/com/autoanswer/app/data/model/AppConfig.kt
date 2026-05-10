package com.autoanswer.app.data.model

data class AppConfig(
    val apiKey: String = "",
    val baseUrl: String = "https://api.deepseek.com/v1",
    val model: String = "deepseek-chat",
    val enableSearch: Boolean = true,
    val scanInterval: Float = 1.0f,
    val captureRegion: CaptureRegion = CaptureRegion()
)
