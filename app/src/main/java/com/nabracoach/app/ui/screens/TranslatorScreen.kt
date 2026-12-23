package com.nabracoach.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabracoach.app.data.NabraData
import com.nabracoach.app.data.SmartEngine
import com.nabracoach.app.model.AppSettings
import com.nabracoach.app.model.SavedEntry
import com.nabracoach.app.model.TranslationResult
import com.nabracoach.app.ui.theme.AccentAmber
import com.nabracoach.app.ui.theme.AccentAmberSoft
import com.nabracoach.app.ui.theme.AccentEmerald
import com.nabracoach.app.ui.theme.AccentIndigo
import com.nabracoach.app.ui.theme.AccentIndigoSoft
import com.nabracoach.app.ui.theme.BgDark
import com.nabracoach.app.ui.theme.CardBorder
import com.nabracoach.app.ui.theme.PrimaryTeal
import com.nabracoach.app.ui.theme.PrimaryTealSoft
import com.nabracoach.app.ui.theme.SurfaceDark
import com.nabracoach.app.ui.theme.SurfaceVariantDark
import com.nabracoach.app.ui.theme.TextPrimary
import com.nabracoach.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslatorScreen(
    settings: AppSettings,
    onSpeak: (String, Float?) -> Unit,
    onSaveEntry: (SavedEntry) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var inputText by remember { mutableStateOf("") }
    var voiceLang by remember { mutableStateOf("ar-EG") }
    var isLoading by remember { mutableStateOf(false) }
    var result by remember {
        mutableStateOf<TranslationResult?>(NabraData.phrasePatterns.first().result)
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val spoken = activityResult.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                inputText = spoken
                scope.launch {
                    isLoading = true
                    result = SmartEngine.translateSmart(spoken, settings)
                    isLoading = false
                }
            }
        }
    }

    fun launchVoice(lang: String) {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
                putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    if (lang.startsWith("ar")) "اتكلم بالعربي" else "Speak in English"
                )
            }
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            onShowMessage("خدمة الصوت غير متاحة على الجهاز ده")
        }
    }

    fun runTranslate(text: String) {
        if (text.isBlank()) {
            onShowMessage("اكتب أو قول جملة الأول")
            return
        }
        scope.launch {
            isLoading = true
            result = SmartEngine.translateSmart(text, settings)
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        // Simple welcoming header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "نَبرة",
                    color = PrimaryTeal,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "إنجليزي سهل وطبيعي — مش حرفي",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PrimaryTealSoft
            ) {
                Text(
                    text = if (settings.aiApiKey.isNotBlank()) "AI مباشر" else "بدون نت",
                    color = PrimaryTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Clean Input Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            "عاوز تقول إيه؟\nمثال: سبت شغلي القديم عشان مفيش نمو",
                            color = TextSecondary.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    trailingIcon = {
                        if (inputText.isNotEmpty()) {
                            IconButton(onClick = { inputText = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "مسح", tint = TextSecondary)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTeal,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = BgDark,
                        unfocusedContainerColor = BgDark,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = voiceLang == "ar-EG",
                        onClick = { voiceLang = "ar-EG" },
                        label = { Text("مايك عربي", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryTealSoft,
                            selectedLabelColor = PrimaryTeal
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = voiceLang == "ar-EG",
                            borderColor = CardBorder,
                            selectedBorderColor = PrimaryTeal.copy(alpha = 0.4f)
                        )
                    )
                    FilterChip(
                        selected = voiceLang == "en-US",
                        onClick = { voiceLang = "en-US" },
                        label = { Text("مايك إنجليزي", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentIndigoSoft,
                            selectedLabelColor = AccentIndigo
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = voiceLang == "en-US",
                            borderColor = CardBorder,
                            selectedBorderColor = AccentIndigo.copy(alpha = 0.4f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { runTranslate(inputText) },
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ترجم بالمعنى", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                        }
                    }

                    Surface(
                        onClick = { launchVoice(voiceLang) },
                        shape = CircleShape,
                        color = PrimaryTealSoft,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Mic,
                                contentDescription = "تحدث",
                                tint = PrimaryTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick suggestions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NabraData.quickSuggestions.forEach { sample ->
                Surface(
                    onClick = {
                        inputText = sample
                        runTranslate(sample)
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = sample,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick rescue phrases bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = AccentAmber,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "جمل إنقاذ سريعة (مواقف يومية):",
                color = AccentAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NabraData.rescuePhrases.forEach { phrase ->
                Surface(
                    onClick = {
                        inputText = phrase
                        runTranslate(phrase)
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = AccentAmberSoft,
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = phrase,
                        color = AccentAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Translation Output
        AnimatedVisibility(visible = result != null) {
            result?.let { res ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المعنى: ${res.detectedIntent}",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Surface(
                            onClick = {
                                onSaveEntry(
                                    SavedEntry(
                                        id = "tr_${System.currentTimeMillis()}",
                                        title = res.detectedIntent,
                                        sourceText = res.sourceText,
                                        naturalEnglish = res.naturalEnglish,
                                        interviewPro = res.interviewPro,
                                        shortDirect = res.shortDirect,
                                        category = res.category,
                                        timestamp = System.currentTimeMillis()
                                    )
                                )
                                onShowMessage("اتحفظت في إجاباتي ✓")
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryTealSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.BookmarkAdd,
                                    contentDescription = "حفظ",
                                    tint = PrimaryTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حفظ", color = PrimaryTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    LevelResultCard(
                        badge = "سهلة وطبيعية (الأسهل)",
                        accent = PrimaryTeal,
                        text = res.naturalEnglish,
                        onPlay = { onSpeak(res.naturalEnglish, null) },
                        onPlaySlow = { onSpeak(res.naturalEnglish, 0.72f) },
                        onCopy = {
                            clipboard.setText(AnnotatedString(res.naturalEnglish))
                            onShowMessage("تم النسخ")
                        }
                    )

                    LevelResultCard(
                        badge = "للانترفيو (مرتبة وبسيطة)",
                        accent = AccentIndigo,
                        text = res.interviewPro,
                        onPlay = { onSpeak(res.interviewPro, null) },
                        onPlaySlow = { onSpeak(res.interviewPro, 0.72f) },
                        onCopy = {
                            clipboard.setText(AnnotatedString(res.interviewPro))
                            onShowMessage("تم النسخ")
                        }
                    )

                    LevelResultCard(
                        badge = "مختصرة (رد سريع)",
                        accent = AccentEmerald,
                        text = res.shortDirect,
                        onPlay = { onSpeak(res.shortDirect, null) },
                        onPlaySlow = { onSpeak(res.shortDirect, 0.72f) },
                        onCopy = {
                            clipboard.setText(AnnotatedString(res.shortDirect))
                            onShowMessage("تم النسخ")
                        }
                    )

                    // Friendly Tip instead of harsh warning
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AccentAmberSoft),
                        border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(15.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "نصيحة سريعة (بلاش الترجمة الحرفية)",
                                    color = AccentAmber,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "×  \"${res.literalTrap}\"",
                                    color = AccentAmber,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = res.whyNotLiteral,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    // Easy Phrases Chips
                    if (res.powerWords.isNotEmpty()) {
                        Column {
                            Text(
                                text = "كلمات سهلة احفظها (اضغط عشان تسمعها):",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    res.powerWords.forEach { word ->
                                        Surface(
                                            onClick = { onSpeak(word, 0.85f) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = SurfaceDark,
                                            border = BorderStroke(1.dp, CardBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = word,
                                                    color = TextPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    Icons.Default.VolumeUp,
                                                    contentDescription = "نطق",
                                                    tint = PrimaryTeal,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun LevelResultCard(
    badge: String,
    accent: Color,
    text: String,
    onPlay: () -> Unit,
    onPlaySlow: () -> Unit,
    onCopy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = badge,
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onPlay, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = "استمع",
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onPlaySlow, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Default.SlowMotionVideo,
                            contentDescription = "بطيء",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "نسخ",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = text,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
