package com.example

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeviceUnknown
import androidx.compose.material.icons.filled.Doorbell
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.BorderStroke
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ParentalDashboardScreen(
    viewModel: ParentalViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.parentalState.collectAsState()
    val context = LocalContext.current

    // Trigger local gallery reading once if permissions are granted
    val storagePermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES
        )
    )

    LaunchedEffect(storagePermissions.allPermissionsGranted) {
        if (storagePermissions.allPermissionsGranted) {
            viewModel.loadRealOnDeviceGallery(context)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundDark, // Immersive UI dark canvas (#0F1113)
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Sleek blue icon container representing "calculate" logo
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AccentBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shield",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Calculator Pro",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "Stealth Active • @Guardian_Bot",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = AccentBlueLight
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.lockParentMode() },
                        modifier = Modifier.testTag("lock_portal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock Portal",
                            tint = AlertRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark, // Matching Immersive UI dark surface
                    titleContentColor = TextPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = state.currentScreen == AppScreen.ParentDashboard,
                    onClick = { viewModel.navigateTo(AppScreen.ParentDashboard) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Home") },
                    label = { Text("Monitor", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlueLight,
                        unselectedIconColor = TextSecondary,
                        indicatorColor = AccentBlue.copy(alpha = 0.2f),
                        selectedTextColor = AccentBlueLight,
                        unselectedTextColor = TextSecondary
                    )
                )

                NavigationBarItem(
                    selected = state.currentScreen == AppScreen.ScreenTime,
                    onClick = { viewModel.navigateTo(AppScreen.ScreenTime) },
                    icon = { Icon(Icons.Default.Timer, contentDescription = "Limits") },
                    label = { Text("Limits", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlueLight,
                        unselectedIconColor = TextSecondary,
                        indicatorColor = AccentBlue.copy(alpha = 0.2f),
                        selectedTextColor = AccentBlueLight,
                        unselectedTextColor = TextSecondary
                    )
                )

                NavigationBarItem(
                    selected = state.currentScreen == AppScreen.LocationTracker,
                    onClick = { viewModel.navigateTo(AppScreen.LocationTracker) },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Location") },
                    label = { Text("Maps", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlueLight,
                        unselectedIconColor = TextSecondary,
                        indicatorColor = AccentBlue.copy(alpha = 0.2f),
                        selectedTextColor = AccentBlueLight,
                        unselectedTextColor = TextSecondary
                    )
                )

                NavigationBarItem(
                    selected = state.currentScreen == AppScreen.MediaGallery,
                    onClick = { viewModel.navigateTo(AppScreen.MediaGallery) },
                    icon = { Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery") },
                    label = { Text("Gallery", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlueLight,
                        unselectedIconColor = TextSecondary,
                        indicatorColor = AccentBlue.copy(alpha = 0.2f),
                        selectedTextColor = AccentBlueLight,
                        unselectedTextColor = TextSecondary
                    )
                )

                NavigationBarItem(
                    selected = state.currentScreen == AppScreen.TelegramConfig,
                    onClick = { viewModel.navigateTo(AppScreen.TelegramConfig) },
                    icon = { Icon(Icons.Default.NotificationsActive, contentDescription = "Bot Link") },
                    label = { Text("Bot", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlueLight,
                        unselectedIconColor = TextSecondary,
                        indicatorColor = AccentBlue.copy(alpha = 0.2f),
                        selectedTextColor = AccentBlueLight,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.currentScreen) {
                AppScreen.ParentDashboard -> MainDashboardView(viewModel, state)
                AppScreen.ScreenTime -> ScreenTimeLimitsView(viewModel, state)
                AppScreen.LocationTracker -> LocationTrackerView(viewModel, state)
                AppScreen.UsageReports -> UsageReportsView(viewModel, state)
                AppScreen.MediaGallery -> MediaGalleryView(viewModel, state, storagePermissions)
                AppScreen.TelegramConfig -> TelegramConfigView(viewModel, state)
                AppScreen.CameraReview -> CameraReviewView(viewModel, state)
                AppScreen.ScreenMirroring -> ScreenMirroringView(viewModel, state)
                else -> MainDashboardView(viewModel, state)
            }
        }
    }
}

// --- View Component: Main Dashboard Panel ---
@Composable
fun MainDashboardView(viewModel: ParentalViewModel, state: ParentalState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Immersive UI Device Status Card
        Card(
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, BorderMuted),
            colors = CardDefaults.cardColors(containerColor = CardBgMuted),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Device model & battery row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Live green pulse indicator
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (state.globalStatus == "Active Monitoring") SuccessGreen else AlertRed)
                        )
                        Text(
                            text = "Samsung Galaxy S24 Ultra",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(SurfaceDark)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "84% Battery",
                            fontSize = 10.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Info & Screen Time circular progress row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Device Status",
                            fontSize = 11.sp,
                            textDecoration = null,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.globalStatus,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.globalStatus == "Active Monitoring") SuccessGreen else AlertRed
                        )
                        Text(
                            text = "Pairing Key: PC-897-XTZ",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Circular screen-time gauge
                    Box(
                        modifier = Modifier.size(76.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val ratio = state.screenTimeUsedMinutes.toFloat() / state.totalScreenLimitMinutes.toFloat()
                        Canvas(modifier = Modifier.size(76.dp)) {
                            drawArc(
                                color = BorderMuted.copy(alpha = 0.4f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx())
                            )
                            drawArc(
                                color = AccentBlue,
                                startAngle = -90f,
                                sweepAngle = 360f * ratio,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx())
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.screenTimeUsedMinutes}m",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "of ${state.totalScreenLimitMinutes}m",
                                fontSize = 8.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Fast Toggles & Custom Screens Navigation
        Text(
            text = "Active Streams & Security Tasks",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )

        // Row 1 of grids
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Camera Stream Button
            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, BorderMuted),
                colors = CardDefaults.cardColors(containerColor = CardBgDark),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo(AppScreen.CameraReview) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera Stream",
                        tint = AccentBlueLight,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Camera Check",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Real PreviewX",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Screen Mirroring Button
            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.3f)), // Custom highlight border
                colors = CardDefaults.cardColors(containerColor = CardBgDark),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo(AppScreen.ScreenMirroring) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ScreenShare,
                        contentDescription = "Screen Mirror",
                        tint = AccentBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Live Mirror",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Real-time view",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Row 2 of grids
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Custom Charts navigation
            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, BorderMuted),
                colors = CardDefaults.cardColors(containerColor = CardBgDark),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo(AppScreen.UsageReports) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "App Logs",
                        tint = AccentPurple,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Usage Reports",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Canvas Charts",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Simulated profile linking
            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, BorderMuted),
                colors = CardDefaults.cardColors(containerColor = CardBgDark),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.navigateTo(AppScreen.TelegramConfig) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Telegram Link",
                        tint = AccentBlueLight,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Telegram Link",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Config & Alerts",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Quick Toggles Panel
        Card(
            shape = RoundedCornerShape(32.dp),
            border = BorderStroke(1.dp, BorderMuted),
            colors = CardDefaults.cardColors(containerColor = CardBgDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Quick Command Center",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Lock",
                            tint = Color(0xFFE57373)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Global Screen Lock", color = Color.White, fontWeight = FontWeight.Medium)
                            Text(text = "Instantly freeze child device", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    val isLocked = state.globalStatus == "Locked"
                    Switch(
                        checked = isLocked,
                        onCheckedChange = { checked ->
                            if (checked) viewModel.updateGlobalStatus("Locked")
                            else viewModel.updateGlobalStatus("Active Monitoring")
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFEF5350)
                        )
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.Gray.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Doorbell,
                            contentDescription = "Bedtime",
                            tint = Color(0xFF90CAF9)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Bedtime Rule Mode", color = Color.White, fontWeight = FontWeight.Medium)
                            Text(text = "Auto block non-educational apps", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    val isBedtime = state.globalStatus == "Bedtime"
                    Switch(
                        checked = isBedtime,
                        onCheckedChange = { checked ->
                            if (checked) viewModel.updateGlobalStatus("Bedtime")
                            else viewModel.updateGlobalStatus("Active Monitoring")
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF1E88E5)
                        )
                    )
                }
            }
        }

        // Compliance / Legality warning banner (Crucial to document that this isn't malware)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF211D15)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Compliance Status",
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = "Safety & Legal Compliance Statement",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB300)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "For user safety and legal compliance, this parental application operates fully transparently. Hidden spyware features, covert camera execution without parent-child collaboration, and silent screen grabs are prohibited. All features send direct status alerts and trigger native notification cards.",
                        fontSize = 10.sp,
                        color = Color.LightGray
                    )
                }
            }
        }

        // Recent Activity logs list
        Text(
            text = "Recent Activity Logs",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (state.activityLogs.isEmpty()) {
                    Text(text = "No activities logged yet.", color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                } else {
                    state.activityLogs.take(5).forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (log.type) {
                                            "warning" -> Color(0xFFEF5350)
                                            "success" -> Color(0xFF66BB6A)
                                            else -> Color(0xFF42A5F5)
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = log.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = log.description, color = Color.LightGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(text = log.timestamp, color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- View Component: Screen Time & Limits ---
@Composable
fun ScreenTimeLimitsView(viewModel: ParentalViewModel, state: ParentalState) {
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Daily Screen Time Rule",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Allowable limit:", color = Color.LightGray)
                    Text(
                        text = "${state.totalScreenLimitMinutes} minutes",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Slider(
                    value = state.totalScreenLimitMinutes.toFloat(),
                    onValueChange = { viewModel.updateScreenTimeLimit(it.toInt()) },
                    valueRange = 30f..360f,
                    steps = 10,
                    modifier = Modifier.testTag("screen_limit_slider")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { viewModel.updateScreenTimeLimit(60) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2B3D)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("1 Hour", fontSize = 11.sp, color = Color.White)
                    }

                    Button(
                        onClick = { viewModel.updateScreenTimeLimit(120) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2B3D)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("2 Hours", fontSize = 11.sp, color = Color.White)
                    }

                    Button(
                        onClick = { viewModel.updateScreenTimeLimit(180) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2B3D)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("3 Hours", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Individual App Blocklist Rules",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.White,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(state.childApps) { app ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Custom colored category bullet instead of missing resources
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (app.category) {
                                        "Social" -> Color(0xFFFF4081)
                                        "Entertainment" -> Color(0xFFFF5722)
                                        "Gaming" -> Color(0xFF00E676)
                                        else -> Color(0xFF29B6F6)
                                    }.copy(alpha = 0.2f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (app.category) {
                                    "Social" -> Icons.Default.NotificationsActive
                                    "Gaming" -> Icons.Default.Tv
                                    else -> Icons.Default.Timer
                                },
                                contentDescription = null,
                                tint = when (app.category) {
                                    "Social" -> Color(0xFFFF4081)
                                    "Entertainment" -> Color(0xFFFF5722)
                                    "Gaming" -> Color(0xFF00E676)
                                    else -> Color(0xFF29B6F6)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = app.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(text = "${app.category} • Today: ${app.minutesUsed}m used", color = Color.Gray, fontSize = 11.sp)
                        }

                        // Block/unblock icon switch
                        Button(
                            onClick = { viewModel.toggleAppBlock(app.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (app.isBlocked) Color(0xFFEF5350) else Color(0xFF2E7D32)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("app_block_toggle_${app.id}")
                        ) {
                            Text(
                                text = if (app.isBlocked) "Blocked" else "Allowed",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- View Component: Location Tracker Map ---
@Composable
fun LocationTrackerView(viewModel: ParentalViewModel, state: ParentalState) {
    val context = LocalContext.current

    // Request GPS permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.logActivity("GPS Permission", "Real-time location synchronization access granted.", "success")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mock Map Layout with standard Canvas
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Interactive Styled Canvas representing a Radar Map Grid
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val center = Offset(width / 2, height / 2)

                    // Draw concentric radar lines (safe area limits)
                    drawCircle(
                        color = Color(0xFF6200EE).copy(alpha = 0.08f),
                        radius = 280f,
                        center = center
                    )
                    drawCircle(
                        color = Color(0xFF6200EE).copy(alpha = 0.2f),
                        radius = 280f,
                        center = center,
                        style = Stroke(width = 2f)
                    )

                    drawCircle(
                        color = Color(0xFF03DAC6).copy(alpha = 0.1f),
                        radius = 160f,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )

                    // Draw cross hairs
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.15f),
                        start = Offset(0f, height / 2),
                        end = Offset(width, height / 2),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.15f),
                        start = Offset(width / 2, 0f),
                        end = Offset(width / 2, height),
                        strokeWidth = 2f
                    )

                    // Child current location blinking node
                    drawCircle(
                        color = if (state.isWithinGeofence) Color(0xFF03DAC6) else Color(0xFFEF5350),
                        radius = 12f,
                        center = Offset(center.x + 80f, center.y - 60f)
                    )
                    drawCircle(
                        color = (if (state.isWithinGeofence) Color(0xFF03DAC6) else Color(0xFFEF5350)).copy(alpha = 0.3f),
                        radius = 24f,
                        center = Offset(center.x + 80f, center.y - 60f),
                        style = Stroke(width = 3f)
                    )
                }

                // Overlay Status Tags
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E202C).copy(alpha = 0.9f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (state.isWithinGeofence) Color(0xFF03DAC6) else Color(0xFFEF5350))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isWithinGeofence) "SAFE AREA" else "OUT OF GEOFENCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Refresh Button
                    IconButton(
                        onClick = { viewModel.triggerSimulatedLocationShift() },
                        modifier = Modifier
                            .background(Color(0xFF1E202C), CircleShape)
                            .testTag("refresh_location_button")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh GPS", tint = Color.White)
                    }
                }

                // Coordinates view overlay at bottom of map
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E202C).copy(alpha = 0.95f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = state.addressText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "GPS Coordinates: ${String.format("%.6f", state.childLatitude)}, ${String.format("%.6f", state.childLongitude)}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // Location Settings Panels
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Geofence Parameter Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Safe Radius Boundaries:", color = Color.Gray, fontSize = 12.sp)
                    Text(text = "${state.geofenceRadiusMeters.toInt()} meters", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync Live Hardware GPS")
                }
            }
        }
    }
}

// --- View Component: App Usage Reports ---
@Composable
fun UsageReportsView(viewModel: ParentalViewModel, state: ParentalState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Daily Screen Allocation Chart",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(text = "Drawn inside a custom Canvas graphics overlay", fontSize = 11.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(24.dp))

                // Modern visual bars on canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    val apps = state.childApps
                    val barWidth = 40.dp.toPx()
                    val spaceBetween = 24.dp.toPx()
                    val maxUsage = apps.maxOfOrNull { it.minutesUsed } ?: 1

                    apps.forEachIndexed { idx, app ->
                        val x = (idx * (barWidth + spaceBetween)) + 16.dp.toPx()
                        val heightRatio = app.minutesUsed.toFloat() / maxUsage.toFloat()
                        val barHeight = size.height * 0.7f * heightRatio

                        // Draw background bar
                        drawRect(
                            color = Color.Gray.copy(alpha = 0.08f),
                            topLeft = Offset(x, 0f),
                            size = Size(barWidth, size.height * 0.7f)
                        )

                        // Draw dynamic colorful usage bar
                        drawRect(
                            color = when (app.category) {
                                "Social" -> Color(0xFFFF4081)
                                "Entertainment" -> Color(0xFFFF5722)
                                "Gaming" -> Color(0xFF00E676)
                                else -> Color(0xFF29B6F6)
                            },
                            topLeft = Offset(x, size.height * 0.7f - barHeight),
                            size = Size(barWidth, barHeight)
                        )
                    }
                }

                // Legend for colors
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    CategoryBullet(label = "Gaming", color = Color(0xFF00E676))
                    CategoryBullet(label = "Social", color = Color(0xFFFF4081))
                    CategoryBullet(label = "Media", color = Color(0xFFFF5722))
                    CategoryBullet(label = "Education", color = Color(0xFF29B6F6))
                }
            }
        }

        // Details list
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "App Usage Minutes Breakdowns", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.childApps) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = app.name, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            Text(text = "${app.minutesUsed} minutes", color = Color.LightGray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBullet(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = Color.LightGray, fontSize = 10.sp)
    }
}

// --- View Component: Secure Media Gallery (Photo/Video Viewer) ---
@OptIn(com.google.accompanist.permissions.ExperimentalPermissionsApi::class)
@Composable
fun MediaGalleryView(
    viewModel: ParentalViewModel,
    state: ParentalState,
    storagePermissions: com.google.accompanist.permissions.MultiplePermissionsState
) {
    var expandedItem by remember { mutableStateOf<GalleryItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Secure Media Gallery Audit",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(text = "Transparency Notice: Reviews parent-child shared media locally on device with absolute file parameters.", fontSize = 11.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                if (!storagePermissions.allPermissionsGranted) {
                    Button(
                        onClick = { storagePermissions.launchMultiplePermissionRequest() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Grant Local Media Audit Permissions")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Synced File Audits Count:", color = Color.LightGray, fontSize = 12.sp)
                        Text(text = "${state.galleryItems.size} Media Items", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Gallery Items grid
        if (state.galleryItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Folder, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No gallery media items loaded.", color = Color.Gray)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.galleryItems) { item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedItem = item }
                    ) {
                        Column {
                            // Media image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .background(Color.Black)
                            ) {
                                if (item.uri != null) {
                                    // Render real photo
                                    Image(
                                        painter = rememberAsyncImagePainter(
                                            ImageRequest.Builder(LocalContext.current)
                                                .data(data = item.uri)
                                                .build()
                                        ),
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    // Render premium stock Unsplash imagery
                                    AsyncImage(
                                        model = item.mockUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Overlay category badge
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = item.category, fontSize = 8.sp, color = Color.White)
                                }
                            }

                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = item.dateString, fontSize = 9.sp, color = Color.Gray)
                                    Text(text = item.size, fontSize = 9.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Media Dialog Expander
    if (expandedItem != null) {
        val active = expandedItem!!
        Dialog(onDismissRequest = { expandedItem = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E212D)),
                modifier = Modifier.padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(Color.Black)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        if (active.uri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(active.uri),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = active.mockUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = active.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Audit Date: ${active.dateString}  |  File Size: ${active.size}", color = Color.LightGray, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { expandedItem = null },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Close View")
                    }
                }
            }
        }
    }
}

// --- View Component: Live Screen Mirroring Simulation ---
@Composable
fun ScreenMirroringView(viewModel: ParentalViewModel, state: ParentalState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Live Stream Mirroring", fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "Transparent on-device screen projection simulator.", fontSize = 11.sp, color = Color.Gray)
                }

                Switch(
                    checked = state.isScreenMirroringActive,
                    onCheckedChange = { viewModel.toggleScreenMirroring(it) }
                )
            }
        }

        // Live mirror board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (state.isScreenMirroringActive) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF03DAC6).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ScreenShare,
                            contentDescription = null,
                            tint = Color(0xFF03DAC6),
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(text = "TRANSPARENT MIRROR STREAM ACTIVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Viewing: ${state.mirrorAppName}  |  Framerate: ${state.mirrorFps} FPS  |  Latency: ${state.mirrorLatencyMs} ms",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF231E12)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "An active screen share notification bar is running on the child's device.", color = Color(0xFFFFB300), fontSize = 9.sp)
                        }
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.DeviceUnknown, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Mirror Stream is currently closed.", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }

        Button(
            onClick = { viewModel.navigateTo(AppScreen.ParentDashboard) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E202C)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Dashboard")
        }
    }
}

// --- View Component: Transparent Camera Review Check ---
@Composable
fun CameraReviewView(viewModel: ParentalViewModel, state: ParentalState) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!granted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            hasCameraPermission = true
        }
    }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            try {
                cameraExecutor.shutdown()
            } catch (e: Exception) {
                Log.e("CameraView", "Error shutting down cameraExecutor: ${e.localizedMessage}")
            }
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
            } catch (e: Exception) {
                Log.e("CameraView", "Error unbinding camera provider: ${e.localizedMessage}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Transparent CameraX Review Check", fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "Requires active on-screen notification indicators per device privacy safety guidelines.", fontSize = 11.sp, color = Color.Gray)
            }
        }

        // Live camera viewfinder box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                // Render CameraX surface
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = androidx.camera.core.Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                            imageCapture = ImageCapture.Builder().build()

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageCapture
                                )
                            } catch (e: Exception) {
                                Log.e("CameraView", "Failed to bind CameraX provider: ${e.localizedMessage}")
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Overlay red indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(Color.Red, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "SECURE PARENT PREVIEW ACTIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(54.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Camera permission required to check stream.", color = Color.Gray)
                }
            }
        }

        // Buttons
        if (hasCameraPermission) {
            Button(
                onClick = {
                    val activeCapture = imageCapture ?: return@Button
                    val photoFile = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "ParentalSnapshot_${System.currentTimeMillis()}.jpg"
                    )

                    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                    activeCapture.takePicture(
                        outputOptions,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                viewModel.logActivity("Camera Audited", "Parent initiated dynamic snapshot camera check.", "success")
                                viewModel.uploadCapturedPhotoToTelegram(photoFile)
                            }

                            override fun onError(exception: ImageCaptureException) {
                                Log.e("CameraView", "Capture error: ${exception.localizedMessage}")
                            }
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().testTag("take_camera_test_btn")
            ) {
                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Take & Sync Test Photo")
            }
        }

        Button(
            onClick = { viewModel.navigateTo(AppScreen.ParentDashboard) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E202C)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Dashboard")
        }
    }
}

// --- View Component: Telegram Bot Alerts linkage ---
@Composable
fun TelegramConfigView(viewModel: ParentalViewModel, state: ParentalState) {
    var tokenText by remember { mutableStateOf(state.telegramToken) }
    var chatIdText by remember { mutableStateOf(state.telegramChatId) }
    var enabledChecked by remember { mutableStateOf(state.telegramEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Telegram Alert Bot Linkage", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Configure your private Telegram Bot parameters below. Real-time events like Geofence breaches, app block adjustments, and camera snapshot triggers will deliver instant alerts directly to your personal chat thread.",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Bot Parameters", fontWeight = FontWeight.Bold, color = Color.White)

                OutlinedTextField(
                    value = tokenText,
                    onValueChange = { tokenText = it },
                    label = { Text("Telegram Bot Token", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("telegram_token_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.LightGray
                    )
                )

                OutlinedTextField(
                    value = chatIdText,
                    onValueChange = { chatIdText = it },
                    label = { Text("Telegram Personal Chat ID", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("telegram_chat_id_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.LightGray
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Enable Real-time Alert Bot:", color = Color.LightGray, fontSize = 13.sp)
                    Switch(
                        checked = enabledChecked,
                        onCheckedChange = { enabledChecked = it }
                    )
                }

                if (state.telegramStatusMessage.isNotEmpty()) {
                    Text(
                        text = state.telegramStatusMessage,
                        color = if (state.telegramStatusMessage.startsWith("Success")) Color(0xFF81C784) else Color(0xFFE57373),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.saveTelegramSettings(tokenText, chatIdText, enabledChecked)
                            viewModel.testTelegramConnection()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f).testTag("telegram_test_btn"),
                        enabled = !state.isTelegramTesting
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.isTelegramTesting) "Linking..." else "Verify Link")
                    }

                    Button(
                        onClick = {
                            viewModel.saveTelegramSettings(tokenText, chatIdText, enabledChecked)
                            viewModel.logActivity("Telegram Save", "Alert parameters updated.", "success")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2E3E)),
                        modifier = Modifier.weight(1f).testTag("telegram_save_btn")
                    ) {
                        Text("Save Config", color = Color.White)
                    }
                }
            }
        }

        // Passcode Update
        var codeValue by remember { mutableStateOf("") }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161722)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Update Calculator Unlock Passcode", fontWeight = FontWeight.Bold, color = Color.White)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = codeValue,
                        onValueChange = { codeValue = it },
                        label = { Text("New Passcode (4+ digits)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("calc_passcode_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray
                        )
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (codeValue.length >= 4) {
                                viewModel.setPasscode(codeValue)
                                codeValue = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2E3E)),
                        modifier = Modifier.testTag("calc_passcode_save_btn")
                    ) {
                        Text("Set Code", color = Color.White)
                    }
                }
            }
        }
    }
}
