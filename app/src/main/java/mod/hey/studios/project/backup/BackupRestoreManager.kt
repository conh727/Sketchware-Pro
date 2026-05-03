package mod.hey.studios.project.backup

import android.app.Activity
import android.view.LayoutInflater
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.pranav.filepicker.FilePickerCallback
import dev.pranav.filepicker.FilePickerDialogFragment
import dev.pranav.filepicker.FilePickerOptions
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mod.hey.studios.util.Helper
import pro.sketchware.R
import pro.sketchware.activities.main.fragments.projects.ProjectsFragment
import pro.sketchware.databinding.ProgressMsgBoxBinding
import pro.sketchware.utility.FileUtil
import pro.sketchware.utility.SketchwareUtil

class BackupRestoreManager @JvmOverloads constructor(
    private val act: Activity,
    private val projectsFragment: ProjectsFragment? = null
) {
    private val fallbackScope = MainScope()
    private var backupDialogStates = mutableMapOf(0 to false, 1 to false)

    fun backup(scId: String, projectName: String) {
        val localLibrariesTag = "local libraries"
        val customBlocksTag = "Custom Blocks"
        backupDialogStates = mutableMapOf(0 to false, 1 to false)

        val checkboxContainer = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            val dip = SketchwareUtil.getDip(8).toInt()
            setPadding(dip, dip, dip, dip)
        }

        val listener = CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            when (buttonView.tag as? String) {
                localLibrariesTag -> backupDialogStates[0] = isChecked
                customBlocksTag -> backupDialogStates[1] = isChecked
            }
        }

        checkboxContainer.addView(CheckBox(act).apply {
            tag = localLibrariesTag
            text = "Include used Local libraries"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnCheckedChangeListener(listener)
        })

        checkboxContainer.addView(CheckBox(act).apply {
            tag = customBlocksTag
            text = "Include used Custom Blocks"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnCheckedChangeListener(listener)
        })

        MaterialAlertDialogBuilder(act)
            .setIcon(R.drawable.ic_backup)
            .setTitle("Backup Options")
            .setView(checkboxContainer)
            .setPositiveButton("Back up") { dialog, _ ->
                dialog.dismiss()
                doBackup(scId, projectName)
            }
            .setNegativeButton(Helper.getResString(R.string.common_word_cancel), null)
            .show()
    }

    fun restore() {
        val options = FilePickerOptions().apply {
            multipleSelection = true
            extensions = arrayOf(BackupFactory.EXTENSION)
            title = "Select backups to restore (${BackupFactory.EXTENSION})"
        }

        val callback = object : FilePickerCallback() {
            override fun onFilesSelected(files: List<File>) {
                files.forEachIndexed { index, backupFile ->
                    val backupFilePath = backupFile.absolutePath
                    if (BackupFactory.zipContainsFile(backupFilePath, "local_libs")) {
                        val restoringMultipleBackups = files.size > 1
                        MaterialAlertDialogBuilder(act)
                            .setTitle("Warning")
                            .setMessage(
                                getRestoreIntegratedLocalLibrariesMessage(
                                    restoringMultipleBackups,
                                    index,
                                    files.size,
                                    FileUtil.getFileNameNoExtension(backupFilePath)
                                )
                            )
                            .setPositiveButton("Copy") { _, _ -> doRestore(backupFilePath, true) }
                            .setNegativeButton("Don't copy") { _, _ -> doRestore(backupFilePath, false) }
                            .setNeutralButton(R.string.common_word_cancel, null)
                            .show()
                    } else {
                        doRestore(backupFilePath, false)
                    }
                }
            }
        }

        projectsFragment?.childFragmentManager?.let { fragmentManager ->
            FilePickerDialogFragment(options, callback).show(fragmentManager, "file_picker")
        }
    }

    fun doRestore(file: String, restoreLocalLibs: Boolean) {
        runWithProgress("Restoring...") {
            val result = withContext(Dispatchers.IO) {
                restoreBackup(file, restoreLocalLibs)
            }

            if (!result.success) {
                SketchwareUtil.toastError("Couldn't restore: ${result.error}", Toast.LENGTH_LONG)
            } else if (projectsFragment != null) {
                projectsFragment.refreshProjectsList()
                SketchwareUtil.toast("Restored successfully")
            } else {
                SketchwareUtil.toast("Restored successfully. Refresh to see the project", Toast.LENGTH_LONG)
            }
        }
    }

    private fun doBackup(scId: String, projectName: String) {
        runWithProgress("Creating backup...") {
            val result = withContext(Dispatchers.IO) {
                createBackup(scId, projectName)
            }

            if (result.outFile != null) {
                SketchwareUtil.toast("Successfully created backup to: ${result.outFile.absolutePath}")
            } else {
                SketchwareUtil.toastError("Error: ${result.error}", Toast.LENGTH_LONG)
            }
        }
    }

    private fun runWithProgress(message: String, block: suspend () -> Unit) {
        launchOnMain {
            val dialog = createProgressDialog(message)
            try {
                dialog.show()
                block()
            } finally {
                dialog.dismiss()
            }
        }
    }

    private fun launchOnMain(block: suspend CoroutineScope.() -> Unit) {
        val owner = act as? LifecycleOwner
        if (owner != null) {
            owner.lifecycleScope.launch(block = block)
        } else {
            fallbackScope.launch(block = block)
        }
    }

    private fun createProgressDialog(message: String): AlertDialog {
        val loadingDialogBinding = ProgressMsgBoxBinding.inflate(LayoutInflater.from(act))
        loadingDialogBinding.tvProgress.text = message
        return MaterialAlertDialogBuilder(act)
            .setTitle("Please wait")
            .setCancelable(false)
            .setView(loadingDialogBinding.root)
            .create()
    }

    private fun createBackup(scId: String, projectName: String): BackupResult {
        val backupFactory = BackupFactory(scId).apply {
            setBackupLocalLibs(backupDialogStates[0] == true)
            setBackupCustomBlocks(backupDialogStates[1] == true)
            backup(act, projectName)
        }
        return BackupResult(backupFactory.outFile, backupFactory.error)
    }

    private fun restoreBackup(file: String, restoreLocalLibs: Boolean): RestoreResult {
        val backupFactory = BackupFactory(a.a.a.lC.b()).apply {
            setBackupLocalLibs(restoreLocalLibs)
        }

        var error = false
        try {
            backupFactory.restore(File(file))
        } catch (exception: Exception) {
            backupFactory.error = exception.message
            error = true
        }

        return RestoreResult(
            success = backupFactory.isRestoreSuccess && !error,
            error = backupFactory.error
        )
    }

    private data class BackupResult(
        val outFile: File?,
        val error: String?
    )

    private data class RestoreResult(
        val success: Boolean,
        val error: String?
    )

    companion object {
        @JvmStatic
        fun getRestoreIntegratedLocalLibrariesMessage(
            restoringMultipleBackups: Boolean,
            currentRestoringIndex: Int,
            totalAmountOfBackups: Int,
            filename: String?
        ): String {
            return if (!restoringMultipleBackups) {
                "Looks like the backup file you selected contains some Local libraries. Do you want to copy them to your local_libs directory (if they do not already exist)?"
            } else {
                "Looks like backup file $filename (${currentRestoringIndex + 1} out of $totalAmountOfBackups) contains some Local libraries. Do you want to copy them to your local_libs directory (if they do not already exist)?"
            }
        }
    }
}
