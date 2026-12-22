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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.nabracoach.app.model.InterviewFeedback
import com.nabracoach.app.model.SavedEntry
import com.nabracoach.app.ui.theme.AccentAmber
import com.nabracoach.app.ui.theme.AccentAmberSoft
import com.nabracoach.app.ui.theme.AccentEmerald
import com.nabracoach.app.ui.theme.AccentIndigo
import com.nabracoach.app.ui.theme.AccentIndigoSoft
import com.nabracoach.app.ui.theme.AccentRose
import com.nabracoach.app.ui.theme.BgDark
import com.nabracoach.app.ui.theme.CardBorder
import com.nabracoach.app.ui.theme.PrimaryTeal
import com.nabracoach.app.ui.theme.PrimaryTealSoft
import com.nabracoach.app.ui.theme.SurfaceDark
import com.nabracoach.app.ui.theme.SurfaceVariantDark
import com.nabracoach.app.ui.theme.TextPrimary
import com.nabracoach.app.ui.theme.TextSecondary

@Composable
fun InterviewScreen(
    onSpeak: (String, Float?) -> Unit,
    onPracticeLogged: () -> Unit,
    onSaveEntry: (SavedEntry) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val categories = listOf("الكل", "الافتتاحية", "الدوافع", "نقاط القوة", "نقاط الضعف", "المواقف (STAR)", "الراتب والختام", "الختام")
    var selectedCat by remember { mutableStateOf("الكل") }
    val filteredQuestions = remember(selectedCat) {
        if (selectedCat == "الكل") NabraData.interviewQuestions
        else NabraData.interviewQuestions.filter { it.categoryAr == selectedCat }
    }

    var currentIndex by remember(selectedCat) { mutableIntStateOf(0) }
    val question = filteredQuestions.getOrElse(currentIndex) { NabraData.interviewQuestions.first() }

    var userAnswer by remember(question.id) { mutableStateOf("") }
    var feedback by remember(question.id) { mutableStateOf<InterviewFeedback?>(null) }
    var showModels by remember(question.id) { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val spoken = activityResult.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                userAnswer = if (userAnswer.isBlank()) spoken else "$userAnswer $spoken"
            }
        }
    }

    fun launchAnswerMic() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Answer in simple English...")
            }
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            onShowMessage("خدمة الصوت غير متاحة على الجهاز ده")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "تمرين الانترفيو",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "جاوب بكلام بسيط وخُد تقييم فوري",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PrimaryTealSoft
            ) {
                Text(
                    text = "${currentIndex + 1} / ${filteredQuestions.size}",
                    color = PrimaryTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryTealSoft,
                        selectedLabelColor = PrimaryTeal
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCat == cat,
                        borderColor = CardBorder,
                        selectedBorderColor = PrimaryTeal.copy(alpha = 0.4f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Question Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentIndigoSoft
                    ) {
                        Text(
                            text = question.categoryAr,
                            color = AccentIndigo,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onSpeak(question.questionEn, 0.9f) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = "اسمع السؤال", tint = PrimaryTeal)
                        }
                        IconButton(
                            onClick = {
                                currentIndex = if (currentIndex > 0) currentIndex - 1 else filteredQuestions.lastIndex
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "السابق", tint = TextSecondary)
                        }
                        IconButton(
                            onClick = {
                                currentIndex = if (currentIndex < filteredQuestions.lastIndex) currentIndex + 1 else 0
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "التالي", tint = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = question.questionEn,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 27.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = question.questionAr, color = TextSecondary, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceVariantDark,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = question.hintAr,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Answer Input
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("إجابتك بالإنجليزي:", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = userAnswer,
                        onValueChange = { userAnswer = it },
                        placeholder = {
                            Text(
                                "Write or speak a simple answer...",
                                color = TextSecondary.copy(alpha = 0.65f),
                                fontSize = 14.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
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
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (userAnswer.isBlank()) {
                                onShowMessage("اكتب أو سجل إجابتك الأول")
                            } else {
                                feedback = SmartEngine.evaluateAnswer(userAnswer)
                                onPracticeLogged()
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("قيّم إجابتي", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    }

                    Surface(
                        onClick = { launchAnswerMic() },
                        shape = CircleShape,
                        color = PrimaryTealSoft,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Mic, contentDescription = "سجل إجابتك", tint = PrimaryTeal, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = feedback != null) {
            feedback?.let { fb ->
                Spacer(modifier = Modifier.height(14.dp))
                val scoreColor = when {
                    fb.overallScore >= 80 -> AccentEmerald
                    fb.overallScore >= 60 -> AccentAmber
                    else -> AccentRose
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تقييم المدرب", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${fb.overallScore} / 100", color = scoreColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { fb.overallScore / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = scoreColor,
                            trackColor = SurfaceVariantDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(fb.coachMessageAr, color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StarBadge("سياق", fb.starSituation)
                            StarBadge("مهمة", fb.starTask)
                            StarBadge("فعلك", fb.starAction)
                            StarBadge("نتيجة", fb.starResult)
                        }
                        if (fb.fillerWordsFound.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("قلل من: ${fb.fillerWordsFound.joinToString(", ")}", color = AccentAmber, fontSize = 12.sp)
                            }
                        }
                        if (fb.upgradeTips.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            fb.upgradeTips.forEach { (weak, tip) ->
                                Text("• بدل \"$weak\" ← $tip", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { showModels = !showModels },
                modifier = Modifier.weight(1f).height(46.dp),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (showModels) "إخفاء الإجابات السهلة" else "شوف إجابات سهلة جاهزة",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Surface(
                onClick = {
                    onSaveEntry(
                        SavedEntry(
                            id = "iv_${question.id}",
                            title = question.questionEn,
                            sourceText = question.questionAr,
                            naturalEnglish = question.naturalAnswer,
                            interviewPro = if (userAnswer.isNotBlank()) userAnswer else question.proAnswer,
                            shortDirect = question.shortAnswer,
                            category = question.categoryAr,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    onShowMessage("اتحفظت في إجاباتي ✓")
                },
                shape = RoundedCornerShape(12.dp),
                color = PrimaryTealSoft,
                modifier = Modifier.height(46.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = "حفظ", tint = PrimaryTeal, modifier = Modifier.size(20.dp))
                }
            }
        }

        AnimatedVisibility(visible = showModels) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LevelResultCard(
                    badge = "سهلة وطبيعية (الأسهل)",
                    accent = PrimaryTeal,
                    text = question.naturalAnswer,
                    onPlay = { onSpeak(question.naturalAnswer, null) },
                    onPlaySlow = { onSpeak(question.naturalAnswer, 0.72f) },
                    onCopy = {
                        clipboard.setText(AnnotatedString(question.naturalAnswer))
                        onShowMessage("تم النسخ")
                    }
                )
                LevelResultCard(
                    badge = "للانترفيو (مرتبة وبسيطة)",
                    accent = AccentIndigo,
                    text = question.proAnswer,
                    onPlay = { onSpeak(question.proAnswer, null) },
                    onPlaySlow = { onSpeak(question.proAnswer, 0.72f) },
                    onCopy = {
                        clipboard.setText(AnnotatedString(question.proAnswer))
                        onShowMessage("تم النسخ")
                    }
                )
                LevelResultCard(
                    badge = "مختصرة (رد سريع)",
                    accent = AccentEmerald,
                    text = question.shortAnswer,
                    onPlay = { onSpeak(question.shortAnswer, null) },
                    onPlaySlow = { onSpeak(question.shortAnswer, 0.72f) },
                    onCopy = {
                        clipboard.setText(AnnotatedString(question.shortAnswer))
                        onShowMessage("تم النسخ")
                    }
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AccentAmberSoft,
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "نصيحة: ${question.trapAr}", color = TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StarBadge(label: String, hit: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (hit) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (hit) AccentEmerald else TextSecondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = if (hit) TextPrimary else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (hit) FontWeight.Bold else FontWeight.Normal
        )
    }
}
