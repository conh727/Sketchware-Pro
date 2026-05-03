package pro.sketchware.presentation.projects

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.besome.sketch.editor.manage.library.ProjectComparator
import pro.sketchware.R
import pro.sketchware.domain.projects.ProjectSummary
import pro.sketchware.presentation.theme.SketchwareComposeTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProjectsScreen(
    state: ProjectsUiState,
    onRefresh: () -> Unit,
    onRestoreProjects: () -> Unit,
    onOpenProject: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onBackupProject: (ProjectSummary) -> Unit,
    onExportProject: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onSortChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            val visibleProjects = state.visibleProjects
            val pinnedProjects = visibleProjects.filter { it.isPinned }
            val normalProjects = visibleProjects.filterNot { it.isPinned }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "restore") {
                    RestoreProjectsCard(onClick = onRestoreProjects)
                }

                stickyHeader(key = "header-actions") {
                    ProjectsHeader(
                        count = visibleProjects.size,
                        isRefreshing = state.isRefreshing,
                        onRefresh = onRefresh,
                        onSortClick = { showSortDialog = true }
                    )
                }

                if (pinnedProjects.isNotEmpty()) {
                    stickyHeader(key = "pinned-header") {
                        SectionHeader(title = stringResource(R.string.projects_pinned))
                    }
                    items(
                        items = pinnedProjects,
                        key = { "pinned-${it.scId}" }
                    ) { project ->
                        ProjectCard(
                            project = project,
                            onOpenProject = onOpenProject,
                            onOpenSettings = onOpenSettings,
                            onBackupProject = onBackupProject,
                            onExportProject = onExportProject,
                            onTogglePin = onTogglePin,
                            onDeleteProject = onDeleteProject
                        )
                    }
                }

                stickyHeader(key = "projects-header") {
                    SectionHeader(title = stringResource(R.string.projects_title))
                }

                if (normalProjects.isEmpty() && pinnedProjects.isEmpty()) {
                    item(key = "empty") {
                        EmptyProjectsState()
                    }
                } else {
                    items(
                        items = normalProjects,
                        key = { it.scId }
                    ) { project ->
                        ProjectCard(
                            project = project,
                            onOpenProject = onOpenProject,
                            onOpenSettings = onOpenSettings,
                            onBackupProject = onBackupProject,
                            onExportProject = onExportProject,
                            onTogglePin = onTogglePin,
                            onDeleteProject = onDeleteProject
                        )
                    }
                }
            }
        }
    }

    if (showSortDialog) {
        SortProjectsDialog(
            currentSortValue = state.sortValue,
            onDismiss = { showSortDialog = false },
            onSave = {
                onSortChanged(it)
                showSortDialog = false
            }
        )
    }
}

@Composable
private fun RestoreProjectsCard(onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            leadingContent = {
                Icon(
                    imageVector = Icons.Default.Archive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            },
            headlineContent = {
                Text(text = stringResource(R.string.projects_restore_title), fontWeight = FontWeight.SemiBold)
            },
            supportingContent = {
                Text(text = stringResource(R.string.projects_restore_summary))
            },
            trailingContent = {
                Icon(imageVector = Icons.Default.Unarchive, contentDescription = null)
            }
        )
    }
}

@Composable
private fun ProjectsHeader(
    count: Int,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSortClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.projects_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.projects_indexed_count, count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AssistChip(
            onClick = onRefresh,
            label = { Text(if (isRefreshing) stringResource(R.string.projects_refreshing) else stringResource(R.string.projects_refresh)) }
        )

        IconButton(onClick = onSortClick) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.projects_sort_content_description))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun ProjectCard(
    project: ProjectSummary,
    onOpenProject: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onBackupProject: (ProjectSummary) -> Unit,
    onExportProject: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteProject: (String) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    ElevatedCard(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenProject(project.scId) }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProjectIcon(project = project)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    text = project.appName.ifBlank { project.workspaceName },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${project.workspaceName} ${project.versionName} (${project.versionCode})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = project.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = stringResource(R.string.projects_actions_content_description))
                }

                ProjectActionsMenu(
                    expanded = menuExpanded,
                    project = project,
                    onDismiss = { menuExpanded = false },
                    onOpenSettings = onOpenSettings,
                    onBackupProject = onBackupProject,
                    onExportProject = onExportProject,
                    onTogglePin = onTogglePin,
                    onDeleteClicked = { confirmDelete = true }
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.projects_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.projects_delete_message,
                        project.appName.ifBlank { project.workspaceName }
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteProject(project.scId)
                    }
                ) {
                    Text(stringResource(R.string.common_word_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.common_word_cancel))
                }
            }
        )
    }
}

@Composable
private fun ProjectIcon(project: ProjectSummary) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        AsyncImage(
            model = project.iconFile,
            contentDescription = null,
            placeholder = painterResource(R.drawable.default_icon),
            error = painterResource(R.drawable.default_icon),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Text(
            text = project.scId,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.54f))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            maxLines = 1
        )

        if (project.isPinned) {
            Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
            )
        }
    }
}

@Composable
private fun ProjectActionsMenu(
    expanded: Boolean,
    project: ProjectSummary,
    onDismiss: () -> Unit,
    onOpenSettings: (String) -> Unit,
    onBackupProject: (ProjectSummary) -> Unit,
    onExportProject: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteClicked: () -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.projects_action_settings)) },
            leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
            onClick = {
                onDismiss()
                onOpenSettings(project.scId)
            }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.projects_action_backup)) },
            leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
            onClick = {
                onDismiss()
                onBackupProject(project)
            }
        )
        DropdownMenuItem(
            text = {
                Text(
                    if (project.isPinned) {
                        stringResource(R.string.projects_action_unpin)
                    } else {
                        stringResource(R.string.projects_action_pin)
                    }
                )
            },
            leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
            onClick = {
                onDismiss()
                onTogglePin(project.scId)
            }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.projects_action_export_signed)) },
            leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
            onClick = {
                onDismiss()
                onExportProject(project.scId)
            }
        )
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text(stringResource(R.string.projects_delete_title), color = MaterialTheme.colorScheme.error) },
            leadingIcon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            onClick = {
                onDismiss()
                onDeleteClicked()
            }
        )
    }
}

@Composable
private fun EmptyProjectsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.UploadFile,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = stringResource(R.string.projects_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.projects_empty_summary),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortProjectsDialog(
    currentSortValue: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var sortByName by remember {
        mutableStateOf((currentSortValue and ProjectComparator.SORT_BY_NAME) == ProjectComparator.SORT_BY_NAME)
    }
    var ascending by remember {
        mutableStateOf((currentSortValue and ProjectComparator.SORT_ORDER_ASCENDING) == ProjectComparator.SORT_ORDER_ASCENDING)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.projects_sort_title)) },
        text = {
            Column {
                SortRadioRow(
                    selected = !sortByName,
                    text = stringResource(R.string.projects_sort_by_id),
                    onClick = { sortByName = false }
                )
                SortRadioRow(
                    selected = sortByName,
                    text = stringResource(R.string.projects_sort_by_name),
                    onClick = { sortByName = true }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                SortRadioRow(
                    selected = ascending,
                    text = stringResource(R.string.projects_sort_ascending),
                    onClick = { ascending = true }
                )
                SortRadioRow(
                    selected = !ascending,
                    text = stringResource(R.string.projects_sort_descending),
                    onClick = { ascending = false }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sortValue = (if (sortByName) ProjectComparator.SORT_BY_NAME else ProjectComparator.SORT_BY_ID) or
                            (if (ascending) ProjectComparator.SORT_ORDER_ASCENDING else ProjectComparator.SORT_ORDER_DESCENDING)
                    onSave(sortValue)
                }
            ) {
                Text(stringResource(R.string.common_word_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_word_cancel))
            }
        }
    )
}

@Composable
private fun SortRadioRow(
    selected: Boolean,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = text, modifier = Modifier.padding(start = 8.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun ProjectsScreenPreview() {
    SketchwareComposeTheme(dynamicColor = false) {
        ProjectsScreen(
            state = ProjectsUiState(
                isLoading = false,
                projects = listOf(
                    ProjectSummary(
                        scId = "601",
                        workspaceName = "InternalDemo",
                        appName = "Sketchware Pro Demo",
                        packageName = "com.example.demo",
                        versionName = "1.0",
                        versionCode = "1",
                        hasCustomIcon = false,
                        isPinned = true,
                        iconFile = null
                    ),
                    ProjectSummary(
                        scId = "602",
                        workspaceName = "ComposeLab",
                        appName = "Compose Lab",
                        packageName = "com.example.compose",
                        versionName = "1.3",
                        versionCode = "7",
                        hasCustomIcon = false,
                        isPinned = false,
                        iconFile = null
                    )
                )
            ),
            onRefresh = {},
            onRestoreProjects = {},
            onOpenProject = {},
            onOpenSettings = {},
            onBackupProject = {},
            onExportProject = {},
            onTogglePin = {},
            onDeleteProject = {},
            onSortChanged = {}
        )
    }
}
