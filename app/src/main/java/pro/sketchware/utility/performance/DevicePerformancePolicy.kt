package pro.sketchware.utility.performance

import android.app.ActivityManager
import android.content.Context
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max
import kotlin.math.min

object DevicePerformancePolicy {
    private const val LOW_MEMORY_CLASS_MB = 256
    private const val LOW_AVAILABLE_MEMORY_MB = 384
    private const val HIGH_HEAP_USAGE_PERCENT = 70
    private const val MAX_MOBILE_BUILD_THREADS = 2

    @JvmStatic
    fun dexThreadCount(context: Context?): Int = buildThreadCount(context)

    @JvmStatic
    fun buildThreadCount(context: Context?): Int {
        val activityManager = context
            ?.applicationContext
            ?.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

        val availableProcessors = max(1, Runtime.getRuntime().availableProcessors())
        val memoryClassMb = activityManager?.memoryClass ?: runtimeMaxMemoryMb()
        val memoryInfo = activityManager?.let(::readMemoryInfo)
        val lowRamDevice = activityManager?.isLowRamDevice == true || memoryInfo?.lowMemory == true

        if (
            lowRamDevice ||
            memoryClassMb <= LOW_MEMORY_CLASS_MB ||
            (memoryInfo?.availableMemoryMb ?: Int.MAX_VALUE) <= LOW_AVAILABLE_MEMORY_MB ||
            availableProcessors <= 2
        ) {
            return 1
        }

        return min(MAX_MOBILE_BUILD_THREADS, max(1, availableProcessors / 2))
    }

    @JvmStatic
    fun createBuildExecutor(context: Context?, name: String): ExecutorService {
        return createBuildExecutor(buildThreadCount(context), name)
    }

    @JvmStatic
    fun createBuildExecutor(threadCount: Int, name: String): ExecutorService {
        return Executors.newFixedThreadPool(
            threadCount.coerceIn(1, MAX_MOBILE_BUILD_THREADS),
            NamedThreadFactory(name)
        )
    }

    @JvmStatic
    fun requestGcBeforeHeavyBuild(context: Context?, reason: String) {
        if (isMemoryConstrained(context) || heapUsagePercent() >= HIGH_HEAP_USAGE_PERCENT) {
            Runtime.getRuntime().gc()
        }
    }

    @JvmStatic
    fun isMemoryConstrained(context: Context?): Boolean {
        val activityManager = context
            ?.applicationContext
            ?.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = activityManager?.let(::readMemoryInfo)
        return activityManager?.isLowRamDevice == true ||
                memoryInfo?.lowMemory == true ||
                (memoryInfo?.availableMemoryMb ?: Int.MAX_VALUE) <= LOW_AVAILABLE_MEMORY_MB ||
                runtimeMaxMemoryMb() <= LOW_MEMORY_CLASS_MB
    }

    private fun readMemoryInfo(activityManager: ActivityManager): DeviceMemoryInfo {
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return DeviceMemoryInfo(
            availableMemoryMb = (memoryInfo.availMem / 1024L / 1024L).coerceAtLeast(1L).toInt(),
            lowMemory = memoryInfo.lowMemory
        )
    }

    private fun heapUsagePercent(): Int {
        val runtime = Runtime.getRuntime()
        val usedBytes = runtime.totalMemory() - runtime.freeMemory()
        val maxBytes = runtime.maxMemory().coerceAtLeast(1L)
        return ((usedBytes * 100L) / maxBytes).toInt()
    }

    private fun runtimeMaxMemoryMb(): Int {
        val bytes = Runtime.getRuntime().maxMemory()
        return (bytes / 1024L / 1024L).coerceAtLeast(1L).toInt()
    }

    private data class DeviceMemoryInfo(
        val availableMemoryMb: Int,
        val lowMemory: Boolean
    )

    private class NamedThreadFactory(name: String) : ThreadFactory {
        private val prefix = name.ifBlank { "sketch-build" }
        private val counter = AtomicInteger(1)

        override fun newThread(runnable: Runnable): Thread {
            return Thread(runnable, "$prefix-${counter.getAndIncrement()}")
        }
    }
}
