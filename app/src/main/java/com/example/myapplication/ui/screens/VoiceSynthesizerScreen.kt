package com.example.myapplication.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.myapplication.ui.SynthesisState
import com.example.myapplication.ui.VoiceAppViewModel
import com.example.myapplication.ui.components.AudioWaveformVisualizer
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSynthesizerScreen(
    viewModel: VoiceAppViewModel,
    onNavigateToLibrary: () -> Unit
) {
    val context = LocalContext.current
    val selectedVoice by viewModel.selectedVoice.collectAsState()
    val synthesisState by viewModel.synthesisState.collectAsState()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsState()
    val playbackProgress by viewModel.playerManager.playbackProgress.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()

    var textInput by remember { mutableStateOf("مرحباً بكم! هذا مقطع صوتي تجريبي تم توليده بنجاح باستخدام نبرة الصوت العربية المستنسخة.") }

    var pitch by remember { mutableStateOf(selectedVoice?.pitch ?: 1.0f) }
    var speed by remember { mutableStateOf(selectedVoice?.speed ?: 1.0f) }
    var stability by remember { mutableStateOf(selectedVoice?.stability ?: 0.75f) }
    var showApiSettings by remember { mutableStateOf(false) }

    var showDownloadDialog by remember { mutableStateOf(false) }
    var downloadFileName by remember { mutableStateOf("") }

    val quickSamples = listOf(
        "أهلاً بكم في تطبيق محاكاة واستنساخ الأصوات العربية.",
        "إن اللغة العربية تتألق بالبيان والفصاحة في كل الكلمات.",
        "تم إنشاء هذه النبرة باستخدام الذكاء الاصطناعي المتقدم."
    )

    LaunchedEffect(selectedVoice) {
        selectedVoice?.let {
            pitch = it.pitch
            speed = it.speed
            stability = it.stability
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مُحوّل النص إلى صوت بالنبرة", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showApiSettings = !showApiSettings }) {
                        Icon(Icons.Default.Key, contentDescription = "مفتاح API", tint = if (apiKey.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Selected Voice Header Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = selectedVoice?.name ?: "لم يتم اختيار نبرة",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${selectedVoice?.accent ?: "عربي"} • ${selectedVoice?.gender ?: "رجل"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = onNavigateToLibrary,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("تغيير النبرة", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // API Key Settings Option (Optional)
            AnimatedVisibility(visible = showApiSettings) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إعداد مفتاح API للذكاء الاصطناعي (اختياري)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { viewModel.setApiKey(it) },
                            placeholder = { Text("أدخل API Key لخدمة ElevenLabs أو السيرفر الخاص...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // Arabic Text Input Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "النص العربي للتوليد الصوتي",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        placeholder = { Text("اكتب النص العربي هنا ليتم نطقه بالنبرة المستنسخة...") },
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("نصوص نموذجية سريعة:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickSamples.forEachIndexed { idx, sample ->
                            AssistChip(
                                onClick = { textInput = sample },
                                label = { Text("نموذج ${idx + 1}", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.FormatQuote, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Voice Control Fine Tuning Sliders
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ضبط النبرة الدقيق (Voice Controls)", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pitch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("حدة الصوت (Pitch):", fontSize = 12.sp)
                        Text("${String.format(java.util.Locale.US, "%.2f", pitch)}x", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = pitch,
                        onValueChange = { pitch = it },
                        valueRange = 0.5f..1.5f,
                        steps = 10
                    )

                    // Speed
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("سرعة النطق (Speed):", fontSize = 12.sp)
                        Text("${String.format(java.util.Locale.US, "%.2f", speed)}x", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = speed,
                        onValueChange = { speed = it },
                        valueRange = 0.5f..2.0f,
                        steps = 15
                    )

                    // Stability
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("استقرار النبرة (Stability):", fontSize = 12.sp)
                        Text("${(stability * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = stability,
                        onValueChange = { stability = it },
                        valueRange = 0.1f..1.0f
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Generate Button
            Button(
                onClick = { viewModel.generateSpeech(textInput) },
                enabled = synthesisState !is SynthesisState.Generating && textInput.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (synthesisState is SynthesisState.Generating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("جاري توليد الصوت بالنبرة...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("توليد الصوت بالنبرة المستنسخة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Result Player Section
            AnimatedVisibility(visible = synthesisState is SynthesisState.Success) {
                val file = (synthesisState as? SynthesisState.Success)?.audioFile
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الصوت المولّد بالنبرة الحالية ✓", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                            Row {
                                // Download Button
                                IconButton(
                                    onClick = {
                                        val voiceNameTag = selectedVoice?.name?.replace(" ", "_") ?: "عربي"
                                        downloadFileName = "مقطع_صوتي_${voiceNameTag}_${System.currentTimeMillis() % 10000}"
                                        showDownloadDialog = true
                                    }
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = "تنزيل", tint = MaterialTheme.colorScheme.primary)
                                }

                                // Share Button
                                IconButton(
                                    onClick = {
                                        file?.let { audioFile ->
                                            try {
                                                val uri = FileProvider.getUriForFile(
                                                    context,
                                                    "${context.packageName}.fileprovider",
                                                    audioFile
                                                )
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "audio/*"
                                                    putExtra(Intent.EXTRA_STREAM, uri)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة المقطع الصوتي"))
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        AudioWaveformVisualizer(
                            isPlaying = isPlaying,
                            barCount = 28,
                            modifier = Modifier.height(44.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { playbackProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = {
                                    file?.let {
                                        if (isPlaying) viewModel.stopAudio() else viewModel.playAudio(it.absolutePath)
                                    }
                                },
                                shape = CircleShape,
                                modifier = Modifier.size(54.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Download Dialog with customizable file name
    if (showDownloadDialog) {
        val file = (synthesisState as? SynthesisState.Success)?.audioFile
        AlertDialog(
            onDismissRequest = { showDownloadDialog = false },
            icon = { Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("تنزيل المقطع الصوتي", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "أدخل اسم الملف لحفظ الصوت في مجلد التنزيلات (Downloads):",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = downloadFileName,
                        onValueChange = { downloadFileName = it },
                        label = { Text("اسم الملف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDownloadDialog = false
                        file?.let { audioFile ->
                            val success = saveAudioToPublicDownloads(context, audioFile, downloadFileName)
                            if (success) {
                                Toast.makeText(context, "تم حفظ الصوت بنجاح في مجلد التنزيلات (Downloads) ✓", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "حدث خطأ أثناء حفظ الملف الصوتي", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تنزيل وحفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDownloadDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

private fun saveAudioToPublicDownloads(context: Context, sourceFile: File, userFileName: String): Boolean {
    val cleanName = if (userFileName.isBlank()) "arabic_voice_clip" else userFileName.trim()
    val finalFileName = if (cleanName.endsWith(".wav") || cleanName.endsWith(".mp3") || cleanName.endsWith(".m4a")) {
        cleanName
    } else {
        "$cleanName.mp3"
    }

    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, finalFileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    sourceFile.inputStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                true
            } else false
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val destFile = File(downloadsDir, finalFileName)
            sourceFile.copyTo(destFile, overwrite = true)
            true
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}
