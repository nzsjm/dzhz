package com.xjtu.toolbox.ui.components

import com.xjtu.toolbox.ui.l10n.CommonStrings
import androidx.compose.runtime.Composable
import com.xjtu.toolbox.platform.rememberFileRequest
import com.xjtu.toolbox.platform.showBriefMessage

@Composable
actual fun rememberHeroImagePicker(onPicked: (ByteArray) -> Unit): () -> Unit =
    rememberFileRequest(::pickImageBytes, onPicked) { showBriefMessage(it.message ?: CommonStrings.current.cannotReadSelectedImage) }

internal expect suspend fun pickImageBytes(): ByteArray?
