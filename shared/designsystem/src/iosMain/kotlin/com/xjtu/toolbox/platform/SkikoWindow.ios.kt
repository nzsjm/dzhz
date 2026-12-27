package com.xjtu.toolbox.platform

import com.xjtu.toolbox.ui.HapticFeel
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.UIKit.UIApplication
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UIScreen
import platform.UIKit.UISelectionFeedbackGenerator

/** iOS 默认窗口能力封装，保留原有 UIKit 触感、状态栏、屏幕常亮与设备短边语义。 */
@OptIn(ExperimentalForeignApi::class)
internal object IosSkikoWindow : SkikoWindow {
    override val useShortEdge: Boolean = true
    override val screenShortEdgeDp: Int
        get() = UIScreen.mainScreen.bounds.useContents { minOf(size.width, size.height) }.toInt()

    private var screenOnCount = 0

    // 复用并预热系统触感引擎，避免每次点击/切 tab 现建对象导致 Taptic Engine 唤醒延迟和主线程抖动
    private val selectionFeedback by lazy { UISelectionFeedbackGenerator().apply { prepare() } }
    private val lightImpact by lazy { UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).apply { prepare() } }
    private val notificationFeedback by lazy { UINotificationFeedbackGenerator().apply { prepare() } }

    override fun haptic(feel: HapticFeel) {
        when (feel) {
            HapticFeel.TICK, HapticFeel.CLICK -> {
                lightImpact.impactOccurred()
                lightImpact.prepare()
            }
            HapticFeel.LOW_TICK -> {
                selectionFeedback.selectionChanged()
                selectionFeedback.prepare()
            }
            HapticFeel.SUCCESS -> {
                notificationFeedback.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
                notificationFeedback.prepare()
            }
            HapticFeel.ERROR -> {
                notificationFeedback.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeError)
                notificationFeedback.prepare()
            }
        }
    }

    /** 由外壳按设置里选的深浅去设。这里只知道结果，分不清是「跟随系统」还是用户固定的，设了就再也跟不上系统。 */
    override fun setSystemBars(darkTheme: Boolean) = Unit

    override fun acquireScreenOn(): () -> Unit {
        if (screenOnCount++ == 0) {
            UIApplication.sharedApplication.idleTimerDisabled = true
        }
        var released = false
        return {
            if (!released) {
                released = true
                if (--screenOnCount == 0) {
                    UIApplication.sharedApplication.idleTimerDisabled = false
                }
            }
        }
    }
}

internal actual fun defaultSkikoWindow(): SkikoWindow? = IosSkikoWindow
