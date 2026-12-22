package com.nabracoach.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabracoach.app.data.LocalStore
import com.nabracoach.app.ui.screens.BankScreen
import com.nabracoach.app.ui.screens.InterviewScreen
import com.nabracoach.app.ui.screens.LiveInterpreterScreen
import com.nabracoach.app.ui.screens.SettingsScreen
import com.nabracoach.app.ui.screens.TranslatorScreen
import com.nabracoach.app.ui.theme.BgDark
import com.nabracoach.app.ui.theme.NabraCoachTheme
import com.nabracoach.app.ui.theme.PrimaryTeal
import com.nabracoach.app.ui.theme.PrimaryTealSoft
import com.nabracoach.app.ui.theme.SurfaceDark
import com.nabracoach.app.ui.theme.TextPrimary
import com.nabracoach.app.ui.theme.TextSecondary
import com.nabracoach.app.util.AppUpdateInfo
import com.nabracoach.app.util.UpdateChecker
import com.nabracoach.app.util.VoiceHelper
import kotlinx.coroutines.launch

private enum class NabraTab(val label: String, val icon: ImageVector) {
    TRANSLATOR("المترجم", Icons.Default.Translate),
    LIVE("مباشر", Icons.Default.GraphicEq),
    INTERVIEW("انترفيو", Icons.Default.RecordVoiceOver),
    BANK("إجاباتي", Icons.Default.Bookmarks),
    SETTINGS("الإعدادات", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    private lateinit var voiceHelper: VoiceHelper
    private lateinit var localStore: LocalStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        voiceHelper = VoiceHelper(this)
        localStore = LocalStore(this)

        setContent {
            NabraCoachTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NabraCoachApp(
                        localStore = localStore,
                        voiceHelper = voiceHelper
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        voiceHelper.release()
        super.onDestroy()
    }
}

@Composable
private fun NabraCoachApp(
    localStore: LocalStore,
    voiceHelper: VoiceHelper
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(NabraTab.TRANSLATOR) }
    var settings by remember { mutableStateOf(localStore.loadSettings()) }
    var savedEntries by remember { mutableStateOf(localStore.loadSavedEntries()) }
    var practiceCount by remember { mutableIntStateOf(localStore.getPracticeCount()) }
    var streakDays by remember { mutableIntStateOf(localStore.getStreakDays()) }

    // Auto-update state
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun speak(text: String, rateOverride: Float? = null) {
        voiceHelper.speak(
            text = text,
            accent = settings.accent,
            rate = rateOverride ?: settings.speechRate
        )
    }

    fun checkUpdates(showUpToDateMsg: Boolean) {
        scope.launch {
            val found = UpdateChecker.checkForUpdate(context)
            if (found != null) {
                availableUpdate = found
            } else if (showUpToDateMsg) {
                showMessage("إنت على أحدث نسخة بالفعل ✓ (${UpdateChecker.getCurrentVersionName(context)})")
            }
        }
    }

    LaunchedEffect(Unit) {
        checkUpdates(showUpToDateMsg = false)
    }

    availableUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = { if (!isDownloading) availableUpdate = null },
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "في تحديث جديد متاح (${update.versionName})",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = update.notes,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                    if (isDownloading) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryTeal,
                            trackColor = PrimaryTealSoft
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "جاري التحميل... ${(downloadProgress * 100).toInt()}%",
                            color = PrimaryTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDownloading,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        isDownloading = true
                        downloadProgress = 0f
                        scope.launch {
                            val ok = UpdateChecker.downloadAndInstallApk(
                                context = context,
                                update = update,
                                onProgress = { p -> downloadProgress = p }
                            )
                            isDownloading = false
                            if (!ok) {
                                showMessage("فعّل إذن تثبيت التطبيقات واضغط تحديث تاني")
                            } else {
                                availableUpdate = null
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (isDownloading) "جاري التحميل..." else "حدّث الآن",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                if (!isDownloading) {
                    TextButton(onClick = { availableUpdate = null }) {
                        Text("لاحقًا", color = TextSecondary)
                    }
                }
            }
        )
    }

    Scaffold(
        containerColor = BgDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = SurfaceDark, tonalElevation = 2.dp) {
                NabraTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryTeal,
                            selectedTextColor = PrimaryTeal,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = PrimaryTealSoft
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (activeTab) {
                NabraTab.TRANSLATOR -> TranslatorScreen(
                    settings = settings,
                    onSpeak = ::speak,
                    onSaveEntry = { entry -> savedEntries = localStore.saveEntry(entry) },
                    onShowMessage = ::showMessage
                )
                NabraTab.LIVE -> LiveInterpreterScreen(
                    settings = settings,
                    onSpeak = ::speak,
                    onShowMessage = ::showMessage
                )
                NabraTab.INTERVIEW -> InterviewScreen(
                    onSpeak = ::speak,
                    onPracticeLogged = {
                        practiceCount = localStore.incrementPracticeCount()
                        streakDays = localStore.getStreakDays()
                    },
                    onSaveEntry = { entry -> savedEntries = localStore.saveEntry(entry) },
                    onShowMessage = ::showMessage
                )
                NabraTab.BANK -> BankScreen(
                    entries = savedEntries,
                    practiceCount = practiceCount,
                    streakDays = streakDays,
                    onSpeak = ::speak,
                    onDelete = { id -> savedEntries = localStore.deleteEntry(id) }
                )
                NabraTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onUpdateSettings = { updated ->
                        settings = updated
                        localStore.saveSettings(updated)
                    },
                    onPreviewVoice = { accent, rate ->
                        voiceHelper.speak(
                            text = "I'm excited to learn and work with your team.",
                            accent = accent,
                            rate = rate
                        )
                    },
                    onCheckUpdates = { checkUpdates(showUpToDateMsg = true) },
                    onShowMessage = ::showMessage
                )
            }
        }
    }
}
