/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask.strategy

/**
 * Masking strategy dedicated to Telegram.
 *
 * Since Telegram notifications can contain channel names, sender names, and message bodies,
 * their content is masked to protect user privacy.
 * Currently uses the generic masking logic of AbstractMaskStrategy, including
 * its group-summary handling.
 */
class TelegramMaskStrategy : AbstractMaskStrategy() {

    override fun canHandle(packageName: String): Boolean =
        packageName == TELEGRAM_PACKAGE

    companion object {
        const val TELEGRAM_PACKAGE = "org.telegram.messenger"
    }
}
