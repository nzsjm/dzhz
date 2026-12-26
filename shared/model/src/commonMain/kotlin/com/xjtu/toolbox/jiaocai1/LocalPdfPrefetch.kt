package com.xjtu.toolbox.jiaocai1

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel

/**
 * 阅读器持有一个窗口，和翻页、关闭一样在主线程更新。IO 任务只返回页图长度，不留字节或位图。
 * 重叠页只查文件长度，缓存被清理、截断、写入失败时重新取。前台取页始终独立校验实际文件。
 */
class LocalPdfPrefetch(private val scope: CoroutineScope, private val keepFirstPage: Boolean = false) {
    private data class Key(val book: String, val width: Int, val index: Int)
    private val pending = mutableMapOf<Key, Deferred<Long?>>()

    fun move(
        handle: Jiaocai1BookHandle,
        center: Int,
        width: Int,
        cachedSize: (Int) -> Long?,
        load: suspend (Int) -> ByteArray?,
    ) {
        val range = center - 2..center + 2
        val indices = handle.pages.indices
        pending.entries.removeAll { (key, task) ->
            val retain = key.book == handle.ssno && key.width == width && key.index in indices &&
                (key.index in range || (keepFirstPage && key.index == 0 && task.isActive))
            if (!retain) task.cancel()
            !retain
        }
        for (index in range) {
            if (index !in indices) continue
            val key = Key(handle.ssno, width, index)
            val previous = pending[key]
            if (previous?.isActive == true) continue
            pending[key] = scope.async {
                try {
                    val size = previous?.takeUnless { it.isCancelled }?.await()
                    if (size != null && cachedSize(index) == size) size
                    else load(index)?.size?.toLong()?.takeIf { it > 0L }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun close() {
        scope.cancel()
        pending.clear()
    }
}
