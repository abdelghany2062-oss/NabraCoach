package com.nabracoach.app.data

import com.nabracoach.app.model.AppSettings
import com.nabracoach.app.model.InterviewFeedback
import com.nabracoach.app.model.TranslationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object SmartEngine {

    private fun normalizeArabic(input: String): String {
        return input
            .lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .trim()
    }

    suspend fun translateSmart(
        rawInput: String,
        settings: AppSettings
    ): TranslationResult {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) {
            return NabraData.phrasePatterns.first().result
        }

        if (settings.aiApiKey.isNotBlank()) {
            val aiResult = tryTranslateWithAi(cleaned, settings)
            if (aiResult != null) return aiResult
        }

        return translateOffline(cleaned)
    }

    fun translateOffline(rawInput: String): TranslationResult {
        val norm = normalizeArabic(rawInput)
        val hasArabic = norm.any { it in '\u0600'..'\u06FF' }

        var bestPattern: NabraData.PhrasePattern? = null
        var bestScore = 0

        for (pattern in NabraData.phrasePatterns) {
            var score = 0
            for (kw in pattern.keywords) {
                val nKw = normalizeArabic(kw)
                if (norm.contains(nKw)) {
                    score += if (nKw.contains(" ")) 3 else 2
                }
            }
            if (score > bestScore) {
                bestScore = score
                bestPattern = pattern
            }
        }

        if (bestPattern != null && bestScore >= 2) {
            return bestPattern.result.copy(sourceText = rawInput)
        }

        return if (hasArabic) {
            TranslationResult(
                sourceText = rawInput,
                detectedIntent = "صياغة عامة (وضع غير متصل)",
                naturalEnglish = "In other words, I'd focus on explaining the main idea clearly: \"$rawInput\"",
                interviewPro = "To put it professionally, here is the key point I'd like to highlight based on my experience—let's connect this to measurable impact. (أضف مفتاح AI في الإعدادات لترجمة مفتوحة بالمعنى لأي جملة حرة).",
                shortDirect = "The key takeaway is clear communication and real impact.",
                literalTrap = "Translating word-for-word from Arabic sentence order.",
                whyNotLiteral = "الوضع المحلي بيغطي أهم جمل ومواقف الانترفيو المتكررة بدون إنترنت. لو عاوز ترجمة فورية بالمعنى لأي جملة حرة خارج القاموس، تقدر تضيف مفتاح API الخاص بيك في تبويب الإعدادات.",
                powerWords = listOf("key takeaway", "based on my experience", "measurable impact"),
                category = "عام"
            )
        } else {
            var upgraded = rawInput
            val appliedTips = mutableListOf<String>()
            val replacements = listOf(
                Regex("\\bi helped\\b", RegexOption.IGNORE_CASE) to "I contributed to",
                Regex("\\bi did\\b", RegexOption.IGNORE_CASE) to "I delivered",
                Regex("\\bi made\\b", RegexOption.IGNORE_CASE) to "I built",
                Regex("\\bvery good\\b", RegexOption.IGNORE_CASE) to "highly effective",
                Regex("\\bvery bad\\b", RegexOption.IGNORE_CASE) to "challenging",
                Regex("\\ba lot of\\b", RegexOption.IGNORE_CASE) to "substantial",
                Regex("\\bfix\\b", RegexOption.IGNORE_CASE) to "resolve",
                Regex("\\bwork with\\b", RegexOption.IGNORE_CASE) to "collaborate with",
                Regex("\\bmaybe\\b", RegexOption.IGNORE_CASE) to "likely"
            )
            for ((regex, rep) in replacements) {
                if (regex.containsMatchIn(upgraded)) {
                    upgraded = regex.replace(upgraded, rep)
                    appliedTips.add(rep)
                }
            }
            val polished = upgraded.replaceFirstChar { it.uppercase() }.let {
                if (it.endsWith(".") || it.endsWith("?") || it.endsWith("!")) it else "$it."
            }
            TranslationResult(
                sourceText = rawInput,
                detectedIntent = "تحسين صياغة إنجليزية (Upgrade)",
                naturalEnglish = polished,
                interviewPro = "Based on my experience, ${polished.replaceFirstChar { it.lowercase() }}",
                shortDirect = polished,
                literalTrap = if (appliedTips.isNotEmpty()) rawInput else "Using weak verbs like 'did / made / helped' or filler words.",
                whyNotLiteral = if (appliedTips.isNotEmpty()) {
                    "رفعنا مستوى الأفعال في جملتك لكلمات أقوى ومناسبة أكتر للانترفيو: ${appliedTips.joinToString(", ")}."
                } else {
                    "جملتك واضحة. عشان تبان أقوى في الانترفيو، اربطها بنتيجة ملموسة (أو فعّل مفتاح AI في الإعدادات لإعادة صياغة أعمق)."
                },
                powerWords = if (appliedTips.isNotEmpty()) appliedTips else listOf("Based on my experience", "clear result", "value added"),
                category = "Upgrade"
            )
        }
    }

    private suspend fun tryTranslateWithAi(
        input: String,
        settings: AppSettings
    ): TranslationResult? = withContext(Dispatchers.IO) {
        try {
            val url = URL(settings.aiBaseUrl.trim())
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer ${settings.aiApiKey.trim()}")
            }

            val systemPrompt = """
                You are NabraCoach, a friendly non-literal Arabic (Egyptian & MSA) to English interview coach.
                CRITICAL: Use SIMPLE, EVERYDAY, COMMON English words that are easy to pronounce and remember.
                Avoid hard corporate jargon or fancy vocabulary.
                Never translate literally. Translate by INTENT.
                Respond ONLY with a valid JSON object containing these exact keys:
                detectedIntent (short simple Arabic phrase),
                naturalEnglish (easy everyday spoken English),
                interviewPro (polite clear interview English using simple words),
                shortDirect (very short clear answer),
                literalTrap (what literal mistake to avoid in English),
                whyNotLiteral (short friendly explanation in Egyptian Arabic),
                powerWords (JSON array of 3 simple reusable English phrases),
                category (short Arabic tag).
            """.trimIndent()

            val body = JSONObject().apply {
                put("model", settings.aiModel.trim().ifBlank { "gpt-4o-mini" })
                put("temperature", 0.4)
                put(
                    "messages",
                    JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content", systemPrompt))
                        put(JSONObject().put("role", "user").put("content", input))
                    }
                )
            }

            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode !in 200..299) return@withContext null

            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val json = JSONObject(responseText)
            val content = json
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val parsed = JSONObject(content)
            val powerArr = parsed.optJSONArray("powerWords") ?: JSONArray()
            val powerList = mutableListOf<String>()
            for (i in 0 until powerArr.length()) {
                powerList.add(powerArr.getString(i))
            }

            TranslationResult(
                sourceText = input,
                detectedIntent = parsed.optString("detectedIntent", "ترجمة ذكية بالمعنى"),
                naturalEnglish = parsed.optString("naturalEnglish", input),
                interviewPro = parsed.optString("interviewPro", input),
                shortDirect = parsed.optString("shortDirect", input),
                literalTrap = parsed.optString("literalTrap", "Avoid word-for-word translation."),
                whyNotLiteral = parsed.optString("whyNotLiteral", "تمت الصياغة حسب المعنى والنبرة المناسبة للموقف."),
                powerWords = powerList,
                category = parsed.optString("category", "AI Coach"),
                isFromAi = true
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun translateLiveUtterance(
        text: String,
        fromEnglish: Boolean,
        settings: AppSettings
    ): Pair<String, String?> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return "" to null

        if (settings.aiApiKey.isNotBlank()) {
            val aiPair = tryTranslateLiveWithAi(cleaned, fromEnglish, settings)
            if (aiPair != null) return aiPair
        }

        return if (fromEnglish) {
            val lower = cleaned.lowercase()
            val matchedQ = NabraData.interviewQuestions.firstOrNull { q ->
                val keywords = q.questionEn.lowercase()
                    .replace("?", "")
                    .split(" ")
                    .filter { it.length > 3 }
                keywords.count { lower.contains(it) } >= 2
            }
            if (matchedQ != null) {
                matchedQ.questionAr to matchedQ.proAnswer
            } else {
                val res = translateOffline(cleaned)
                "المعنى التقريبي: ${res.detectedIntent} — ${res.naturalEnglish}" to res.interviewPro
            }
        } else {
            val res = translateOffline(cleaned)
            res.naturalEnglish to res.interviewPro
        }
    }

    private suspend fun tryTranslateLiveWithAi(
        text: String,
        fromEnglish: Boolean,
        settings: AppSettings
    ): Pair<String, String?>? = withContext(Dispatchers.IO) {
        try {
            val url = URL(settings.aiBaseUrl.trim())
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer ${settings.aiApiKey.trim()}")
            }
            val prompt = if (fromEnglish) {
                "Translate this spoken English sentence into simple, natural Egyptian Arabic meaning. Also suggest a short, EASY everyday English reply if it sounds like an interview question. Reply ONLY as JSON: {\"translation\":\"...\",\"reply\":\"...\"}"
            } else {
                "Translate this spoken Arabic/Egyptian sentence into SIMPLE, everyday spoken English and a polite easy interview version (no hard words). Reply ONLY as JSON: {\"translation\":\"...\",\"reply\":\"...\"}"
            }
            val body = JSONObject().apply {
                put("model", settings.aiModel.trim().ifBlank { "gpt-4o-mini" })
                put("temperature", 0.3)
                put(
                    "messages",
                    JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content", prompt))
                        put(JSONObject().put("role", "user").put("content", text))
                    }
                )
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode !in 200..299) return@withContext null
            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val content = JSONObject(responseText)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = JSONObject(content)
            val tr = parsed.optString("translation", "")
            val rp = parsed.optString("reply", "").ifBlank { null }
            if (tr.isBlank()) null else tr to rp
        } catch (_: Exception) {
            null
        }
    }

    fun evaluateAnswer(rawAnswer: String): InterviewFeedback {
        val text = rawAnswer.trim()
        val lower = text.lowercase()
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val wordCount = words.size

        val situationSignals = listOf("when", "during", "while", "once", "at my", "project", "role", "last", "لما", "كنت", "في شغل", "مشروع")
        val taskSignals = listOf("needed to", "goal", "deadline", "challenge", "problem", "responsible", "had to", "مطلوب", "هدف", "مشكله", "تحدي", "مسؤول")
        val actionSignals = listOf("i led", "i built", "i organized", "i focused", "i talked", "i listened", "i created", "i aligned", "i helped", "i fixed", "i prioritized", "عملت", "قررت", "نظمت", "حليت", "اتكلمت")
        val resultSignals = listOf("result", "outcome", "achieved", "improved", "delivered", "on time", "saved", "increased", "reduced", "%", "نجحنا", "النتيجه", "خلصنا", "اتحسن", "في المعاد")

        val hasS = situationSignals.any { lower.contains(it) } || wordCount >= 18
        val hasT = taskSignals.any { lower.contains(it) }
        val hasA = actionSignals.any { lower.contains(it) } || lower.contains("i ")
        val hasR = resultSignals.any { lower.contains(it) }

        val fillerCandidates = listOf("um", "uh", "like", "actually", "basically", "stuff", "things", "very", "يعني", "بصراحه", "كده", "مش عارف")
        val fillersFound = fillerCandidates.filter { filler ->
            Regex("(^|\\s)${Regex.escape(filler)}(\\s|[.,!?]|$)").containsMatchIn(lower)
        }

        val tips = NabraData.powerVerbUpgrades.filter { (weak, _) ->
            lower.contains(weak)
        }

        var score = 35
        if (hasS) score += 12
        if (hasT) score += 13
        if (hasA) score += 18
        if (hasR) score += 17
        if (wordCount in 25..120) score += 10
        else if (wordCount < 12) score -= 12
        score -= (fillersFound.size * 5)
        score = score.coerceIn(15, 100)

        val coachMessage = when {
            wordCount < 10 -> "إجابتك قصيرة شوية! حاول تحكي الموقف + عملت إيه + النتيجة في 3 جمل على الأقل."
            score >= 85 -> "ممتاز جدًا! إجابتك متماسكة ومقنعة وقريبة من مستوى المحترفين. اسمع النسخة الـ Pro وخد منها تعبير واحد يرفعها أكتر."
            score >= 65 -> "بداية قوية! ركّز بس إنك تذكر **النتيجة (Result)** في الآخر بوضوح وتقلل الكلمات الحشوية."
            else -> "فكرتك وصلت، لكنها محتاجة ترتيب (STAR): ابدأ بالسياق، وبعدين إنت عملت إيه تحديدًا، واختم بالنتيجة."
        }

        return InterviewFeedback(
            overallScore = score,
            starSituation = hasS,
            starTask = hasT,
            starAction = hasA,
            starResult = hasR,
            wordCount = wordCount,
            fillerWordsFound = fillersFound,
            upgradeTips = tips,
            coachMessageAr = coachMessage
        )
    }
}
