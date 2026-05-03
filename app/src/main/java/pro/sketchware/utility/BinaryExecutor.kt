package pro.sketchware.utility

import java.io.PrintWriter
import java.io.StringWriter

class BinaryExecutor {
    private val processBuilder = ProcessBuilder()
    private val logBuilder = StringBuilder()

    fun setCommands(commands: ArrayList<String>) {
        processBuilder.command(commands)
    }

    fun execute(): String {
        logBuilder.setLength(0)

        try {
            val command = processBuilder.command()
            if (command.isNullOrEmpty()) {
                return appendLog("No binary command was provided.")
            }

            val process = processBuilder.start()
            val standardOutput = StringBuilder()
            val errorOutput = StringBuilder()

            val standardOutputReader = Thread {
                standardOutput.append(process.inputStream.bufferedReader().use { it.readText() })
            }
            val errorOutputReader = Thread {
                errorOutput.append(process.errorStream.bufferedReader().use { it.readText() })
            }

            standardOutputReader.start()
            errorOutputReader.start()
            val exitCode = process.waitFor()
            standardOutputReader.join()
            errorOutputReader.join()

            logBuilder.append(errorOutput)
            if (exitCode != 0 && errorOutput.isBlank()) {
                logBuilder.append(standardOutput)
            }
            if (exitCode != 0 && logBuilder.isBlank()) {
                appendLog("Process failed with exit code $exitCode: ${command.joinToString(" ")}")
            }
        } catch (exception: InterruptedException) {
            Thread.currentThread().interrupt()
            appendException(exception)
        } catch (exception: Exception) {
            appendException(exception)
        }

        return logBuilder.toString()
    }

    fun getLog(): String = logBuilder.toString()

    private fun appendException(exception: Exception) {
        val writer = StringWriter()
        exception.printStackTrace(PrintWriter(writer))
        logBuilder.append(writer)
    }

    private fun appendLog(message: String): String {
        logBuilder.append(message).append(System.lineSeparator())
        return logBuilder.toString()
    }
}
