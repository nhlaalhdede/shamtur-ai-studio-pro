package com.shamtur.aistudio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.io.File

private val Navy = Color(0xFF03091B)
private val Panel = Color(0xFF091832)
private val Cyan = Color(0xFF00D9FF)
private val Purple = Color(0xFF9B35FF)
private val White = Color(0xFFF3F7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShamturApp() }
    }
}

@Composable
fun ShamturApp() {
    val context = LocalContext.current
    var audioUri by remember { mutableStateOf<Uri?>(null) }
    var audioName by remember { mutableStateOf("لم يتم اختيار ملف صوتي") }
    var duration by remember { mutableStateOf("04:00") }
    var style by remember { mutableStateOf("شرقي شامي") }
    var voice by remember { mutableStateOf("صوت رجالي") }
    var recording by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val recorder = remember { mutableStateOf<MediaRecorder?>(null) }
    val recordingFile = remember { mutableStateOf<File?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            recorder.value?.release()
            recordingFile.value?.delete()
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            audioUri = uri
            audioName = getDisplayName(context, uri)
        }
    }

    fun startRecording() {
        val file = File(context.cacheDir, "shamtur_recording_${System.currentTimeMillis()}.m4a")
        val mediaRecorder = createMediaRecorder(context)
        try {
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mediaRecorder.setOutputFile(file.absolutePath)
            mediaRecorder.prepare()
            mediaRecorder.start()

            recorder.value = mediaRecorder
            recordingFile.value = file
            recording = true
            audioName = "جاري تسجيل الصوت..."
        } catch (e: Exception) {
            mediaRecorder.release()
            file.delete()
            message = "تعذّر بدء التسجيل: ${e.localizedMessage ?: "خطأ غير معروف"}"
        }
    }

    fun stopRecording() {
        val activeRecorder = recorder.value ?: return
        try {
            activeRecorder.stop()
            val file = recordingFile.value
            if (file != null && file.exists()) {
                audioUri = Uri.fromFile(file)
                audioName = "تم تسجيل الصوت بنجاح"
            }
        } catch (e: RuntimeException) {
            recordingFile.value?.delete()
            message = "تعذّر حفظ التسجيل. حاول التسجيل لمدة أطول."
        } finally {
            activeRecorder.release()
            recorder.value = null
            recordingFile.value = null
            recording = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecording()
        else message = "يجب السماح باستخدام الميكروفون للتسجيل"
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                background = Navy,
                surface = Panel,
                primary = Cyan,
                onBackground = White,
                onSurface = White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF07152D), Navy, Color(0xFF10072B))))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("SHAMTUR", color = White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Text("AI STUDIO PRO", color = Purple, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        shape = CircleShape,
                        color = Cyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Cyan.copy(alpha = 0.6f))
                    ) {
                        Text("♫", color = Cyan, fontSize = 25.sp, modifier = Modifier.padding(10.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, Cyan.copy(alpha = 0.75f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.studio_hero),
                        contentDescription = "ميكروفون وموجات صوتية في استوديو موسيقي",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Navy.copy(alpha = 0.08f), Navy.copy(alpha = 0.92f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(18.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("استوديو موسيقي ذكي", color = Cyan, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "حوّل صوتك\nإلى أغنية",
                            color = White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 32.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("اختر ملفك أو سجّل صوتاً للبدء", color = White, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))

                NeonPanel {
                    Text("إدخال الصوت", color = Cyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        audioName,
                        color = White,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(14.dp))
                    NeonButton(
                        text = "اختيار ملف صوتي",
                        color = Cyan,
                        enabled = !recording,
                        onClick = { filePicker.launch(arrayOf("audio/*")) }
                    )
                    Spacer(Modifier.height(10.dp))
                    NeonButton(
                        text = if (recording) "إيقاف التسجيل" else "بدء التسجيل المباشر",
                        color = Purple,
                        onClick = {
                            if (recording) {
                                stopRecording()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) startRecording()
                                else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))
                NeonPanel {
                    Text("مدة الأغنية", color = Cyan, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DurationButton("دقيقة واحدة", duration == "01:00") { duration = "01:00" }
                        DurationButton("أربع دقائق", duration == "04:00") { duration = "04:00" }
                    }
                }

                Spacer(Modifier.height(16.dp))
                NeonPanel {
                    Text("إعدادات الأغنية", color = Cyan, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("النمط الموسيقي", color = White, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    listOf("شرقي شامي", "Pop", "Dance", "رومانسي").forEach { option ->
                        ChoiceButton(option, style == option) { style = option }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("نوع الصوت", color = White, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ChoiceButton("صوت رجالي", voice == "صوت رجالي") { voice = "صوت رجالي" }
                        ChoiceButton("صوت نسائي", voice == "صوت نسائي") { voice = "صوت نسائي" }
                    }
                }

                Spacer(Modifier.height(24.dp))
                NeonButton(
                    text = "حوّلها إلى أغنية",
                    color = Purple,
                    onClick = {
                        message = if (audioUri == null) {
                            "اختر ملفاً صوتياً أو سجّل صوتك أولاً."
                        } else {
                            "لم يبدأ التحويل بعد. يلزم ربط محرك توليد أغاني خارجي لمعالجة الصوت فعلياً."
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "يتطلب التحويل ربط محرك معالجة صوت خارجي",
                    color = White.copy(alpha = 0.68f),
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(12.dp))
            }

            if (message.isNotEmpty()) {
                AlertDialog(
                    onDismissRequest = { message = "" },
                    title = { Text("SHAMTUR", color = Cyan) },
                    text = { Text(message, color = White) },
                    confirmButton = {
                        TextButton(onClick = { message = "" }) {
                            Text("حسناً", color = Cyan)
                        }
                    },
                    containerColor = Panel
                )
            }
        }
    }
}

private fun getDisplayName(context: Context, uri: Uri): String {
    val name = context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
    return name?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "ملف صوتي مختار"
}

private fun createMediaRecorder(context: Context): MediaRecorder =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context)
    else createLegacyMediaRecorder()

@Suppress("DEPRECATION")
private fun createLegacyMediaRecorder(): MediaRecorder = MediaRecorder()

@Composable
private fun NeonPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(18.dp))
            .border(1.dp, Cyan.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun NeonButton(
    text: String,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.22f),
            contentColor = White
        ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DurationButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(130.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Purple else Color(0xFF10213D)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(if (selected) "✓ $text" else text, color = White)
    }
}

@Composable
private fun ChoiceButton(text: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) Purple.copy(alpha = 0.3f) else Color.Transparent,
            contentColor = White
        ),
        border = BorderStroke(1.dp, if (selected) Purple else Cyan.copy(alpha = 0.5f))
    ) {
        Text(text, fontSize = 13.sp)
    }
}
