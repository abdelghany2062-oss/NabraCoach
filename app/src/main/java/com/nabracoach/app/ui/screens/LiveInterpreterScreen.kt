package com.nabracoach.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.nabracoach.app.data.SmartEngine
import com.nabracoach.app.model.AppSettings
import com.nabracoach.app.model.LiveTurn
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LiveInterpreterScreen(
    settings: AppSettings,
    onSpeak: (String, Float?) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var listenEnglish by remember { mutableStateOf(true) }
    var isListening by remember { mutableStateOf(false) }
    var partialText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("اضغط المايك عشان يفضل مفتوح ويترجم لك أول بأول") }
    val turns = remember { mutableStateListOf<LiveTurn>() }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    fun startListeningLoop() {
        if (recognizer == null) {
            onShowMessage("خدمة الصوت غير متاحة على الجهاز ده")
            isListening = false
            return
        }
        val lang = if (listenEnglish) "en-US" else "ar-EG"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            recognizer.startListening(intent)
        } catch (_: Exception) {
            isListening = false
            statusText = "تعذر تشغيل المايك الآن"
        }
    }

    DisposableEffect(recognizer, listenEnglish, isListening) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                statusText = if (listenEnglish) "المايك شغال — بسمع إنجليزي..." else "المايك شغال — بسمع عربي..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                if (isListening) {
                    scope.launch {
                        delay(250)
                        if (isListening) startListeningLoop()
                    }
                }
            }
            override fun onResults(results: Bundle?) {
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                partialText = ""
                if (!spoken.isNullOrBlank()) {
                    val isEn = listenEnglish
                    scope.launch {
                        val (translated, reply) = SmartEngine.translateLiveUtterance(spoken, isEn, settings)
                        turns.add(
                            0,
                            LiveTurn(
                                id = "live_${System.currentTimeMillis()}",
                                direction = if (isEn) "إنجليزي ← عربي" else "عربي ← إنجليزي",
                                originalText = spoken,
                                translatedText = translated,
                                suggestedReply = reply
                            )
                        )
                    }
                }
                if (isListening) {
                    scope.launch {
                        delay(180)
                        if (isListening) startListeningLoop()
                    }
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val live = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (!live.isNullOrBlank()) {
                    partialText = live
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {}
    }

    DisposableEffect(Unit) {
        onDispose {
            isListening = false
            recognizer?.stopListening()
            recognizer?.destroy()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListening = true
            startListeningLoop()
        } else {
            onShowMessage("محتاجين إذن المايك للترجمة الفورية")
        }
    }

    fun toggleMic() {
        if (isListening) {
            isListening = false
            partialText = ""
            recognizer?.stopListening()
            statusText = "المايك متوقف"
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                isListening = true
                startListeningLoop()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val micColor by animateColorAsState(
        targetValue = if (isListening) AccentRose else PrimaryTeal,
        label = "mic_color"
    )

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
                    text = "ترجمة فورية",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "افتح المايك وأول ما حد يتكلم يترجم لك فورًا",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            if (turns.isNotEmpty()) {
                IconButton(onClick = { turns.clear() }) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "مسح", tint = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = listenEnglish,
                onClick = {
                    listenEnglish = true
                    if (isListening) {
                        recognizer?.stopListening()
                        startListeningLoop()
                    }
                },
                label = { Text("اسمع إنجليزي ← عربي", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AccentIndigoSoft,
                    selectedLabelColor = AccentIndigo
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = listenEnglish,
                    borderColor = CardBorder,
                    selectedBorderColor = AccentIndigo.copy(alpha = 0.4f)
                )
            )
            FilterChip(
                selected = !listenEnglish,
                onClick = {
                    listenEnglish = false
                    if (isListening) {
                        recognizer?.stopListening()
                        startListeningLoop()
                    }
                },
                label = { Text("اتكلم عربي ← إنجليزي", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryTealSoft,
                    selectedLabelColor = PrimaryTeal
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = !listenEnglish,
                    borderColor = CardBorder,
                    selectedBorderColor = PrimaryTeal.copy(alpha = 0.4f)
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, if (isListening) AccentRose.copy(alpha = 0.35f) else CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    onClick = { toggleMic() },
                    shape = CircleShape,
                    color = micColor,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isListening) "إيقاف" else "تشغيل المايك",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isListening) {
                        Icon(
                            Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = AccentRose,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = statusText,
                        color = if (isListening) TextPrimary else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isListening) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }

                if (partialText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceVariantDark,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (listenEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl
                        ) {
                            Text(
                                text = partialText,
                                color = PrimaryTeal,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (turns.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "أول ما حد يتكلم، الترجمة هتظهر هنا بخط واضح ومعاها رد سهل ومناسب جاهز للاستخدام.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(18.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                turns.forEach { turn ->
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
                                    color = AccentIndigoSoft
                                ) {
                                    Text(
                                        text = turn.direction,
                                        color = AccentIndigo,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeak(turn.suggestedReply ?: turn.translatedText, null) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "نطق", tint = PrimaryTeal, modifier = Modifier.size(19.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = turn.originalText, color = TextSecondary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = turn.translatedText,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp
                            )
                            turn.suggestedReply?.let { reply ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PrimaryTealSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "رد سهل مقترح:",
                                            color = PrimaryTeal,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = reply,
                                                color = TextPrimary,
                                                fontSize = 14.sp,
                                                lineHeight = 21.sp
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

        Spacer(modifier = Modifier.height(24.dp))
    }
}
