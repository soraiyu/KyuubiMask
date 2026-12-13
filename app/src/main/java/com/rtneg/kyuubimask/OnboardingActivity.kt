/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.rtneg.kyuubimask.data.PreferencesRepository
import com.rtneg.kyuubimask.databinding.ActivityOnboardingBinding

/**
 * OnboardingActivity - Shown on first launch instead of the privacy dialog.
 * Displays a 4-page horizontal swipe onboarding with:
 *   - Skip button (top right) to dismiss at any time
 *   - Page indicator dots (TabLayout)
 *   - Next button that becomes "Get Started" on the last page
 */
class OnboardingActivity : AppCompatActivity() {

    companion object {
        /** True when reopened from Settings' "How to use" link for review. */
        const val EXTRA_REVIEW_MODE = "extra_review_mode"
    }

    private lateinit var binding: ActivityOnboardingBinding
    private val isReviewMode: Boolean
        get() = intent.getBooleanExtra(EXTRA_REVIEW_MODE, false)
    private lateinit var prefsRepository: PreferencesRepository

    private var tabMediator: TabLayoutMediator? = null
    private var pageChangeCallback: ViewPager2.OnPageChangeCallback? = null

    private val pages: List<OnboardingPage> by lazy {
        listOf(
            OnboardingPage(
                titleRes = R.string.onboarding_page1_title,
                descRes  = R.string.onboarding_page1_desc,
                imageRes = R.drawable.ic_onboarding_fox
            ),
            OnboardingPage(
                titleRes = R.string.onboarding_page2_title,
                descRes  = R.string.onboarding_page2_desc,
                imageRes = R.drawable.ic_mask
            ),
            OnboardingPage(
                titleRes = R.string.onboarding_page3_title,
                descRes  = R.string.onboarding_page3_desc,
                imageRes = R.drawable.ic_privacy
            ),
            OnboardingPage(
                titleRes = R.string.onboarding_page5_title,
                descRes  = R.string.onboarding_page5_desc,
                // Bare fox foreground (no orange disc) keeps the disclosure
                // page visually quieter than the welcome page.
                imageRes = R.drawable.ic_launcher_foreground
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsRepository = (applicationContext as KyuubiMaskApp).prefsRepository

        // Treat back press the same as Skip so the flag is always updated
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finishOnboarding()
            }
        })

        setupViewPager()
        setupButtons()
    }

    override fun onDestroy() {
        super.onDestroy()
        tabMediator?.detach()
        pageChangeCallback?.let { binding.viewPager.unregisterOnPageChangeCallback(it) }
    }

    private fun setupViewPager() {
        val adapter = OnboardingPagerAdapter(pages)
        binding.viewPager.adapter = adapter

        // Connect TabLayout dots to ViewPager2; keep reference for cleanup in onDestroy
        tabMediator = TabLayoutMediator(binding.tabIndicator, binding.viewPager) { _, _ -> }
            .also { it.attach() }

        // Update button label when page changes; keep reference for cleanup in onDestroy
        pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateButtonLabel(position)
            }
        }.also { binding.viewPager.registerOnPageChangeCallback(it) }
    }

    private fun setupButtons() {
        // Skip: finish onboarding immediately
        binding.btnSkip.setOnClickListener {
            finishOnboarding()
        }

        // Next / Get Started
        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < pages.lastIndex) {
                binding.viewPager.currentItem = current + 1
            } else {
                if (!isReviewMode) {
                    // Last page CTA: open notification listener settings, then finish onboarding.
                    // In review mode (reopened from Settings) it simply closes.
                    openNotificationListenerSettings()
                }
                finishOnboarding()
            }
        }

        // Set initial label
        updateButtonLabel(0)
    }

    private fun updateButtonLabel(position: Int) {
        val isLast = position == pages.lastIndex
        binding.btnNext.setText(
            when {
                !isLast -> R.string.onboarding_next
                isReviewMode -> R.string.onboarding_close
                else -> R.string.onboarding_start
            }
        )
        binding.btnSkip.visibility =
            if (isLast) android.view.View.INVISIBLE else android.view.View.VISIBLE
    }

    private fun openNotificationListenerSettings() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        } catch (_: Exception) {
            Toast.makeText(this, R.string.error_open_settings, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Marks onboarding as complete and returns to SettingsActivity.
     */
    private fun finishOnboarding() {
        prefsRepository.isFirstLaunch = false
        finish()
    }
}
