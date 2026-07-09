package com.example

import android.app.Application
import android.content.Context
import android.location.Location
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Enum for the app screen routes
enum class AppScreen {
    Calculator,
    ParentDashboard,
    ScreenTime,
    LocationTracker,
    UsageReports,
    MediaGallery,
    TelegramConfig,
    CameraReview,
    ScreenMirroring
}

// Data class representing a blocked application
data class ChildApp(
    val id: String,
    val name: String,
    val packageName: String,
    val category: String,
    val isBlocked: Boolean,
    val minutesUsed: Int,
    val iconName: String
)

// Data class for local gallery images
data class GalleryItem(
    val id: String,
    val title: String,
    val uri: Uri?,
    val dateString: String,
    val size: String,
    val category: String,
    val mockUrl: String = ""
)

// Data class for activities logs
data class ActivityLog(
    val id: String,
    val timestamp: String,
    val title: String,
    val description: String,
    val type: String // "info", "warning", "success"
)

// State for Calculator
data class CalculatorState(
    val displayText: String = "0",
    val formulaText: String = "",
    val activePasscode: String = "2026"
)

// State for Parental Control Panel
data class ParentalState(
    val currentScreen: AppScreen = AppScreen.Calculator,
    val isParentLocked: Boolean = true,
    val totalScreenLimitMinutes: Int = 120,
    val screenTimeUsedMinutes: Int = 45,
    val globalStatus: String = "Active Monitoring", // "Active Monitoring", "Bedtime", "Locked"
    val childApps: List<ChildApp> = emptyList(),
    val activityLogs: List<ActivityLog> = emptyList(),
    
    // Location state
    val childLatitude: Double = 37.7749,
    val childLongitude: Double = -122.4194,
    val addressText: String = "Market St, San Francisco, CA",
    val geofenceRadiusMeters: Double = 150.0,
    val isWithinGeofence: Boolean = true,
    val activeGeofenceName: String = "School Zone",
    
    // Telegram Bot state
    val telegramToken: String = "",
    val telegramChatId: String = "",
    val telegramEnabled: Boolean = false,
    val isTelegramTesting: Boolean = false,
    val telegramStatusMessage: String = "",
    
    // Gallery state
    val galleryItems: List<GalleryItem> = emptyList(),
    val isReadingRealGallery: Boolean = false,
    
    // Screen sharing simulator state
    val isScreenMirroringActive: Boolean = false,
    val mirrorAppName: String = "Google Classroom",
    val mirrorFps: Int = 30,
    val mirrorLatencyMs: Int = 45
)

class ParentalViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("ParentalPrefs", Context.MODE_PRIVATE)
    private val httpClient = OkHttpClient()

    private val _calculatorState = MutableStateFlow(CalculatorState())
    val calculatorState: StateFlow<CalculatorState> = _calculatorState.asStateFlow()

    private val _parentalState = MutableStateFlow(ParentalState())
    val parentalState: StateFlow<ParentalState> = _parentalState.asStateFlow()

    private var operand1: Double? = null
    private var pendingOperator: String? = null
    private var isEnteringNewNumber: Boolean = true

    init {
        loadSettings()
        initializeDefaultData()
    }

    private fun loadSettings() {
        val passcode = sharedPrefs.getString("passcode", "2026") ?: "2026"
        val limit = sharedPrefs.getInt("screen_limit", 120)
        val token = sharedPrefs.getString("telegram_token", "") ?: ""
        val chatId = sharedPrefs.getString("telegram_chat_id", "") ?: ""
        val tgEnabled = sharedPrefs.getBoolean("telegram_enabled", false)

        _calculatorState.update { it.copy(activePasscode = passcode) }
        _parentalState.update {
            it.copy(
                totalScreenLimitMinutes = limit,
                telegramToken = token,
                telegramChatId = chatId,
                telegramEnabled = tgEnabled
            )
        }
    }

    private fun initializeDefaultData() {
        // Initialize child app list
        val apps = listOf(
            ChildApp("1", "YouTube", "com.google.android.youtube", "Entertainment", true, 22, "youtube"),
            ChildApp("2", "TikTok", "com.zhiliaoapp.musically", "Social", true, 18, "tiktok"),
            ChildApp("3", "Roblox", "com.roblox.client", "Gaming", false, 5, "roblox"),
            ChildApp("4", "Google Classroom", "com.google.android.apps.classroom", "Education", false, 35, "school"),
            ChildApp("5", "Duolingo", "com.duolingo", "Education", false, 15, "languages"),
            ChildApp("6", "Instagram", "com.instagram.android", "Social", true, 0, "instagram")
        )

        // Initialize Activity Logs
        val logs = listOf(
            ActivityLog("1", getFormattedTime(0), "App Blocked", "YouTube was blocked due to reaching daily limit.", "warning"),
            ActivityLog("2", getFormattedTime(-5), "Geofence Crossed", "Device exited the safe Home area.", "warning"),
            ActivityLog("3", getFormattedTime(-12), "Location Update", "Device coordinates updated at Market St.", "info"),
            ActivityLog("4", getFormattedTime(-30), "Screen Time Limit", "Daily limit adjusted to 120 minutes.", "success")
        )

        // Initialize Gallery Mock data
        val gallery = listOf(
            GalleryItem("m1", "Drawing class project", null, "Today, 10:30 AM", "1.2 MB", "Art", "https://images.unsplash.com/photo-1513364776144-60967b0f800f?q=80&w=400"),
            GalleryItem("m2", "Homework Assignment", null, "Yesterday, 4:15 PM", "850 KB", "School", "https://images.unsplash.com/photo-1456513080510-7bf3a84b82f8?q=80&w=400"),
            GalleryItem("m3", "Family Picnic photo", null, "July 5, 2026", "3.4 MB", "Family", "https://images.unsplash.com/photo-1511632765486-a01980e01a18?q=80&w=400"),
            GalleryItem("m4", "Soccer Practice goals", null, "July 3, 2026", "2.1 MB", "Sports", "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=400")
        )

        _parentalState.update {
            it.copy(
                childApps = apps,
                activityLogs = logs,
                galleryItems = gallery
            )
        }
    }

    private fun getFormattedTime(offsetMinutes: Int): String {
        val dateFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val date = Date(System.currentTimeMillis() + (offsetMinutes * 60 * 1000))
        return dateFormat.format(date)
    }

    // --- Calculator Operations ---

    fun onCalculatorButton(button: String) {
        val current = _calculatorState.value.displayText
        val formula = _calculatorState.value.formulaText

        when {
            button in "0123456789" -> {
                if (isEnteringNewNumber || current == "0") {
                    _calculatorState.update { it.copy(displayText = button) }
                    isEnteringNewNumber = false
                } else {
                    _calculatorState.update { it.copy(displayText = current + button) }
                }
            }
            button == "." -> {
                if (isEnteringNewNumber) {
                    _calculatorState.update { it.copy(displayText = "0.") }
                    isEnteringNewNumber = false
                } else if (!current.contains(".")) {
                    _calculatorState.update { it.copy(displayText = current + ".") }
                }
            }
            button == "C" -> {
                operand1 = null
                pendingOperator = null
                isEnteringNewNumber = true
                _calculatorState.update { it.copy(displayText = "0", formulaText = "") }
            }
            button in "+-*/" -> {
                operand1 = current.toDoubleOrNull()
                pendingOperator = button
                isEnteringNewNumber = true
                _calculatorState.update { it.copy(formulaText = "$current $button") }
            }
            button == "=" -> {
                // Secret backdoor passcode trigger
                if (current == _calculatorState.value.activePasscode) {
                    unlockParentMode()
                    return
                }

                val op2 = current.toDoubleOrNull()
                val op1 = operand1
                val op = pendingOperator

                if (op1 != null && op != null && op2 != null) {
                    val result = when (op) {
                        "+" -> op1 + op2
                        "-" -> op1 - op2
                        "*" -> op1 * op2
                        "/" -> if (op2 != 0.0) op1 / op2 else Double.NaN
                        else -> 0.0
                    }

                    val formattedResult = if (result.isNaN()) {
                        "Error"
                    } else if (result % 1.0 == 0.0) {
                        result.toInt().toString()
                    } else {
                        String.format(Locale.US, "%.4f", result).trimEnd('0').trimEnd('.')
                    }

                    _calculatorState.update {
                        it.copy(
                            displayText = formattedResult,
                            formulaText = "$formula $current ="
                        )
                    }
                    operand1 = null
                    pendingOperator = null
                    isEnteringNewNumber = true
                }
            }
        }
    }

    // --- Navigation ---

    fun navigateTo(screen: AppScreen) {
        _parentalState.update { it.copy(currentScreen = screen) }
    }

    fun lockParentMode() {
        _parentalState.update {
            it.copy(
                isParentLocked = true,
                currentScreen = AppScreen.Calculator
            )
        }
        operand1 = null
        pendingOperator = null
        isEnteringNewNumber = true
        _calculatorState.update { it.copy(displayText = "0", formulaText = "") }
    }

    fun unlockParentMode() {
        _parentalState.update {
            it.copy(
                isParentLocked = false,
                currentScreen = AppScreen.ParentDashboard
            )
        }
        logActivity("Security Alert", "Calculator passcode entered. Parent portal unlocked.", "success")
        sendTelegramAlert("🔒 *Parental Security*: Parent Dashboard unlocked successfully via Calculator facade on child device.")
    }

    // --- Parental Controls Management ---

    fun updateScreenTimeLimit(minutes: Int) {
        _parentalState.update { it.copy(totalScreenLimitMinutes = minutes) }
        sharedPrefs.edit().putInt("screen_limit", minutes).apply()
        logActivity("Settings Changed", "Daily screen time limit adjusted to $minutes minutes.", "success")
        sendTelegramAlert("⚙️ *Limit Changed*: Daily screen time limit has been adjusted to $minutes minutes.")
    }

    fun toggleAppBlock(appId: String) {
        _parentalState.update { state ->
            val updatedApps = state.childApps.map { app ->
                if (app.id == appId) {
                    val nextBlockState = !app.isBlocked
                    val blockWord = if (nextBlockState) "Blocked" else "Allowed"
                    logActivity("App Policy Update", "${app.name} is now $blockWord.", if (nextBlockState) "warning" else "success")
                    sendTelegramAlert("📱 *App Control*: App '${app.name}' has been *${blockWord.uppercase()}* on child device.")
                    app.copy(isBlocked = nextBlockState)
                } else {
                    app
                }
            }
            state.copy(childApps = updatedApps)
        }
    }

    fun updateGlobalStatus(status: String) {
        _parentalState.update { it.copy(globalStatus = status) }
        logActivity("Global Mode Override", "Device status locked to: $status.", "warning")
        sendTelegramAlert("⚠️ *Global Mode Override*: Child device status changed to *$status*.")
    }

    fun setPasscode(newCode: String) {
        if (newCode.isNotEmpty() && newCode.length >= 4) {
            _calculatorState.update { it.copy(activePasscode = newCode) }
            sharedPrefs.edit().putString("passcode", newCode).apply()
            logActivity("Security Configuration", "Calculator secret unlock code changed successfully.", "success")
            sendTelegramAlert("🔐 *Security Alert*: Calculator unlock code has been successfully updated.")
        }
    }

    fun logActivity(title: String, description: String, type: String) {
        val newLog = ActivityLog(
            id = System.currentTimeMillis().toString(),
            timestamp = getFormattedTime(0),
            title = title,
            description = description,
            type = type
        )
        _parentalState.update { state ->
            state.copy(activityLogs = listOf(newLog) + state.activityLogs.take(19))
        }
    }

    // --- Location Tracking ---

    fun triggerSimulatedLocationShift() {
        val currentLat = _parentalState.value.childLatitude
        val currentLng = _parentalState.value.childLongitude

        // Slight coordinate shift
        val newLat = currentLat + (Math.random() - 0.5) * 0.005
        val newLng = currentLng + (Math.random() - 0.5) * 0.005

        val distance = FloatArray(1)
        Location.distanceBetween(newLat, newLng, 37.7749, -122.4194, distance)
        val withinGeofence = distance[0] <= _parentalState.value.geofenceRadiusMeters

        val addresses = listOf(
            "845 Market St, San Francisco, CA",
            "Golden Gate Park, San Francisco, CA",
            "Union Square, 333 Post St, San Francisco, CA",
            "Mission District, 16th St, San Francisco, CA",
            "Fisherman's Wharf, Beach St, San Francisco, CA"
        )
        val randomAddress = addresses.random()

        _parentalState.update {
            it.copy(
                childLatitude = newLat,
                childLongitude = newLng,
                addressText = randomAddress,
                isWithinGeofence = withinGeofence
            )
        }

        logActivity("Location Update", "Child device coordinates: $newLat, $newLng ($randomAddress).", "info")

        if (!withinGeofence) {
            logActivity("Geofence Exit", "🚨 Geofence ALERT: Child has left the ${_parentalState.value.activeGeofenceName}!", "warning")
            sendTelegramAlert("🚨 *GEOFENCE ALERT*: Child device exited the safe *${_parentalState.value.activeGeofenceName}*! Current address: $randomAddress (Lat: ${String.format("%.4f", newLat)}, Lng: ${String.format("%.4f", newLng)}).")
        } else {
            sendTelegramAlert("📍 *Location Update*: Child device is safe inside the *${_parentalState.value.activeGeofenceName}* at $randomAddress.")
        }
    }

    fun updateRealLocation(lat: Double, lng: Double, address: String) {
        val distance = FloatArray(1)
        Location.distanceBetween(lat, lng, 37.7749, -122.4194, distance)
        val withinGeofence = distance[0] <= _parentalState.value.geofenceRadiusMeters

        _parentalState.update {
            it.copy(
                childLatitude = lat,
                childLongitude = lng,
                addressText = address,
                isWithinGeofence = withinGeofence
            )
        }
        logActivity("GPS Location Sync", "Synced real device location: $address", "success")
    }

    // --- Gallery Reading ---

    fun loadRealOnDeviceGallery(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _parentalState.update { it.copy(isReadingRealGallery = true) }
            val realItems = mutableListOf<GalleryItem>()

            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_ADDED,
                MediaStore.Images.Media.SIZE
            )

            val query = context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )

            query?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

                var count = 0
                while (cursor.moveToNext() && count < 15) {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn)
                    val dateAdded = cursor.getLong(dateColumn)
                    val sizeBytes = cursor.getLong(sizeColumn)

                    val uri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString())
                    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(dateAdded * 1000))
                    val sizeKb = sizeBytes / 1024
                    val sizeStr = if (sizeKb > 1024) String.format("%.1f MB", sizeKb / 1024.0) else "$sizeKb KB"

                    realItems.add(
                        GalleryItem(
                            id = id.toString(),
                            title = name,
                            uri = uri,
                            dateString = dateStr,
                            size = sizeStr,
                            category = "Local Photo"
                        )
                    )
                    count++
                }
            }

            if (realItems.isNotEmpty()) {
                _parentalState.update {
                    it.copy(
                        galleryItems = realItems,
                        isReadingRealGallery = false
                    )
                }
                logActivity("Gallery Sync", "Successfully indexed ${realItems.size} local child device media items.", "success")
            } else {
                _parentalState.update { it.copy(isReadingRealGallery = false) }
            }
        }
    }

    // --- Screen Sharing Simulator ---

    fun toggleScreenMirroring(active: Boolean) {
        _parentalState.update { it.copy(isScreenMirroringActive = active) }
        val statusText = if (active) "Shared Stream Enabled" else "Shared Stream Closed"
        logActivity("Mirror Stream", "$statusText: Active notification indicator enabled.", "info")
        sendTelegramAlert("🖥️ *Screen Mirroring*: Parent live screen sharing is now *${if (active) "ACTIVE" else "INACTIVE"}* on the child device.")
    }

    // --- Telegram Bot Integration ---

    fun saveTelegramSettings(token: String, chatId: String, enabled: Boolean) {
        _parentalState.update {
            it.copy(
                telegramToken = token,
                telegramChatId = chatId,
                telegramEnabled = enabled
            )
        }
        sharedPrefs.edit()
            .putString("telegram_token", token)
            .putString("telegram_chat_id", chatId)
            .putBoolean("telegram_enabled", enabled)
            .apply()

        logActivity("Alert Channel Configured", "Telegram alerts channel updated. Enabled: $enabled.", "success")
    }

    fun testTelegramConnection() {
        val state = _parentalState.value
        val token = state.telegramToken
        val chatId = state.telegramChatId

        if (token.isEmpty() || chatId.isEmpty()) {
            _parentalState.update {
                it.copy(telegramStatusMessage = "Error: Please fill both Bot Token and Chat ID!")
            }
            return
        }

        _parentalState.update {
            it.copy(
                isTelegramTesting = true,
                telegramStatusMessage = "Testing connection..."
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = "https://api.telegram.org/bot$token/sendMessage"
                val jsonObject = JSONObject()
                jsonObject.put("chat_id", chatId)
                jsonObject.put("text", "🚨 *Parental Control Sync Check*:\nThis Telegram Bot is now successfully linked to the child's Calculator Vault! You will receive live parent alerts here.")
                jsonObject.put("parse_mode", "Markdown")

                val requestBody = jsonObject.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        _parentalState.update {
                            it.copy(
                                isTelegramTesting = false,
                                telegramStatusMessage = "Success! Test message delivered.",
                                telegramEnabled = true
                            )
                        }
                        sharedPrefs.edit().putBoolean("telegram_enabled", true).apply()
                    } else {
                        val bodyText = response.body?.string() ?: ""
                        _parentalState.update {
                            it.copy(
                                isTelegramTesting = false,
                                telegramStatusMessage = "Failed: Server returned error code ${response.code}."
                            )
                        }
                        Log.e("Telegram", "API Error: $bodyText")
                    }
                }
            } catch (e: Exception) {
                _parentalState.update {
                    it.copy(
                        isTelegramTesting = false,
                        telegramStatusMessage = "Error: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    private fun sendTelegramAlert(message: String) {
        val state = _parentalState.value
        if (!state.telegramEnabled || state.telegramToken.isEmpty() || state.telegramChatId.isEmpty()) {
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = "https://api.telegram.org/bot${state.telegramToken}/sendMessage"
                val jsonObject = JSONObject()
                jsonObject.put("chat_id", state.telegramChatId)
                jsonObject.put("text", message)
                jsonObject.put("parse_mode", "Markdown")

                val requestBody = jsonObject.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.e("Telegram", "Failed to dispatch alert message: ${response.code}")
                    }
                }
            } catch (e: Exception) {
                Log.e("Telegram", "Exception dispatching alert message: ${e.localizedMessage}")
            }
        }
    }

    fun uploadCapturedPhotoToTelegram(file: File) {
        val state = _parentalState.value
        if (!state.telegramEnabled || state.telegramToken.isEmpty() || state.telegramChatId.isEmpty()) {
            logActivity("Telegram Upload", "Photo upload skipped (Telegram is not enabled).", "info")
            return
        }

        logActivity("Telegram Upload", "Uploading security snapshot to Telegram bot...", "info")

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = "https://api.telegram.org/bot${state.telegramToken}/sendPhoto"
                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("chat_id", state.telegramChatId)
                    .addFormDataPart("caption", "📸 *Parental Safety Snapshot*:\nTriggered from Calculator Vault Camera test. Taken transparently on-device with child consent.")
                    .addFormDataPart("photo", file.name, file.asRequestBody("image/jpeg".toMediaType()))
                    .build()

                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        logActivity("Telegram Upload", "Camera check photo delivered to Telegram bot successfully.", "success")
                        sendTelegramAlert("✅ *Snapshot Received*: Secure parent photo update delivered successfully.")
                    } else {
                        logActivity("Telegram Upload", "Photo delivery failed (Code: ${response.code}).", "warning")
                    }
                }
            } catch (e: Exception) {
                logActivity("Telegram Upload", "Error: ${e.localizedMessage}", "warning")
            }
        }
    }
}
