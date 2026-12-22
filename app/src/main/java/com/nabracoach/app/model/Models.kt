package com.nabracoach.app.model

data class TranslationResult(
    val sourceText: String,
    val detectedIntent: String,
    val naturalEnglish: String,
    val interviewPro: String,
    val shortDirect: String,
    val literalTrap: String,
    val whyNotLiteral: String,
    val powerWords: List<String>,
    val category: String,
    val isFromAi: Boolean = false
)

data class InterviewQuestion(
    val id: String,
    val category: String,
    val categoryAr: String,
    val questionEn: String,
    val questionAr: String,
    val hintAr: String,
    val keyPoints: List<String>,
    val naturalAnswer: String,
    val proAnswer: String,
    val shortAnswer: String,
    val trapAr: String
)

data class InterviewFeedback(
    val overallScore: Int,
    val starSituation: Boolean,
    val starTask: Boolean,
    val starAction: Boolean,
    val starResult: Boolean,
    val wordCount: Int,
    val fillerWordsFound: List<String>,
    val upgradeTips: List<Pair<String, String>>,
    val coachMessageAr: String
)

data class SavedEntry(
    val id: String,
    val title: String,
    val sourceText: String,
    val naturalEnglish: String,
    val interviewPro: String,
    val shortDirect: String,
    val category: String,
    val timestamp: Long
)

data class AppSettings(
    val accent: String = "US",
    val speechRate: Float = 0.95f,
    val aiApiKey: String = "",
    val aiBaseUrl: String = "https://api.openai.com/v1/chat/completions",
    val aiModel: String = "gpt-4o-mini"
)

data class LiveTurn(
    val id: String,
    val direction: String,
    val originalText: String,
    val translatedText: String,
    val suggestedReply: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

