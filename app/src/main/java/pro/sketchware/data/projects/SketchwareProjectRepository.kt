package pro.sketchware.data.projects

import android.content.Context
import a.a.a.DB
import a.a.a.lC
import a.a.a.wq
import dagger.hilt.android.qualifiers.ApplicationContext
import com.besome.sketch.editor.manage.library.ProjectComparator
import kotlinx.coroutines.withContext
import pro.sketchware.core.coroutines.DispatcherProvider
import pro.sketchware.domain.projects.ProjectSummary
import java.io.File
import java.util.HashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SketchwareProjectRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val dispatchers: DispatcherProvider
) {
    private val appContext = context.applicationContext
    private val projectIndexStore = ProjectIndexStore(appContext)
    private val preferences = DB(appContext, "project")

    suspend fun loadCachedProjects(): List<ProjectSummary> = withContext(dispatchers.io) {
        projectIndexStore.loadCachedProjects().toProjectSummaries()
    }

    suspend fun refreshProjects(): List<ProjectSummary> = withContext(dispatchers.io) {
        projectIndexStore.rebuildProjectIndex().toProjectSummaries()
    }

    suspend fun refreshAfterProjectChanged(): List<ProjectSummary> = refreshProjects()

    suspend fun deleteProject(scId: String): List<ProjectSummary> = withContext(dispatchers.io) {
        lC.a(appContext, scId)
        projectIndexStore.rebuildProjectIndex().toProjectSummaries()
    }

    suspend fun togglePin(scId: String): List<ProjectSummary> = withContext(dispatchers.io) {
        if (getPinnedProjectId() == scId) {
            preferences.a("pinnedProject", "-1", true)
        } else {
            preferences.a("pinnedProject", scId, true)
        }
        projectIndexStore.loadCachedProjects().toProjectSummaries()
    }

    suspend fun updateSort(sortValue: Int): List<ProjectSummary> = withContext(dispatchers.io) {
        preferences.a("sortBy", sortValue, true)
        projectIndexStore.loadCachedProjects().toProjectSummaries()
    }

    fun getSortValue(): Int = preferences.a("sortBy", ProjectComparator.DEFAULT)

    private fun getPinnedProjectId(): String = preferences.a("pinnedProject", "-1")

    private fun List<HashMap<String, Any?>>.toProjectSummaries(): List<ProjectSummary> {
        val sortValue = getSortValue()
        val pinnedProjectId = getPinnedProjectId()
        val ascending = (sortValue and ProjectComparator.SORT_ORDER_ASCENDING) == ProjectComparator.SORT_ORDER_ASCENDING
        val sortByName = (sortValue and ProjectComparator.SORT_BY_NAME) == ProjectComparator.SORT_BY_NAME

        return map { project ->
            val scId = project.text("sc_id")
            ProjectSummary(
                scId = scId,
                workspaceName = project.text("my_ws_name"),
                appName = project.text("my_app_name"),
                packageName = project.text("my_sc_pkg_name"),
                versionName = project.text("sc_ver_name").ifBlank { "1.0" },
                versionCode = project.text("sc_ver_code").ifBlank { "1" },
                hasCustomIcon = project.boolean("custom_icon"),
                isPinned = scId == pinnedProjectId,
                iconFile = customIconFile(scId).takeIf { project.boolean("custom_icon") && it.exists() }
            )
        }.sortedWith { first, second ->
            when {
                first.isPinned && !second.isPinned -> -1
                second.isPinned && !first.isPinned -> 1
                sortByName -> compareValues(first.workspaceName.lowercase(), second.workspaceName.lowercase()) * if (ascending) 1 else -1
                else -> compareValues(first.scId.toIntOrNull() ?: 0, second.scId.toIntOrNull() ?: 0) * if (ascending) 1 else -1
            }
        }
    }

    private fun customIconFile(scId: String): File {
        return File(wq.e() + File.separator + scId, "icon.png")
    }

    private fun HashMap<String, Any?>.text(key: String): String = this[key]?.toString().orEmpty()

    private fun HashMap<String, Any?>.boolean(key: String): Boolean {
        val value = this[key] ?: return false
        return value as? Boolean ?: value.toString().equals("true", ignoreCase = true)
    }
}
