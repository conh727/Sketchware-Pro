package pro.sketchware.presentation.projectsettings

import androidx.compose.ui.graphics.Color

data class ProjectSettingsUiState(
    val projectName: String = "",
    val appName: String = "",
    val packageName: String = "",
    val versionCode: String = "1",
    val versionName: String = "1.0",
    val themeColors: List<ProjectThemeColor> = defaultThemeColors(),
    val isSaving: Boolean = false
)

data class ProjectThemeColor(
    val key: String,
    val label: String,
    val color: Color
)

fun defaultThemeColors(): List<ProjectThemeColor> = listOf(
    ProjectThemeColor("color_accent", "colorAccent", Color(0xFF00BFA5)),
    ProjectThemeColor("color_primary", "colorPrimary", Color(0xFF009688)),
    ProjectThemeColor("color_primary_dark", "colorPrimaryDark", Color(0xFF00796B)),
    ProjectThemeColor("color_control_highlight", "colorControlHighlight", Color(0x33009688)),
    ProjectThemeColor("color_control_normal", "colorControlNormal", Color(0xFF607D8B))
)
