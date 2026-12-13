package com.example.myapplication.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.CloningState
import com.example.myapplication.ui.VoiceAppViewModel
import com.example.myapplication.ui.components.AudioWaveformVisualizer
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceCloningStudioScreen(
    viewModel: VoiceAppViewModel,
    onCloneSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val isRecording by viewModel.recorderManager.isRecording.collectAsState()
    val amplitude by viewModel.recorderManager.amplitude.collectAsState()
    val isPlaying by viewModel.playerManager.isPlaying.collectAsState()
    val cloningState by viewModel.cloningState.collectAsState()

    var recordedFile by remember { mutableStateOf<File?>(null) }
    var voiceName by remember { mutableStateOf("") }
    var selectedAccent by remember { mutableStateOf("عربي فصيح") }
    var selectedGender by remember { mutableStateOf("رجل") }
    var description by remember { mutableStateOf("") }
    var isImportedFile by remember { mutableStateOf(false) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val file = copyUriToCacheFile(context, selectedUri)
            if (file != null) {
                recordedFile = file
                isImportedFile = true
                Toast.makeText(context, "تم رفع الملف الصوتي بنجاح ✓", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "فشل قراءة الملف الصوتي", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val sampleTexts = listOf(
        "شجرة الحكمة أصل النقاء، واللسان العربي الموحد ينطق بالبيان والجمال في كل مكان.",
        "أهلاً وسهلاً بكم، يسعدني تسجيل عينة صوتية جديدة لاستنساخ نبرتي الصوتية بالذكاء الاصطناعي.",
        "تعد اللغة العربية من أكثر اللغات غنى بالفصاحة، وتعبر النبرة المعبّرة عن مشاعر المتحدث بدقة."
    )
    var selectedPromptIndex by remember { mutableStateOf(0) }

    val accents = listOf("عربي فصيح", "خليجي", "مصري", "شامي", "عراقي", "مغربي")
    val genders = listOf("رجل", "امرأة", "طفل")

    LaunchedEffect(cloningState) {
        if (cloningState is CloningState.Success) {
            viewModel.resetCloningState()
            onCloneSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("استوديو استنساخ الصوت", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Info Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "طرق استنساخ النبرة الصوتية",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "سجّل صوتك مباشرة من الميكروفون، أو ارفع ملفاً صوتياً جاهزاً بملف (MP3/WAV/M4A) لاستنساخه.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sample Prompt Text Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "النص الموصى بقراءته عند التسجيل:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = {
                            selectedPromptIndex = (selectedPromptIndex + 1) % sampleTexts.size
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "تغيير النص", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = sampleTexts[selectedPromptIndex],
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Right,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Audio Waveform & Recording Controls
            AudioWaveformVisualizer(
                isRecording = isRecording,
                isPlaying = isPlaying,
                amplitude = amplitude,
                barCount = 35,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Big Record Button & Upload File Option Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Mic Button
                Surface(
                    shape = CircleShape,
                    color = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(76.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isRecording) {
                                recordedFile = viewModel.stopRecording()
                                isImportedFile = false
                            } else {
                                recordedFile = null
                                isImportedFile = false
                                viewModel.startRecording()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isRecording) "إيقاف" else "تسجيل",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                // File Upload Button
                OutlinedButton(
                    onClick = {
                        audioPickerLauncher.launch("audio/*")
                    },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("رفع ملف صوتي", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isRecording) "جاري التسجيل... اضغط لإيقاف العينة"
                else if (recordedFile != null && isImportedFile) "تم اختيار الملف الصوتي الجاهز بنجاح ✓"
                else if (recordedFile != null) "تم التقاط العينة المباشرة بنجاح ✓"
                else "سجّل مباشرة من الميكروفون أو ارفع ملف صوتي جاهز",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRecording) MaterialTheme.colorScheme.error
                else if (recordedFile != null) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (recordedFile != null && !isRecording) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        recordedFile?.absolutePath?.let { path ->
                            if (isPlaying) viewModel.stopAudio() else viewModel.playAudio(path)
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPlaying) "إيقاف الاستماع" else "استماع للعينة المحددة")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Form Section for saving profile
            AnimatedVisibility(visible = recordedFile != null && !isRecording) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "بيانات النبرة المستنسخة",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = voiceName,
                            onValueChange = { voiceName = it },
                            label = { Text("اسم النبرة / صاحب الصوت") },
                            placeholder = { Text("مثال: بصمة صوتي - أحمد") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("اختر اللكنة:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            accents.take(4).forEach { accent ->
                                FilterChip(
                                    selected = accent == selectedAccent,
                                    onClick = { selectedAccent = accent },
                                    label = { Text(accent, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("نوع الصوت:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            genders.forEach { gender ->
                                FilterChip(
                                    selected = gender == selectedGender,
                                    onClick = { selectedGender = gender },
                                    label = { Text(gender, fontSize = 12.sp) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("وصف النبرة (اختياري)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                recordedFile?.let { file ->
                                    viewModel.cloneVoice(
                                        recordedFile = file,
                                        name = voiceName,
                                        accent = selectedAccent,
                                        gender = selectedGender,
                                        description = description
                                    )
                                }
                            },
                            enabled = cloningState !is CloningState.Analyzing,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (cloningState is CloningState.Analyzing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جاري استنساخ وتحليل الصوت...")
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("استنساخ وحفظ النبرة في المكتبة", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private fun copyUriToCacheFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val cacheDir = File(context.cacheDir, "audio_imports").apply { if (!exists()) mkdirs() }
        val destFile = File(cacheDir, "imported_${System.currentTimeMillis()}.mp4")
        destFile.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        destFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
