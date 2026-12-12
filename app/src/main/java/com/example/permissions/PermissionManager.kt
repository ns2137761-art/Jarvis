package com.example.permissions

import android.Manifest
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat

data class RuntimePermissionItem(
    val id: String,
    val permission: String,
    val title: String,
    val rationale: String,
    val tanglishHint: String,
    val isEssential: Boolean = false
)

enum class SpecialAccessType(
    val title: String,
    val rationale: String,
    val tanglishHint: String
) {
    OVERLAY(
        title = "Display Over Other Apps",
        rationale = "Allows a floating assistant orb and subtitles above other apps.",
        tanglishHint = "Vera app use pannumbodhu floating bubble kaata idhu venum."
    ),
    ACCESSIBILITY(
        title = "Accessibility Service",
        rationale = "Lets your assistant read screen text and perform Back/Home/Recents by voice.",
        tanglishHint = "Screen la enna iruku nu padikka & voice navigation ku."
    ),
    NOTIFICATION_LISTENER(
        title = "Notification Access",
        rationale = "Read incoming messages and notifications aloud on voice command.",
        tanglishHint = "Vara notifications & messages ah voice la padikka idhu venum."
    ),
    WRITE_SETTINGS(
        title = "Modify System Settings",
        rationale = "Adjust screen brightness, timeout, and system toggles by voice.",
        tanglishHint = "Brightness, screen settings ah voice la control panna."
    ),
    DND_ACCESS(
        title = "Do Not Disturb Access",
        rationale = "Toggle silent and Do Not Disturb mode for focus or sleep routines.",
        tanglishHint = "Good night / silent mode voice la podradhuku."
    ),
    USAGE_ACCESS(
        title = "Usage Access",
        rationale = "Generate screen time and app usage summaries when you ask.",
        tanglishHint = "Screen time & app usage report solla idhu help pannum."
    ),
    EXACT_ALARM(
        title = "Alarms & Reminders",
        rationale = "Schedule exact alarms and timed reminders reliably.",
        tanglishHint = "Exact time la alarm & reminder trigger aaga."
    ),
    BATTERY_OPTIMIZATION(
        title = "Battery Unrestricted",
        rationale = "Keeps the hands-free voice listener reliable in the background.",
        tanglishHint = "Background la assistant stop aagama irukka battery exemption."
    ),
    DEFAULT_ASSISTANT(
        title = "Default Digital Assistant",
        rationale = "Launch Jarvis when holding the power or home gesture.",
        tanglishHint = "Home/Power button hold panna Jarvis open aaga."
    )
}

data class PermissionSummary(
    val runtimeGranted: Int,
    val runtimeTotal: Int,
    val specialGranted: Int,
    val specialTotal: Int
)

object PermissionManager {

    fun getRuntimePermissions(): List<RuntimePermissionItem> {
        val items = mutableListOf(
            RuntimePermissionItem(
                id = "mic",
                permission = Manifest.permission.RECORD_AUDIO,
                title = "Microphone (Voice Input)",
                rationale = "Listen to your voice commands in Tamil, English, and Tanglish.",
                tanglishHint = "Neenga pesuradha ketka microphone permission mukkiyam.",
                isEssential = true
            ),
            RuntimePermissionItem(
                id = "contacts_read",
                permission = Manifest.permission.READ_CONTACTS,
                title = "Read Contacts",
                rationale = "Resolve names like 'Call Amma' to their real phone number.",
                tanglishHint = "'Amma ku call pannu' sonna number kandupudikka."
            ),
            RuntimePermissionItem(
                id = "contacts_write",
                permission = Manifest.permission.WRITE_CONTACTS,
                title = "Save Contacts",
                rationale = "Save new contacts by voice when you ask.",
                tanglishHint = "Voice la pudhu contact save panna."
            ),
            RuntimePermissionItem(
                id = "call",
                permission = Manifest.permission.CALL_PHONE,
                title = "Direct Phone Calls",
                rationale = "Place phone calls directly after your confirmation.",
                tanglishHint = "Direct ah phone call podradhuku."
            ),
            RuntimePermissionItem(
                id = "phone_state",
                permission = Manifest.permission.READ_PHONE_STATE,
                title = "Phone Call State",
                rationale = "Detect incoming calls so Jarvis can announce or handle them.",
                tanglishHint = "Incoming call therinjukka & handle panna."
            ),
            RuntimePermissionItem(
                id = "sms",
                permission = Manifest.permission.SEND_SMS,
                title = "Send SMS Messages",
                rationale = "Send SMS messages or emergency alerts after confirmation.",
                tanglishHint = "SMS anuppa & emergency alert ku use aagum."
            ),
            RuntimePermissionItem(
                id = "camera",
                permission = Manifest.permission.CAMERA,
                title = "Camera & Torch",
                rationale = "Control the flashlight and power camera vision analysis.",
                tanglishHint = "Flashlight on/off & camera vision ku."
            ),
            RuntimePermissionItem(
                id = "location",
                permission = Manifest.permission.ACCESS_FINE_LOCATION,
                title = "Location (Navigation & Weather)",
                rationale = "Answer 'Where am I?', weather queries, and Maps directions.",
                tanglishHint = "Weather, navigation & emergency location ku."
            ),
            RuntimePermissionItem(
                id = "calendar_read",
                permission = Manifest.permission.READ_CALENDAR,
                title = "Read Calendar",
                rationale = "Read upcoming meetings and daily briefings.",
                tanglishHint = "Innaiku schedule & meetings solla."
            ),
            RuntimePermissionItem(
                id = "calendar_write",
                permission = Manifest.permission.WRITE_CALENDAR,
                title = "Create Calendar Events",
                rationale = "Schedule new reminders and events by voice.",
                tanglishHint = "Voice la pudhu meeting / reminder add panna."
            ),
            RuntimePermissionItem(
                id = "body_sensors",
                permission = Manifest.permission.BODY_SENSORS,
                title = "Body Sensors",
                rationale = "Read supported on-device wellness sensor metrics.",
                tanglishHint = "Health / sensor status ketka."
            )
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            items.add(
                RuntimePermissionItem(
                    id = "answer_calls",
                    permission = Manifest.permission.ANSWER_PHONE_CALLS,
                    title = "Answer Phone Calls",
                    rationale = "Answer incoming calls hands-free by voice command.",
                    tanglishHint = "Hands-free ah call attend panna."
                )
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            items.add(
                RuntimePermissionItem(
                    id = "activity_recognition",
                    permission = Manifest.permission.ACTIVITY_RECOGNITION,
                    title = "Physical Activity & Steps",
                    rationale = "Track steps and walking/driving state for smart routines.",
                    tanglishHint = "Steps & driving mode auto detect panna."
                )
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            items.add(
                1,
                RuntimePermissionItem(
                    id = "notifications",
                    permission = Manifest.permission.POST_NOTIFICATIONS,
                    title = "Notifications (Kill Switch)",
                    rationale = "Show the always-accessible Stop/Kill Switch bar while listening.",
                    tanglishHint = "Foreground voice notification & instant Stop button ku.",
                    isEssential = true
                )
            )
            items.add(
                RuntimePermissionItem(
                    id = "nearby_wifi",
                    permission = Manifest.permission.NEARBY_WIFI_DEVICES,
                    title = "Nearby Wi-Fi Devices",
                    rationale = "Connect to local companion PCs and ESP32/IoT devices.",
                    tanglishHint = "Laptop link & ESP32 IoT devices connect panna."
                )
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            items.add(
                RuntimePermissionItem(
                    id = "bluetooth_connect",
                    permission = Manifest.permission.BLUETOOTH_CONNECT,
                    title = "Bluetooth Connect",
                    rationale = "Connect to headsets and car audio for hands-free voice replies.",
                    tanglishHint = "Bluetooth headset / car audio connection ku."
                )
            )
            items.add(
                RuntimePermissionItem(
                    id = "bluetooth_scan",
                    permission = Manifest.permission.BLUETOOTH_SCAN,
                    title = "Bluetooth Scan",
                    rationale = "Discover nearby Bluetooth accessories and companion devices.",
                    tanglishHint = "Nearby Bluetooth devices scan panna."
                )
            )
        }
        return items
    }

    fun isRuntimeGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun isSpecialAccessGranted(context: Context, type: SpecialAccessType): Boolean {
        return try {
            when (type) {
                SpecialAccessType.OVERLAY -> Settings.canDrawOverlays(context)
                SpecialAccessType.WRITE_SETTINGS -> Settings.System.canWrite(context)
                SpecialAccessType.DND_ACCESS -> {
                    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.isNotificationPolicyAccessGranted == true
                }
                SpecialAccessType.USAGE_ACCESS -> {
                    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
                    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        appOps?.unsafeCheckOpNoThrow(
                            AppOpsManager.OPSTR_GET_USAGE_STATS,
                            Process.myUid(),
                            context.packageName
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        appOps?.checkOpNoThrow(
                            AppOpsManager.OPSTR_GET_USAGE_STATS,
                            Process.myUid(),
                            context.packageName
                        )
                    }
                    mode == AppOpsManager.MODE_ALLOWED
                }
                SpecialAccessType.EXACT_ALARM -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                        am?.canScheduleExactAlarms() == true
                    } else true
                }
                SpecialAccessType.BATTERY_OPTIMIZATION -> {
                    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                    pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                }
                SpecialAccessType.ACCESSIBILITY -> {
                    val enabled = Settings.Secure.getString(
                        context.contentResolver,
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                    ).orEmpty()
                    enabled.contains(context.packageName, ignoreCase = true)
                }
                SpecialAccessType.NOTIFICATION_LISTENER -> {
                    val enabled = Settings.Secure.getString(
                        context.contentResolver,
                        "enabled_notification_listeners"
                    ).orEmpty()
                    enabled.contains(context.packageName, ignoreCase = true)
                }
                SpecialAccessType.DEFAULT_ASSISTANT -> {
                    val assistant = Settings.Secure.getString(
                        context.contentResolver,
                        "assistant"
                    ).orEmpty()
                    assistant.contains(context.packageName, ignoreCase = true)
                }
            }
        } catch (_: Exception) {
            false
        }
    }

    fun createSpecialAccessIntent(context: Context, type: SpecialAccessType): Intent {
        val pkgUri = Uri.parse("package:${context.packageName}")
        val intent = when (type) {
            SpecialAccessType.OVERLAY -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkgUri)
            SpecialAccessType.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            SpecialAccessType.NOTIFICATION_LISTENER -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            SpecialAccessType.WRITE_SETTINGS -> Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, pkgUri)
            SpecialAccessType.DND_ACCESS -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            SpecialAccessType.USAGE_ACCESS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            SpecialAccessType.EXACT_ALARM -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkgUri)
                } else {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)
                }
            }
            SpecialAccessType.BATTERY_OPTIMIZATION -> Intent(
                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                pkgUri
            )
            SpecialAccessType.DEFAULT_ASSISTANT -> Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
        }
        return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun getSummary(context: Context): PermissionSummary {
        val runtime = getRuntimePermissions()
        val runtimeGranted = runtime.count { isRuntimeGranted(context, it.permission) }
        val special = SpecialAccessType.entries
        val specialGranted = special.count { isSpecialAccessGranted(context, it) }
        return PermissionSummary(
            runtimeGranted = runtimeGranted,
            runtimeTotal = runtime.size,
            specialGranted = specialGranted,
            specialTotal = special.size
        )
    }
}
