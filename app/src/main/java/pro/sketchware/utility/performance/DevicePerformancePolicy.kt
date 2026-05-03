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
    private const val LOW_MEMORY_CLASS_MB = 192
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
        val lowRamDevice = activityManager?.isLowRamDevice == true

        if (lowRamDevice || memoryClassMb <= LOW_MEMORY_CLASS_MB || availableProcessors <= 2) {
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

    private fun runtimeMaxMemoryMb(): Int {
        val bytes = Runtime.getRuntime().maxMemory()
        return (bytes / 1024L / 1024L).coerceAtLeast(1L).toInt()
    }

    private class NamedThreadFactory(name: String) : ThreadFactory {
        private val prefix = name.ifBlank { "sketch-build" }
        private val counter = AtomicInteger(1)

        override fun newThread(runnable: Runnable): Thread {
            return Thread(runnable, "$prefix-${counter.getAndIncrement()}")
        }
    }
}
