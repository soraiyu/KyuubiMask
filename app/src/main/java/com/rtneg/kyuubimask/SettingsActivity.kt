/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask

import android.Manifest
import android.app.NotificationManager
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.UserManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import com.rtneg.kyuubimask.data.DebugLogRepository
import com.rtneg.kyuubimask.data.PreferencesRepository
import com.rtneg.kyuubimask.databinding.ActivitySettingsBinding
import com.rtneg.kyuubimask.databinding.ItemPresetAppBinding
import com.google.android.material.switchmaterial.SwitchMaterial

/**
 * SettingsActivity - Main UI for configuring KyuubiMask
 * Minimal UI focused on privacy and simplicity
 * Optimized for low memory usage
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefsRepository: PreferencesRepository

    // Guards the POST_NOTIFICATIONS prompt so onResume asks at most once per session
    private var postNotificationsPrompted = false

    // Debug log polling (DEBUG builds only)
    private val debugHandler = Handler(Looper.getMainLooper())
    private val debugRefreshRunnable = object : Runnable {
        override fun run() {
            refreshDebugLog()
            debugHandler.postDelayed(this, DEBUG_POLL_INTERVAL_MS)
        }
    }

    companion object {
        private const val DEBUG_POLL_INTERVAL_MS = 1000L

        // Distinct from the foreground service notification ID (1001) and from
        // masked notifications, which are posted with a tag.
        private const val TEST_NOTIFICATION_ID = 2002

        /** BCP-47 locale tag (empty = system default) paired with its display string resource. */
        private val LANGUAGE_OPTIONS = listOf(
            "" to R.string.language_system_default,
            "en" to R.string.language_english,
            "ja" to R.string.language_japanese,
            "zh-Hans" to R.string.language_chinese_simplified,
            "zh-Hant" to R.string.language_chinese_traditional,
            "ko" to R.string.language_korean,
        )

        /** AppCompatDelegate MODE_NIGHT_* value paired with its display string resource. */
        private val THEME_OPTIONS = listOf(
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM to R.string.theme_system_default,
            AppCompatDelegate.MODE_NIGHT_NO to R.string.theme_light,
            AppCompatDelegate.MODE_NIGHT_YES to R.string.theme_dark,
        )
    }
    
    // Request notification permission for Android 13+
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, R.string.post_notification_permission_granted, Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, R.string.error_post_notification_denied, Toast.LENGTH_LONG).show()
        }
        updateServiceStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsRepository = (applicationContext as KyuubiMaskApp).prefsRepository

        if (prefsRepository.isFirstLaunch) {
            startActivity(Intent(this, OnboardingActivity::class.java))
        } else {
            // Don't prompt for permissions while onboarding is active
            checkNotificationPermission()
        }

        setupUI()
        updateServiceStatus()
    }
    
    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        // Rebuild preset rows so installs/uninstalls since last visit are reflected.
        setupPresetApps()
        val notificationServiceEnabled = updateServiceStatus()
        // Once onboarding is finished (including right after returning from it),
        // give the POST_NOTIFICATIONS prompt a chance to appear in this session.
        // onCreate deliberately skips it on first launch in favour of onboarding,
        // which otherwise leaves new Android 13+ users with no opportunity to
        // grant it until the app is restarted — and masked notifications cannot
        // be posted without it. Prompt at most once per session; if it is still
        // missing afterwards, the status area keeps a grant button visible.
        if (!prefsRepository.isFirstLaunch && !postNotificationsPrompted &&
            !hasPostNotificationPermission()
        ) {
            postNotificationsPrompted = true
            checkNotificationPermission()
        }
        // If notification listener permission is granted, request a rebind every time
        // the app is opened. This recovers from the stuck state where the service stops
        // working after long running or after a force-stop, without requiring a device
        // restart. It is equivalent to the system-level reconnect that occurs on reboot.
        if (notificationServiceEnabled) {
            try {
                NotificationListenerService.requestRebind(
                    ComponentName(this, NotificationMaskService::class.java)
                )
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) DebugLogRepository.add("requestRebind failed: $e")
                // Release builds: rebind is best-effort; service will reconnect on next opportunity
            }
        }
        if (BuildConfig.DEBUG) {
            refreshDebugLog()
            debugHandler.postDelayed(debugRefreshRunnable, DEBUG_POLL_INTERVAL_MS)
        }
    }

    override fun onPause() {
        super.onPause()
        debugHandler.removeCallbacks(debugRefreshRunnable)
    }
    
    /**
     * Check notification permission for Android 13+
     */
    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission already granted
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Show rationale and request permission
                    Toast.makeText(
                        this,
                        R.string.post_notification_permission_required,
                        Toast.LENGTH_LONG
                    ).show()
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    // Request permission directly
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    /**
     * Check if POST_NOTIFICATIONS permission is granted (Android 13+)
     */
    private fun hasPostNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Permission not required for Android < 13
            true
        }
    }

    private fun setupUI() {
        // Version info
        binding.tvVersion.text = getString(R.string.label_version, BuildConfig.VERSION_NAME)

        // Service enable toggle
        binding.switchEnable.isChecked = prefsRepository.isServiceEnabled
        binding.switchEnable.setOnCheckedChangeListener { _, isChecked ->
            prefsRepository.isServiceEnabled = isChecked
            // Notify the foreground service so it can update its notification.
            val intent = Intent(PreferencesRepository.ACTION_MASK_TOGGLED).apply {
                putExtra(PreferencesRepository.EXTRA_ENABLED, isChecked)
                setPackage(packageName)
            }
            sendBroadcast(intent)
            updateServiceStatus()
        }
        
        // Notification sound toggle
        binding.switchSound.isChecked = prefsRepository.notificationSound
        binding.switchSound.setOnCheckedChangeListener { _, isChecked ->
            prefsRepository.notificationSound = isChecked
        }
        
        // Notification vibrate toggle
        binding.switchVibrate.isChecked = prefsRepository.notificationVibrate
        binding.switchVibrate.setOnCheckedChangeListener { _, isChecked ->
            prefsRepository.notificationVibrate = isChecked
            updateVibePatternVisibility(isChecked)
        }

        // Vibration pattern selection
        setupVibePatternSpinner()

        // Apps to Mask preset toggles (installed or explicitly enabled only)
        setupPresetApps()

        // Open SelectAppsActivity to let the user pick additional apps to mask
        binding.btnAddCustomApps.setOnClickListener {
            startActivity(Intent(this, SelectAppsActivity::class.java))
        }

        // Permission button — route through the same prominent disclosure as
        // the onboarding final page before opening the system settings, so
        // the scope of notification access is explained on this path too.
        binding.btnPermission.setOnClickListener {
            showNotificationAccessDisclosure()
        }

        // Post-notification permission button (visible only while that permission is missing)
        binding.btnPostNotificationPermission.setOnClickListener {
            checkNotificationPermission()
        }

        // Test notification button: shows what a masked notification looks like
        binding.btnTestNotification.setOnClickListener {
            sendTestNotification()
        }

        // Language button
        setupLanguageButton()

        // Theme button
        setupThemeButton()

        // Debug log panel (DEBUG builds only)
        if (BuildConfig.DEBUG) {
            binding.cardDebugLog.visibility = View.VISIBLE
            binding.btnClearLog.setOnClickListener {
                DebugLogRepository.clear()
                refreshDebugLog()
            }
        }

        // Help: reopen onboarding for review (without sending the user to
        // system settings again at the end)
        binding.btnHowToUse.setOnClickListener {
            startActivity(
                Intent(this, OnboardingActivity::class.java)
                    .putExtra(OnboardingActivity.EXTRA_REVIEW_MODE, true)
            )
        }

        // Help: ask Android 13+ to add the Quick Settings tile. On older
        // versions the tile can only be added manually, so hide the button
        // and keep the explanatory text.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            binding.btnAddQsTile.setOnClickListener { requestAddQsTile() }
        } else {
            binding.btnAddQsTile.visibility = View.GONE
        }

        // About screen (license / source / donation / sister app / privacy)
        binding.tvAboutLink.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    /** Refresh the in-app debug log display from the in-memory buffer. */
    private fun refreshDebugLog() {
        val entries = DebugLogRepository.entries()
        binding.tvDebugLog.text = if (entries.isEmpty()) {
            getString(R.string.debug_waiting)
        } else {
            entries.joinToString("\n")
        }
    }

    /**
     * Builds the preset rows from [PresetApps]. A row is shown only when the
     * app is installed (in any profile) or the user has explicitly switched
     * it on, so Settings is not filled with switches for apps the user does
     * not have — while an explicitly enabled preset can always be turned
     * back off even after the app is uninstalled.
     */
    private fun setupPresetApps() {
        val container = binding.presetAppsContainer
        container.removeAllViews()
        for (preset in PresetApps.all) {
            val isInstalled = isPresetInstalled(preset.packageName)
            val isExplicitlyEnabled = prefsRepository.isAppExplicitlyEnabled(preset.packageName)
            if (!PresetApps.shouldShow(isInstalled, isExplicitlyEnabled)) continue

            val row = ItemPresetAppBinding.inflate(layoutInflater, container, false)
            row.tvPresetLabel.setText(preset.labelRes)
            row.switchPreset.id = View.generateViewId()
            row.tvPresetLabel.labelFor = row.switchPreset.id
            row.switchPreset.contentDescription = getString(preset.labelRes)
            setupAppSwitch(row.switchPreset, preset.packageName) { isChecked ->
                // Turning off an uninstalled preset removes its reason to show.
                if (!isInstalled && !isChecked) row.root.visibility = View.GONE
            }
            container.addView(row.root)
        }
    }

    /**
     * Whether [packageName] is installed in the personal profile or any
     * managed/work profile. PackageManager alone cannot see work-profile-only
     * apps from the personal profile, so LauncherApps is consulted per
     * profile as well (the same enumeration SelectAppsActivity uses).
     */
    private fun isPresetInstalled(packageName: String): Boolean {
        try {
            packageManager.getApplicationInfo(packageName, 0)
            return true
        } catch (_: PackageManager.NameNotFoundException) {
            // Not in the personal profile; check other profiles below.
        }
        val launcherApps = getSystemService(LauncherApps::class.java) ?: return false
        val profiles = getSystemService(UserManager::class.java)?.userProfiles ?: return false
        return profiles.any { profile ->
            try {
                launcherApps.getActivityList(packageName, profile).isNotEmpty()
            } catch (_: SecurityException) {
                false
            }
        }
    }

    /**
     * Initialises a per-app masking switch: sets the current saved state and
     * persists any change the user makes.
     */
    private fun setupAppSwitch(
        switch: SwitchMaterial,
        packageName: String,
        onChanged: ((Boolean) -> Unit)? = null,
    ) {
        switch.isChecked = prefsRepository.isAppEnabled(packageName)
        switch.setOnCheckedChangeListener { _, isChecked ->
            prefsRepository.setAppEnabled(packageName, isChecked)
            onChanged?.invoke(isChecked)
        }
    }

    /**
     * Initializes the vibration pattern Spinner.
     * Maps pattern keys to their localised display labels.
     */
    private fun setupVibePatternSpinner() {
        val patternKeys = VibrationPatterns.patterns.keys.toList()
        val patternLabels = patternKeys.map { key ->
            when (key) {
                "short"  -> getString(R.string.label_vibe_pattern_short)
                "double" -> getString(R.string.label_vibe_pattern_double)
                "heart"  -> getString(R.string.label_vibe_pattern_heart)
                "long"   -> getString(R.string.label_vibe_pattern_long)
                else     -> key
            }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, patternLabels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerVibePattern.adapter = adapter

        // Restore the previously saved pattern selection
        val savedKey = prefsRepository.vibrationPattern
        val savedIndex = patternKeys.indexOf(savedKey).coerceAtLeast(0)
        binding.spinnerVibePattern.setSelection(savedIndex)

        binding.spinnerVibePattern.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                prefsRepository.vibrationPattern = patternKeys[position]
            }
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }

        // Test button: immediately vibrate with the currently selected pattern
        binding.btnVibeTest.setOnClickListener {
            val key = patternKeys[binding.spinnerVibePattern.selectedItemPosition]
            val timings = VibrationPatterns.getVibrationTimings(key)
            val vibrated = vibrateWithEffect(timings)
            val messageRes = if (vibrated) R.string.toast_vibe_tested else R.string.toast_vibe_unavailable
            Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
        }

        // Apply initial visibility state
        updateVibePatternVisibility(prefsRepository.notificationVibrate)
    }

    /**
     * Shows or hides the pattern picker based on whether vibration is enabled.
     */
    private fun updateVibePatternVisibility(vibrateEnabled: Boolean) {
        binding.layoutVibePattern.visibility = if (vibrateEnabled) View.VISIBLE else View.GONE
    }

    /**
     * Checks if notification listener permission is granted
     */
    private fun isNotificationServiceEnabled(): Boolean {
        val componentName = ComponentName(this, NotificationMaskService::class.java)
        val enabledListeners = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        )
        return enabledListeners?.contains(componentName.flattenToString()) == true
    }

    /**
     * Updates UI based on service status.
     * @return true if the notification listener permission is currently granted
     */
    private fun updateServiceStatus(): Boolean {
        val hasNotificationListenerPermission = isNotificationServiceEnabled()
        val hasPostNotificationPermission = hasPostNotificationPermission()
        val isEnabled = prefsRepository.isServiceEnabled

        binding.tvStatus.text = when {
            !hasNotificationListenerPermission -> getString(R.string.status_permission_required)
            !hasPostNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> 
                getString(R.string.post_notification_permission_required)
            isEnabled -> getString(R.string.status_active)
            else -> getString(R.string.status_disabled)
        }

        val isFullyOperational = hasNotificationListenerPermission && 
                                 hasPostNotificationPermission && 
                                 isEnabled
        
        // "Permission required" is a call to action, so it gets the warning
        // color; a deliberate OFF is neutral, not an error.
        val needsPermission = !hasNotificationListenerPermission ||
            (!hasPostNotificationPermission &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        binding.tvStatus.setTextColor(
            getColor(
                when {
                    needsPermission -> R.color.status_warning
                    isFullyOperational -> R.color.status_active
                    else -> R.color.status_inactive
                }
            )
        )

        // Each permission button is shown only while its permission is missing,
        // so a fully set-up screen carries no stale "grant" calls to action.
        binding.btnPermission.visibility =
            if (hasNotificationListenerPermission) View.GONE else View.VISIBLE
        // While access is missing, also show how to get past Android 13+'s
        // restricted-settings block that can stop sideloaded installs here.
        binding.tvRestrictedSettingsHint.visibility =
            if (hasNotificationListenerPermission) View.GONE else View.VISIBLE
        binding.btnPostNotificationPermission.visibility =
            if (hasNotificationListenerPermission && !hasPostNotificationPermission) {
                View.VISIBLE
            } else {
                View.GONE
            }

        // The test notification only makes sense once notification access is granted.
        binding.btnTestNotification.visibility =
            if (hasNotificationListenerPermission) View.VISIBLE else View.GONE

        return hasNotificationListenerPermission
    }

    /**
     * Posts a sample notification that looks exactly like a masked one — the app
     * name as the title and the generic masked text as the body, on the same
     * channel masked notifications use — so the user can pull down the shade
     * and see what other people would see.
     */
    private fun sendTestNotification() {
        // Without POST_NOTIFICATIONS (Android 13+) the test cannot be posted;
        // route the tap into the permission request instead of failing silently.
        if (!hasPostNotificationPermission()) {
            checkNotificationPermission()
            return
        }
        val notification = NotificationCompat.Builder(this, KyuubiMaskApp.CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.masked_text))
            .setSmallIcon(R.drawable.ic_mask)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .build()
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(TEST_NOTIFICATION_ID, notification)
        Toast.makeText(this, R.string.toast_test_notification_posted, Toast.LENGTH_LONG).show()
    }

    /**
     * Sets up the Language button. Shows current language and opens a picker on click.
     * Uses AppCompatDelegate.setApplicationLocales() for compatibility with all Android versions.
     * On Android 13+ this also syncs with the system per-app language preference.
     */
    private fun setupLanguageButton() {
        updateCurrentLanguageLabel()
        binding.btnLanguage.setOnClickListener {
            showLanguagePickerDialog()
        }
    }

    /** Maps a BCP-47 locale tag to its display string resource ID. */
    private fun localeTagToStringRes(tag: String): Int =
        LANGUAGE_OPTIONS.firstOrNull { (optionTag, _) ->
            optionTag.isNotEmpty() && tag.startsWith(optionTag)
        }?.second ?: R.string.language_system_default

    /** Updates the current language label to reflect the active locale. */
    private fun updateCurrentLanguageLabel() {
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        binding.tvCurrentLanguage.text = if (currentLocales.isEmpty) {
            getString(R.string.language_system_default)
        } else {
            val tag = currentLocales[0]?.toLanguageTag() ?: ""
            getString(localeTagToStringRes(tag))
        }
    }

    /** Shows an AlertDialog for the user to pick a language. */
    private fun showLanguagePickerDialog() {
        val localeTags = LANGUAGE_OPTIONS.map { it.first }.toTypedArray()
        val labels = LANGUAGE_OPTIONS.map { getString(it.second) }.toTypedArray()

        // Determine which item is currently selected
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        val currentTag = if (currentLocales.isEmpty) "" else currentLocales[0]?.toLanguageTag() ?: ""
        val currentIndex = LANGUAGE_OPTIONS.indexOfFirst { (tag, _) ->
            if (tag.isEmpty()) currentTag.isEmpty() else currentTag.startsWith(tag)
        }.coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.language_dialog_title))
            .setSingleChoiceItems(labels, currentIndex) { dialog, which ->
                val tag = localeTags[which]
                val localeList = if (tag.isEmpty()) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    LocaleListCompat.forLanguageTags(tag)
                }
                AppCompatDelegate.setApplicationLocales(localeList)
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Sets up the Theme button. Shows the current theme mode and opens a picker on click.
     * The choice is persisted in PreferencesRepository and applied immediately via
     * AppCompatDelegate.setDefaultNightMode(); KyuubiMaskApp re-applies it on app start.
     */
    private fun setupThemeButton() {
        updateCurrentThemeLabel()
        binding.btnTheme.setOnClickListener {
            showThemePickerDialog()
        }
    }

    /** Updates the current theme label to reflect the saved theme mode. */
    private fun updateCurrentThemeLabel() {
        val labelRes = THEME_OPTIONS.firstOrNull { it.first == prefsRepository.themeMode }?.second
            ?: R.string.theme_system_default
        binding.tvCurrentTheme.text = getString(labelRes)
    }

    /** Shows an AlertDialog for the user to pick a theme mode. */
    private fun showThemePickerDialog() {
        val modes = THEME_OPTIONS.map { it.first }.toTypedArray()
        val labels = THEME_OPTIONS.map { getString(it.second) }.toTypedArray()
        val currentIndex = THEME_OPTIONS.indexOfFirst { it.first == prefsRepository.themeMode }
            .coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.theme_dialog_title))
            .setSingleChoiceItems(labels, currentIndex) { dialog, which ->
                val mode = modes[which]
                prefsRepository.themeMode = mode
                AppCompatDelegate.setDefaultNightMode(mode)
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Shows the prominent notification-access disclosure (the same copy as
     * the onboarding final page) and opens the system settings only when the
     * user explicitly proceeds.
     */
    private fun showNotificationAccessDisclosure() {
        AlertDialog.Builder(this)
            .setTitle(R.string.onboarding_page5_title)
            .setMessage(R.string.onboarding_page5_desc)
            .setPositiveButton(R.string.onboarding_start) { _, _ ->
                openNotificationListenerSettings()
            }
            .setNegativeButton(R.string.not_now, null)
            .show()
    }

    /**
     * Asks the system (Android 13+) to prompt the user to add the masking
     * Quick Settings tile, so the tile is discoverable from inside the app.
     */
    private fun requestAddQsTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val statusBarManager = getSystemService(StatusBarManager::class.java) ?: return
        statusBarManager.requestAddTileService(
            ComponentName(this, MaskToggleTileService::class.java),
            getString(R.string.tile_label_masking_on),
            Icon.createWithResource(this, R.drawable.ic_mask_on),
            ContextCompat.getMainExecutor(this),
        ) { result ->
            val messageRes = when (result) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                    R.string.toast_qs_tile_already_added
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                    R.string.toast_qs_tile_added
                else -> R.string.toast_qs_tile_not_added
            }
            Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens system notification listener settings
     */
    private fun openNotificationListenerSettings() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_open_settings, Toast.LENGTH_SHORT).show()
        }
    }
}
