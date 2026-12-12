/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rtneg.kyuubimask.databinding.ActivityAboutBinding

/**
 * AboutActivity - App info and external links, in the same structure as the
 * sister app FoxAppMemo: icon, name, version, one-line description, then
 * license / source code / donation / sister app / privacy policy rows.
 *
 * Every link is handed to the external browser via Intent. KyuubiMask has
 * no INTERNET permission and never opens these pages itself.
 */
class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    companion object {
        private const val LICENSE_URL = "https://github.com/soraiyu/KyuubiMask/blob/main/LICENSE"
        private const val SOURCE_URL = "https://github.com/soraiyu/KyuubiMask"
        private const val DONATE_URL = "https://github.com/sponsors/soraiyu"
        private const val FOXAPPMEMO_URL = "https://foxappmemo.rtneg.com"
        private const val PRIVACY_URL = "https://kyuubimask.rtneg.com/privacy/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.tvAboutVersion.text = getString(R.string.label_version, BuildConfig.VERSION_NAME)

        // Literal subtitles (license name / URLs / sister app name) are the
        // same in every locale, so they are set here instead of strings.xml.
        binding.tvLicenseSubtitle.text = "MIT"
        binding.tvSourceSubtitle.text = "github.com/soraiyu/KyuubiMask"
        binding.tvDonateSubtitle.text = "github.com/sponsors/soraiyu"
        binding.tvFoxAppMemoTitle.text = "FoxAppMemo"
        binding.tvPrivacySubtitle.text = "kyuubimask.rtneg.com/privacy"

        binding.rowLicense.setOnClickListener { openUrl(LICENSE_URL) }
        binding.rowSource.setOnClickListener { openUrl(SOURCE_URL) }
        binding.rowDonate.setOnClickListener { openUrl(DONATE_URL) }
        binding.rowFoxAppMemo.setOnClickListener { openUrl(FOXAPPMEMO_URL) }
        binding.rowPrivacy.setOnClickListener { openUrl(PRIVACY_URL) }
    }

    /** Opens [url] in the external browser; the app itself stays offline. */
    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, R.string.error_open_link, Toast.LENGTH_SHORT).show()
        }
    }
}
