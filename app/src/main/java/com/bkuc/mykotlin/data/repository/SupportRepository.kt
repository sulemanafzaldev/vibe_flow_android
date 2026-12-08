package com.bkuc.mykotlin.data.repository

class SupportRepository {
    fun answer(question: String): String = when {
        question.contains("save", true) -> "Tap the three-dot button on a video, then choose Save video."
        question.contains("find", true) || question.contains("search", true) -> "Search is planned for the next screen update."
        else -> "VibeFlow AI support is a UI demo for now; connect an AI service to enable live answers."
    }
}
