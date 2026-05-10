package pro.sketchware

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Process
import android.util.Log
import com.besome.sketch.tools.CollectErrorActivity
import dagger.hilt.android.HiltAndroidApp
import pro.sketchware.storage.StoragePaths
import pro.sketchware.utility.theme.ThemeManager
import kotlin.system.exitProcess

@HiltAndroidApp
class SketchApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
    }

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        StoragePaths.init(this)
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            val intent = Intent(getApplicationContext(), CollectErrorActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("error", Log.getStackTraceString(throwable))
            }
            startActivity(intent)
            Process.killProcess(Process.myPid())
            exitProcess(1)
        }
        ThemeManager.applyTheme(this, ThemeManager.getCurrentTheme(this))
    }

    companion object {
        private lateinit var appContext: Context

        @JvmStatic
        fun getContext(): Context = appContext
    }
}
