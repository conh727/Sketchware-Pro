package pro.sketchware.presentation.projects

import com.besome.sketch.editor.manage.library.ProjectComparator
import pro.sketchware.domain.projects.ProjectSummary

data class ProjectsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val projects: List<ProjectSummary> = emptyList(),
    val query: String = "",
    val sortValue: Int = ProjectComparator.DEFAULT,
    val errorMessage: String? = null
) {
    val visibleProjects: List<ProjectSummary>
        get() {
            val normalizedQuery = query.trim().lowercase()
            if (normalizedQuery.isEmpty()) {
                return projects
            }

            return projects.filter { project ->
                project.scId.contains(normalizedQuery, ignoreCase = true) ||
                        project.workspaceName.contains(normalizedQuery, ignoreCase = true) ||
                        project.appName.contains(normalizedQuery, ignoreCase = true) ||
                        project.packageName.contains(normalizedQuery, ignoreCase = true)
            }
        }
}
