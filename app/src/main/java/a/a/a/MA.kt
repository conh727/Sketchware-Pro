package a.a.a

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pro.sketchware.R

abstract class MA(@JvmField var a: Context) {
    enum class Status {
        PENDING,
        RUNNING,
        FINISHED
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var cancelled = false

    @Volatile
    private var status = Status.PENDING

    fun execute(): MA {
        if (status != Status.PENDING) {
            throw IllegalStateException("Cannot execute the same task more than once")
        }

        status = Status.RUNNING
        onPreExecute()
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                doInBackground()
            }
            status = Status.FINISHED
            if (cancelled) {
                onCancelled()
            } else {
                onPostExecute(result)
            }
        }
        return this
    }

    fun cancel(mayInterruptIfRunning: Boolean): Boolean {
        cancelled = true
        return true
    }

    fun isCancelled(): Boolean = cancelled

    fun getStatus(): Status = status

    protected fun publishProgress(vararg values: String) {
        scope.launch {
            onProgressUpdate(*values)
        }
    }

    protected open fun onPreExecute() {
    }

    protected open fun onProgressUpdate(vararg values: String) {
    }

    protected open fun onCancelled() {
    }

    private fun doInBackground(): String {
        return try {
            if (isCancelled()) {
                return ""
            }
            b()
            ""
        } catch (exception: Exception) {
            Log.e("MA", exception.message, exception)
            if (exception.javaClass.name == "a.a.a.By") {
                exception.message.orEmpty()
            } else {
                a.getString(R.string.common_error_an_error_occurred) + "[" + exception.message + "]"
            }
        }
    }

    protected open fun onPostExecute(result: String) {
        if (result.isEmpty()) {
            a()
        } else {
            a(result)
            bB.b(a, result, 1).show()
        }
    }

    abstract fun a()

    abstract fun a(error: String)

    @Throws(Exception::class)
    abstract fun b()
}
