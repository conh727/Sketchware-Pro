package pro.sketchware.domain.projects

import java.io.File

data class ProjectSummary(
    val scId: String,
    val workspaceName: String,
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: String,
    val hasCustomIcon: Boolean,
    val isPinned: Boolean,
    val iconFile: File?
)
