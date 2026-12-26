package com.xjtu.toolbox.platform

import com.xjtu.toolbox.ui.l10n.CommonStrings
import androidx.compose.runtime.Composable

/** 平台能力：拨号（把号码交给系统拨号盘）。 */
@Composable
expect fun rememberPhoneDialer(): (String) -> Unit

internal enum class DialResult { OPENED, INVALID, UNAVAILABLE }

internal fun DialResult.report() {
    when (this) {
        DialResult.OPENED -> Unit
        DialResult.INVALID -> showBriefMessage(CommonStrings.current.invalidPhoneNumber)
        DialResult.UNAVAILABLE -> showBriefMessage(CommonStrings.current.cannotOpenDialer)
    }
}
