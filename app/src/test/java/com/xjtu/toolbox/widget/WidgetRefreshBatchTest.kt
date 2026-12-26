package com.xjtu.toolbox.widget

import android.content.ContextWrapper
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class WidgetRefreshBatchTest {
    private val broadcasts = mutableListOf<Intent>()
    private val context = object : ContextWrapper(RuntimeEnvironment.getApplication()) {
        override fun sendBroadcast(intent: Intent) { broadcasts += intent }
    }

    @Test
    fun eachBatchRequestsOneFullSmartRefreshAndReschedulesSwipeOnce() {
        var syncs = 0
        // 换包后的即时刷新和延迟补刷，各自都要执行。
        repeat(2) {
            broadcasts.clear()
            refreshAllWidgets(context) { syncs++ }
            val smart = broadcasts.single { it.action == SmartWidgetUpdater.ACTION_REFRESH }
            assertFalse(smart.getBooleanExtra(SmartWidgetUpdater.EXTRA_REDRAW_ONLY, true))
            val schedules = broadcasts.filter { it.action == ScheduleWidgetUpdater.ACTION_REFRESH }
            assertEquals(2, schedules.size)
            schedules.forEach { assertFalse(it.getBooleanExtra(ScheduleWidgetUpdater.EXTRA_RESET_TO_TODAY, true)) }
        }
        assertEquals(2, syncs)
    }
}
