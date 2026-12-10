/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask.strategy

/**
 * Masking strategy dedicated to KakaoTalk.
 *
 * Since KakaoTalk notifications can contain sender names and message bodies,
 * their content is masked to protect user privacy.
 * Currently uses the generic masking logic of AbstractMaskStrategy, including
 * its group-summary handling.
 */
class KakaoTalkMaskStrategy : AbstractMaskStrategy() {

    override fun canHandle(packageName: String): Boolean =
        packageName == KAKAOTALK_PACKAGE

    companion object {
        const val KAKAOTALK_PACKAGE = "com.kakao.talk"
    }
}
