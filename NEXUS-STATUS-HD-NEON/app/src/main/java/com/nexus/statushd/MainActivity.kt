package com.nexus.statushd

import android.content.ClipData
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private val NeonPink = Color(0xFFFF2DAA)
private val CyberPink = Color(0xFFFF4FD8)
private val IceBlue = Color(0xFF75E6FF)
private val DeepNavy = Color(0xFF080B18)
private val Glass = Color(0xCC15172D)
private val Muted = Color(0xFFB9C3D9)
private val AccentBrush = Brush.linearGradient(listOf(NeonPink, CyberPink, IceBlue))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { NexusTheme { NexusApp() } }
    }
}

@Composable
private fun NexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NeonPink,
            secondary = IceBlue,
            tertiary = CyberPink,
            background = DeepNavy,
            surface = Glass,
            onPrimary = Color.White,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

private enum class Page(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    UPLOAD("Upload", Icons.Rounded.CloudUpload),
    SAVER("Saver", Icons.Rounded.FolderOpen),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

private data class MediaInfo(
    val name: String,
    val mime: String,
    val bytes: Long?,
    val width: Int?,
    val height: Int?,
    val duration: Long?,
    val isVideo: Boolean
)

@Composable
private fun NexusApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    val haptics = LocalHapticFeedback.current
    Scaffold(
        containerColor = DeepNavy,
        bottomBar = {
            GlassBottomBar(page = page, onSelect = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                page = it
            })
        }
    ) { insets ->
        AnimatedContent(
            targetState = page,
            modifier = Modifier.fillMaxSize().padding(insets),
            transitionSpec = { (fadeIn(tween(220)) + scaleIn(initialScale = .985f)) togetherWith fadeOut(tween(160)) },
            label = "page-transition"
        ) { current ->
            when (current) {
                Page.HOME -> HomeScreen(
                    onUpload = { page = Page.UPLOAD },
                    onSaver = { page = Page.SAVER },
                    onSettings = { page = Page.SETTINGS }
                )
                Page.UPLOAD -> UploadScreen()
                Page.SAVER -> SaverScreen()
                Page.SETTINGS -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun AnimatedGlow(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "glow")
    val alpha by transition.animateFloat(
        initialValue = .22f, targetValue = .65f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow-alpha"
    )
    Box(
        modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(NeonPink.copy(alpha = alpha), IceBlue.copy(alpha = .10f), Color.Transparent)
                )
            )
    )
}

@Composable
private fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .shadow(16.dp, RoundedCornerShape(25.dp), ambientColor = NeonPink.copy(alpha = .12f))
            .clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xDD22203D), Color(0xCC101A2C))))
            .border(1.dp, Brush.linearGradient(listOf(NeonPink.copy(.65f), IceBlue.copy(.42f), Color.White.copy(.10f))), RoundedCornerShape(25.dp))
            .padding(17.dp),
        content = content
    )
}

@Composable
private fun HomeScreen(onUpload: () -> Unit, onSaver: () -> Unit, onSettings: () -> Unit) {
    Box(Modifier.fillMaxSize().background(DeepNavy)) {
        AnimatedGlow(Modifier.fillMaxWidth().height(330.dp).align(Alignment.TopCenter))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("NEXUS", fontSize = 29.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("STATUS ", color = CyberPink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                            Text("HD", color = IceBlue, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Rounded.Settings, "Settings", tint = IceBlue, modifier = Modifier.size(27.dp))
                    }
                }
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("KEEP IT ORIGINAL.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                            Text("Share your moments in the best quality.", color = Muted, fontSize = 12.sp)
                            Spacer(Modifier.height(15.dp))
                            GradientButton("START SHARING", Icons.Rounded.ArrowForward, onUpload)
                        }
                        Box(Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                            AnimatedGlow(Modifier.fillMaxSize())
                            Icon(Icons.Rounded.HighQuality, null, tint = IceBlue, modifier = Modifier.size(58.dp))
                        }
                    }
                }
            }
            item { Text("YOUR CREATIVE SPACE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureTile("Original uploader", "No app-side re-encode", Icons.Rounded.CloudUpload, NeonPink, Modifier.weight(1f), onUpload)
                    FeatureTile("Accessible media", "Choose your folders", Icons.Rounded.FolderOpen, IceBlue, Modifier.weight(1f), onSaver)
                }
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Verified, null, tint = IceBlue)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("ORIGINAL QUALITY FIRST", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("NEXUS does not resize or re-encode selected media.", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
            item {
                Text("NOTE: WhatsApp may process or compress media after sharing. Final upload quality is controlled by WhatsApp.",
                    color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FeatureTile(
    title: String, subtitle: String, icon: ImageVector, accent: Color,
    modifier: Modifier, onClick: () -> Unit
) {
    GlassPanel(modifier.clickable(onClick = onClick).height(142.dp)) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(29.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, fontSize = 10.sp, color = Muted)
    }
}

@Composable
private fun GradientButton(text: String, icon: ImageVector, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NeonPink, disabledContainerColor = Color.DarkGray),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        Spacer(Modifier.width(8.dp))
        Icon(icon, null, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun GlassBottomBar(page: Page, onSelect: (Page) -> Unit) {
    NavigationBar(
        containerColor = Color(0xF20D1224),
        contentColor = Color.White,
        tonalElevation = 0.dp,
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Brush.horizontalGradient(listOf(NeonPink.copy(.65f), IceBlue.copy(.45f))), RoundedCornerShape(24.dp))
    ) {
        Page.entries.forEach { item ->
            NavigationBarItem(
                selected = page == item,
                onClick = { onSelect(item) },
                icon = { Icon(item.icon, null, modifier = Modifier.size(21.dp)) },
                label = { Text(item.label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = IceBlue,
                    selectedTextColor = CyberPink,
                    indicatorColor = NeonPink.copy(alpha = .20f),
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted
                )
            )
        }
    }
}

@Composable
private fun UploadScreen() {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var info by remember { mutableStateOf<MediaInfo?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { picked ->
        uri = picked
        info = null
        error = null
    }

    LaunchedEffect(uri) {
        val selected = uri ?: return@LaunchedEffect
        loading = true
        val result = withContext(Dispatchers.IO) { runCatching { inspectMedia(context, selected) } }
        result.onSuccess { info = it }.onFailure { error = it.message ?: "Unable to inspect this media." }
        loading = false
    }

    Box(Modifier.fillMaxSize().background(DeepNavy)) {
        AnimatedGlow(Modifier.fillMaxWidth().height(280.dp).align(Alignment.TopCenter))
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("HD UPLOADER", fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Select media. Keep the original file untouched.", color = Muted, fontSize = 12.sp)
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.AddPhotoAlternate, null, tint = CyberPink, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(if (uri == null) "Choose your moment" else "Original media selected", fontWeight = FontWeight.Bold)
                    Text("Photos and videos from Android Photo Picker", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    GradientButton("SELECT PHOTO / VIDEO", Icons.Rounded.Collections) {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    }
                }
            }
            if (loading) item {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = NeonPink)
                Text("Reading media details…", color = Muted, fontSize = 11.sp)
            }
            info?.let { media ->
                item {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (media.isVideo) Icons.Rounded.Videocam else Icons.Rounded.Image, null, tint = IceBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("ORIGINAL FILE DETAILS", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(media.name, color = Muted, fontSize = 11.sp)
                        DetailLine("Type", media.mime)
                        DetailLine("File size", media.bytes?.let(::formatBytes) ?: "Not available")
                        DetailLine("Resolution", if (media.width != null && media.height != null) "${media.width} × ${media.height}" else "Not available")
                        media.duration?.let { DetailLine("Duration", formatDuration(it)) }
                        Spacer(Modifier.height(8.dp))
                        Text("No app-side resize or re-encoding is performed.", color = IceBlue, fontSize = 11.sp)
                    }
                }
            }
            error?.let { message -> item { Text(message, color = Color(0xFFFF9B9B), fontSize = 12.sp) } }
            item {
                GradientButton("SHARE ORIGINAL MEDIA", Icons.Rounded.Send, onClick = {
                    val selected = uri ?: return@GradientButton
                    runCatching {
                        val mime = context.contentResolver.getType(selected) ?: "*/*"
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = mime
                            putExtra(Intent.EXTRA_STREAM, selected)
                            clipData = ClipData.newUri(context.contentResolver, "NEXUS original media", selected)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(send, "Share with WhatsApp"))
                    }.onFailure {
                        Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_LONG).show()
                    }
                }, enabled = uri != null && !loading)
            }
            item {
                GlassPanel(Modifier.fillMaxWidth()) {
                    Text("WHATSAPP STATUS", fontWeight = FontWeight.Bold, color = CyberPink, fontSize = 12.sp)
                    Text("Choose WhatsApp in the share sheet. If WhatsApp opens a chat list, switch to its Updates/Status flow and complete the post there. Android does not provide a supported public API for silently publishing a WhatsApp Status.", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun inspectMedia(context: android.content.Context, uri: Uri): MediaInfo {
    val resolver = context.contentResolver
    var name = "Selected media"
    var size: Long? = null
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val n = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val s = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (n >= 0) name = cursor.getString(n) ?: name
            if (s >= 0 && !cursor.isNull(s)) size = cursor.getLong(s)
        }
    }
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val video = mime.startsWith("video/")
    var width: Int? = null
    var height: Int? = null
    var duration: Long? = null
    if (video) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
            height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } finally { runCatching { retriever.release() } }
    } else if (mime.startsWith("image/")) {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        if (opts.outWidth > 0 && opts.outHeight > 0) {
            width = opts.outWidth
            height = opts.outHeight
        }
    }
    return MediaInfo(name, mime, size, width, height, duration, video)
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    var amount = bytes.toDouble()
    val units = listOf("KB", "MB", "GB", "TB")
    var unit = "KB"
    for (next in units) {
        unit = next
        if (amount < 1024) break
        amount /= 1024
    }
    return String.format(Locale.US, "%.2f %s", amount, unit)
}

private fun formatDuration(ms: Long): String {
    val seconds = ms / 1000
    return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
}

@Composable
private fun SaverScreen() {
    val context = LocalContext.current
    var folderName by remember { mutableStateOf("No folder selected") }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        if (folder != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(folder, flags) }
            folderName = folder.lastPathSegment ?: "Folder access granted"
        }
    }
    Column(Modifier.fillMaxSize().background(DeepNavy).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("STATUS SAVER", fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text("Browse only media and folders you are allowed to access.", color = Muted, fontSize = 12.sp)
        GlassPanel(Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.FolderOpen, null, tint = IceBlue, modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(12.dp))
            Text(folderName, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            GradientButton("CHOOSE ACCESSIBLE FOLDER", Icons.Rounded.Folder) {
                folderPicker.launch(null)
            }
        }
        Text("Android may restrict access to private app folders. NEXUS does not bypass those restrictions.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SettingsScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexus_settings", android.content.Context.MODE_PRIVATE) }
    var haptics by remember { mutableStateOf(prefs.getBoolean("haptics", true)) }
    var showInfo by remember { mutableStateOf(prefs.getBoolean("show_info", true)) }
    var keepOriginal by remember { mutableStateOf(prefs.getBoolean("keep_original", true)) }
    var notifications by remember { mutableStateOf(prefs.getBoolean("notifications", false)) }

    LazyColumn(
        Modifier.fillMaxSize().background(DeepNavy),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text("SETTINGS", fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text("Make NEXUS feel like yours.", color = Muted, fontSize = 12.sp)
        }
        item {
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, null, tint = CyberPink, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("UPLOAD PREFERENCES", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text("Original media handling", color = Muted, fontSize = 11.sp)
                    }
                }
                SettingSwitch("Keep original file", "Never re-encode in NEXUS", keepOriginal) {
                    keepOriginal = it
                    prefs.edit().putBoolean("keep_original", it).apply()
                }
                SettingSwitch("Show media details", "Resolution, duration and file size", showInfo) {
                    showInfo = it
                    prefs.edit().putBoolean("show_info", it).apply()
                }
            }
        }
        item {
            GlassPanel(Modifier.fillMaxWidth()) {
                Text("APP EXPERIENCE", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                SettingSwitch("Haptic feedback", "Small vibration on actions", haptics) {
                    haptics = it
                    prefs.edit().putBoolean("haptics", it).apply()
                }
                SettingSwitch("Notifications", "Optional app notifications", notifications) {
                    notifications = it
                    prefs.edit().putBoolean("notifications", it).apply()
                }
                Text("Theme: Neon Cyber • Liquid Glass", color = IceBlue, fontSize = 11.sp)
            }
        }
        item {
            GlassPanel(Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = IceBlue, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(8.dp))
                Text("NEXUS STATUS HD", fontWeight = FontWeight.Black, fontSize = 17.sp)
                Text("Version 1.1.0", color = Muted, fontSize = 11.sp)
                Text("Original-quality-first media sharing companion.", color = Muted, fontSize = 11.sp)
                Text("WhatsApp controls final status upload and compression.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NeonPink,
                checkedBorderColor = CyberPink
            )
        )
    }
}
