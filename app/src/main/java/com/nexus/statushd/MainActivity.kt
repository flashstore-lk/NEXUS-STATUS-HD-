package com.nexus.statushd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import android.widget.Toast

private val Cyan = Color(0xFF00D9FF)
private val Purple = Color(0xFF9B5CFF)
private val Background = Color(0xFF080D1B)
private val SurfaceDark = Color(0xFF121B30)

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
            primary = Cyan,
            secondary = Purple,
            background = Background,
            surface = SurfaceDark,
            onPrimary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

private enum class Tab(val label: String) {
    HOME("Home"), UPLOAD("Upload"), SAVER("Saver"),
    DOWNLOADS("Downloads"), SETTINGS("Settings")
}

@Composable
private fun NexusApp() {
    var tab by remember { mutableStateOf(Tab.HOME) }
    val haptic = LocalHapticFeedback.current

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF10182B)) {
                val entries = listOf(
                    Tab.HOME to Icons.Rounded.Home,
                    Tab.UPLOAD to Icons.Rounded.CloudUpload,
                    Tab.SAVER to Icons.Rounded.Download,
                    Tab.DOWNLOADS to Icons.Rounded.Folder,
                    Tab.SETTINGS to Icons.Rounded.Settings
                )
                entries.forEach { (item, icon) ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            tab = item
                        },
                        icon = { Icon(icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cyan,
                            selectedTextColor = Cyan,
                            indicatorColor = Color(0xFF19334A),
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray
                        )
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = tab,
            modifier = Modifier.fillMaxSize().padding(padding),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "nexus-screen"
        ) { page ->
            when (page) {
                Tab.HOME -> HomeScreen(
                    onUpload = { tab = Tab.UPLOAD },
                    onSaver = { tab = Tab.SAVER },
                    onDownloads = { tab = Tab.DOWNLOADS }
                )
                Tab.UPLOAD -> UploadScreen()
                Tab.SAVER -> SaverScreen()
                Tab.DOWNLOADS -> SimpleScreen(
                    "My Downloads",
                    "Your saved media will appear here.",
                    Icons.Rounded.Folder
                )
                Tab.SETTINGS -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onUpload: () -> Unit,
    onSaver: () -> Unit,
    onDownloads: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Background)
            .padding(horizontal = 20.dp).padding(top = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("NEXUS", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("STATUS HD", color = Cyan, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            }
            Icon(Icons.Rounded.Settings, "Settings", tint = Cyan, modifier = Modifier.size(27.dp))
        }
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.fillMaxWidth().height(180.dp)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF073B5C), Color(0xFF28205B), Color(0xFF501B66))),
                    RoundedCornerShape(26.dp)
                ).padding(22.dp)
        ) {
            Column(Modifier.align(Alignment.CenterStart)) {
                Text("HD STATUS,", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("ALWAYS BETTER!", color = Cyan, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(12.dp))
                Text("Upload • Save • Enjoy", color = Color.LightGray, fontSize = 13.sp)
            }
            Icon(Icons.Rounded.PlayCircle, null, tint = Cyan,
                modifier = Modifier.align(Alignment.CenterEnd).size(70.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Explore Features", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard("HD Uploader", "Share in high quality", Icons.Rounded.CloudUpload, Cyan,
                Modifier.weight(1f), onUpload)
            FeatureCard("Status Saver", "Browse available status", Icons.Rounded.Download, Purple,
                Modifier.weight(1f), onSaver)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard("Media Editor", "Prepare your media", Icons.Rounded.AutoFixHigh,
                Color(0xFF31D6A5), Modifier.weight(1f), onUpload)
            FeatureCard("My Downloads", "View saved files", Icons.Rounded.Folder,
                Color(0xFFFFA45C), Modifier.weight(1f), onDownloads)
        }
        Spacer(Modifier.height(20.dp))
        Text("Made for smooth sharing.", color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun FeatureCard(
    title: String, subtitle: String, icon: ImageVector, accent: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier.height(132.dp).clickable {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        shape = RoundedCornerShape(22.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, accent.copy(alpha = .45f))
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(28.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = Color.LightGray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun UploadScreen() {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> selectedUri = uri }

    Column(
        Modifier.fillMaxSize().background(Background).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("HD Uploader", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Choose a photo or video from your device.", color = Color.LightGray)
        Surface(color = SurfaceDark, shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, Cyan.copy(alpha = .4f))) {
            Column(Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.PermMedia, null, tint = Cyan, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(10.dp))
                Text(if (selectedUri == null) "No media selected" else "Media selected",
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(14.dp))
                Button(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                }) { Text("Choose Media") }
            }
        }
        Text("Quality preparation", fontWeight = FontWeight.Bold)
        Text("This starter build selects media without re-encoding it. Video quality controls and processing will be added in the next development phase.",
            color = Color.LightGray, fontSize = 13.sp)
        Button(
            enabled = selectedUri != null,
            onClick = {
                val uri = selectedUri ?: return@Button
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = context.contentResolver.getType(uri) ?: "*/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share media"))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Share selected media") }
    }
}

@Composable
private fun SaverScreen() {
    val context = LocalContext.current
    var folderUri by remember { mutableStateOf<Uri?>(null) }
    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            folderUri = uri
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, flags)
            }
        }
    }
    Column(
        Modifier.fillMaxSize().background(Background).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Status Saver", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Select a folder or media location you are authorized to access.",
            color = Color.LightGray)
        Surface(color = SurfaceDark, shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Icon(Icons.Rounded.FolderOpen, null, tint = Cyan, modifier = Modifier.size(42.dp))
                Spacer(Modifier.height(12.dp))
                Text(if (folderUri == null) "No folder selected" else "Folder access granted")
                Spacer(Modifier.height(12.dp))
                Button(onClick = { folderPicker.launch(null) }) {
                    Text("Choose accessible folder")
                }
            }
        }
        Text("Android and WhatsApp may restrict access to some private or hidden folders. This app does not bypass those restrictions.",
            color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun SettingsScreen() {
    var haptics by remember { mutableStateOf(true) }
    var darkTheme by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().background(Background).padding(22.dp)) {
        Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        SettingRow("Dark appearance", darkTheme) { darkTheme = it }
        SettingRow("Haptic feedback", haptics) { haptics = it }
        Spacer(Modifier.height(20.dp))
        Text("NEXUS STATUS HD  •  Version 1.0.0",
            color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun SettingRow(title: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun SimpleScreen(title: String, description: String, icon: ImageVector) {
    Column(
        Modifier.fillMaxSize().background(Background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(20.dp))
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color.LightGray)
    }
}
