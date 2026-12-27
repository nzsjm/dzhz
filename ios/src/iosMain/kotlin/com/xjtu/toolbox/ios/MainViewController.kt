package com.xjtu.toolbox.ios

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeUIViewController
import com.xjtu.toolbox.nav.ExpandOrigins
import platform.UIKit.UIViewController
import platform.WebKit.WKWebView

/** Swift 侧入口：`MainViewControllerKt.MainViewController()`（见 iosApp/iosApp/iOSApp.swift）。 */
@OptIn(ExperimentalComposeUiApi::class)
fun MainViewController(): UIViewController = ComposeUIViewController(
    configure = {
        // Compose Multiplatform 1.13 默认开启 parallelRendering，与 backdrop 的离屏 GraphicsLayer.record 存在
        // 渲染线程竞态（CMP-11201 / AndroidLiquidGlass#116），真机会产生大量动画掉帧与玻璃闪烁；关闭后帧时稳定。
        parallelRendering = false
    },
) { IosRoot() }

/** 由 Swift 持有 WebKit 的 KVO 令牌，页面隐藏时立即解除。 */
interface IosBrowserObservation {
    fun cancel()
}

/** Swift 侧的 App 生命周期从这里进 Kotlin。都在主线程调。 */
object IosEntry {
    /** 请系统重画主屏小组件。WidgetCenter 只有 Swift 能调，启动时由 iOSApp.swift 填上。 */
    var reloadWidgets: (() -> Unit)? = null

    /** 在 Swift 中用类型安全的 key path 观察网页，避免手动配对字符串键和 KVO 上下文。 */
    var observeBrowser: ((WKWebView, IosBrowserEvents) -> IosBrowserObservation)? = null

    /** 启动时调一次，早于第一帧。后台刷新、通知的登记只有这时候做才有效。 */
    fun didFinishLaunching() {
        // iOS 走原生弹簧视差推拉 + 全页面 1:1 跟手左缘侧滑返回，避免卡片放大转场的整屏 30dp 动态模糊掉帧
        ExpandOrigins.enabled = false
        IosNetwork.start()
        installIosServices()
        IosSystem.onLaunch()
    }

    /** 深链、点小组件。 */
    fun open(url: String) = IosLinks.offer(url)
}
