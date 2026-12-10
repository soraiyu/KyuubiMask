/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask.strategy

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.rtneg.kyuubimask.BuildConfig
import com.rtneg.kyuubimask.KyuubiMaskApp
import com.rtneg.kyuubimask.NotificationMaskStrategy
import com.rtneg.kyuubimask.R
import com.rtneg.kyuubimask.data.DebugLogRepository
import com.rtneg.kyuubimask.data.PreferencesRepository
import java.util.Objects

/**
 * Abstract base class containing common masking logic.
 *
 * Minimum steps to add support for a new app:
 * 1. Create a class extending this class (e.g., DiscordMaskStrategy)
 * 2. Return the package name in canHandle()
 * 3. Register it in the init block of NotificationMaskStrategyRegistry
 *
 * Override getMaskedText() or buildMaskedNotification() to
 * customize the notification text or the entire masked notification.
 */
abstract class AbstractMaskStrategy : NotificationMaskStrategy {

    // PreferencesRepository is created lazily per strategy instance on first use.
    // Uses applicationContext to avoid leaking the service Context.
    @Volatile
    private var prefsRepository: PreferencesRepository? = null

    private fun getPrefsRepository(context: Context): PreferencesRepository =
        prefsRepository ?: synchronized(this) {
            prefsRepository ?: PreferencesRepository(context.applicationContext).also {
                prefsRepository = it
            }
        }

    /**
     * Returns the masked notification body text.
     * Can be overridden in app-specific subclasses for customization.
     */
    protected open fun getMaskedText(context: Context): String =
        context.getString(R.string.masked_text)

    override fun mask(
        sbn: StatusBarNotification,
        listenerService: NotificationListenerService,
    ): Boolean {
        val context: Context = listenerService
        val packageName = sbn.packageName

        // Retrieve user preferences (sound, vibration, per-app toggle) from the lazily-created repository
        val prefsRepository = getPrefsRepository(context)

        // Check per-app enabled preference — if disabled, leave the original notification untouched
        if (!prefsRepository.isAppEnabled(packageName)) {
            return false
        }

        // Check POST_NOTIFICATIONS permission on Android 13+ BEFORE touching
        // the original notification. Without this permission the masked
        // replacement cannot be posted, so cancelling the original (as this
        // method previously did) made the notification disappear entirely —
        // the user lost the notification instead of just seeing it unmasked.
        // Leave the original untouched until the permission is granted; the
        // settings screen surfaces this state and offers the grant flow.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                if (BuildConfig.DEBUG) {
                    Log.w(TAG, "POST_NOTIFICATIONS permission not granted – leaving original notification untouched")
                    DebugLogRepository.add("SKIP: POST_NOTIFICATIONS not granted")
                }
                return false
            }
        }

        // Group summary notifications (e.g. WhatsApp posts one alongside each
        // message) must not get their own masked notification, or a single
        // message ends up appearing twice (#126). Cancel the original so no
        // content leaks, but don't post a masked replacement — the individual
        // notifications already produce theirs.
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) {
            listenerService.cancelNotification(sbn.key)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Cancelled group summary notification from $packageName (no masked replacement)")
                DebugLogRepository.add("Cancelled summary: $packageName")
            }
            return true
        }

        // Cancel the original notification; the masked replacement is posted below.
        listenerService.cancelNotification(sbn.key)
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Cancelled original notification from $packageName")
            DebugLogRepository.add("Cancelled: $packageName")
        }

        // Get the app name; fall back to a name derived from the package name on failure.
        // getApplicationInfo() can throw NameNotFoundException when, for example, the app is
        // installed in a work profile while the listener service runs in the personal profile
        // (e.g. "com.Slack" installed only in the work profile → NameNotFoundException in the
        // personal-profile PackageManager).  Deriving from the package name produces a readable
        // label in those cases ("com.Slack" → "Slack") instead of the opaque fallback "App".
        val appName = try {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: android.content.pm.PackageManager.NameNotFoundException) {
            appNameFromPackage(packageName)
        }

        // Generate notification ID (unique combination of package name, ID, and tag)
        val notificationId = Objects.hash(packageName, sbn.id, sbn.tag ?: "")

        // Preserve the original contentIntent; fall back to a launch intent if absent
        val contentIntent = sbn.notification.contentIntent
            ?: createLaunchIntent(context, packageName, notificationId)

        // Build and post the masked notification
        val maskedNotification =
            buildMaskedNotification(context, sbn, appName, contentIntent, prefsRepository)
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NotificationMaskStrategy.MASKED_TAG, notificationId, maskedNotification)
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Posted masked notification for $appName ($packageName)")
            DebugLogRepository.add("✅ Masked: $appName ($packageName)")
        }

        return true
    }

    /**
     * Builds the masked notification.
     * Override in a subclass to customize the entire notification.
     */
    protected open fun buildMaskedNotification(
        context: Context,
        sbn: StatusBarNotification,
        appName: String,
        contentIntent: PendingIntent?,
        prefsRepository: PreferencesRepository,
    ): Notification {
        // Apply sound, vibration, and light settings
        var defaults = Notification.DEFAULT_LIGHTS
        if (prefsRepository.notificationSound) defaults = defaults or Notification.DEFAULT_SOUND
        if (prefsRepository.notificationVibrate) defaults = defaults or Notification.DEFAULT_VIBRATE

        return NotificationCompat.Builder(context, KyuubiMaskApp.CHANNEL_ID)
            .setContentTitle(appName)
            .setContentText(getMaskedText(context))
            .setSmallIcon(R.drawable.ic_mask)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setDefaults(defaults)
            .apply {
                contentIntent?.let { setContentIntent(it) }
                // Preserve the original sort key
                sbn.notification.sortKey?.let { setSortKey(it) }
            }
            .build()
    }

    /**
     * Creates a PendingIntent from the app's launcher intent.
     */
    private fun createLaunchIntent(
        context: Context,
        packageName: String,
        notificationId: Int,
    ): PendingIntent? {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return null
        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP,
        )
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(context, notificationId, launchIntent, flags)
    }

    companion object {
        private const val TAG = "KyuubiMask"

        /** Generic package-name segments that do not make for a useful app label. */
        private val SKIP_WORDS = setOf("android", "app", "mobile")

        /**
         * Derives a human-readable app name from a package name.
         *
         * Used as a fallback when [android.content.pm.PackageManager.getApplicationInfo] is
         * unavailable (e.g. the app is installed only in a managed work profile).
         *
         * Algorithm: split on '.', skip generic suffixes ("android", "app", "mobile"),
         * and title-case the last remaining segment.
         *
         * Examples:
         * - "com.Slack"             → "Slack"
         * - "com.discord"           → "Discord"
         * - "jp.naver.line.android" → "Line"
         * - "com.example.app"       → "Example"
         */
        internal fun appNameFromPackage(packageName: String): String {
            return packageName.split('.')
                .lastOrNull { it.isNotEmpty() && it.lowercase(java.util.Locale.ROOT) !in SKIP_WORDS }
                ?.replaceFirstChar { it.titlecase(java.util.Locale.ROOT) }
                ?: packageName
        }
    }
}
