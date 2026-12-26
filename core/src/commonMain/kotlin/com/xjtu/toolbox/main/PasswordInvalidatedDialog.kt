package com.xjtu.toolbox.main

import com.xjtu.toolbox.core.l10n.CoreStrings
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xjtu.toolbox.platform.BackHandler
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog

/** 某个站点登录失败、疑似密码已改：暂停其他系统的自动登录，提示去更新密码。什么时候弹由各端决定。 */
@Composable
fun PasswordInvalidatedDialog(
    /** 触发的那个站点。 */
    siteName: String,
    onDismiss: () -> Unit,
    onUpdatePassword: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    OverlayDialog(
        show = true,
        title = CoreStrings.current.passwordInvalidatedDialogTitle,
        summary = CoreStrings.current.passwordInvalidatedDialogDesc(siteName),
        onDismissRequest = onDismiss,
    ) {
        Row(Modifier.fillMaxWidth()) {
            TextButton(text = CoreStrings.current.passwordInvalidatedDialogLater, onClick = onDismiss, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(20.dp))
            TextButton(
                text = CoreStrings.current.passwordInvalidatedDialogUpdate,
                onClick = {
                    onDismiss()
                    onUpdatePassword()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }
}
