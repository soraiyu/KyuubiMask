/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask

import androidx.annotation.StringRes
import com.rtneg.kyuubimask.strategy.DiscordMaskStrategy
import com.rtneg.kyuubimask.strategy.KakaoTalkMaskStrategy
import com.rtneg.kyuubimask.strategy.LineMaskStrategy
import com.rtneg.kyuubimask.strategy.MessengerMaskStrategy
import com.rtneg.kyuubimask.strategy.SignalMaskStrategy
import com.rtneg.kyuubimask.strategy.SlackMaskStrategy
import com.rtneg.kyuubimask.strategy.TelegramMaskStrategy
import com.rtneg.kyuubimask.strategy.WeChatMaskStrategy
import com.rtneg.kyuubimask.strategy.WhatsAppMaskStrategy

/**
 * Single source of truth for the built-in masking presets.
 *
 * Settings uses this list to build its preset rows, SelectAppsActivity uses
 * [packages] to exclude presets from the custom-app list, and the Android
 * manifest declares the same packages under <queries> for package visibility.
 * Keep those three in sync when adding a preset.
 */
object PresetApps {

    data class Preset(
        @StringRes val labelRes: Int,
        val packageName: String,
    )

    val all: List<Preset> = listOf(
        Preset(R.string.label_app_slack, SlackMaskStrategy.SLACK_PACKAGE),
        Preset(R.string.label_app_discord, DiscordMaskStrategy.DISCORD_PACKAGE),
        Preset(R.string.label_app_whatsapp, WhatsAppMaskStrategy.WHATSAPP_PACKAGE),
        Preset(R.string.label_app_line, LineMaskStrategy.LINE_PACKAGE),
        Preset(R.string.label_app_telegram, TelegramMaskStrategy.TELEGRAM_PACKAGE),
        Preset(R.string.label_app_messenger, MessengerMaskStrategy.MESSENGER_PACKAGE),
        Preset(R.string.label_app_kakaotalk, KakaoTalkMaskStrategy.KAKAOTALK_PACKAGE),
        Preset(R.string.label_app_signal, SignalMaskStrategy.SIGNAL_PACKAGE),
        Preset(R.string.label_app_wechat, WeChatMaskStrategy.WECHAT_PACKAGE),
    )

    val packages: Set<String> = all.map { it.packageName }.toSet()

    /**
     * Whether a preset row belongs on the Settings screen.
     *
     * Installed presets always show. An uninstalled preset shows only when the
     * user has explicitly switched it on (a stored preference, not the
     * default-on value every preset starts with), so it can always be turned
     * back off; uninstalled presets the user never touched stay hidden instead
     * of filling Settings with switches for apps they do not have.
     */
    fun shouldShow(isInstalled: Boolean, isExplicitlyEnabled: Boolean): Boolean =
        isInstalled || isExplicitlyEnabled
}
