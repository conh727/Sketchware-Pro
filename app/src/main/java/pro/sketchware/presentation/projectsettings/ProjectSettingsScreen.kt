package pro.sketchware.presentation.projectsettings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pro.sketchware.R
import pro.sketchware.presentation.theme.SketchwareComposeTheme

@Composable
fun ProjectSettingsScreen(
    state: ProjectSettingsUiState,
    onProjectNameChanged: (String) -> Unit,
    onAppNameChanged: (String) -> Unit,
    onPackageNameChanged: (String) -> Unit,
    onVersionCodeChanged: (String) -> Unit,
    onVersionNameChanged: (String) -> Unit,
    onThemeColorClick: (ProjectThemeColor) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.project_settings_title),
            style = MaterialTheme.typography.headlineSmall
        )

        ElevatedCard(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.projectName,
                    onValueChange = onProjectNameChanged,
                    label = { Text(stringResource(R.string.project_settings_project_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.appName,
                    onValueChange = onAppNameChanged,
                    label = { Text(stringResource(R.string.project_settings_app_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.packageName,
                    onValueChange = onPackageNameChanged,
                    label = { Text(stringResource(R.string.project_settings_package_name)) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        ElevatedCard(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = stringResource(R.string.project_settings_version), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.versionCode,
                        onValueChange = onVersionCodeChanged,
                        label = { Text(stringResource(R.string.project_settings_version_code)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state.versionName,
                        onValueChange = onVersionNameChanged,
                        label = { Text(stringResource(R.string.project_settings_version_name)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        ElevatedCard(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ColorLens, contentDescription = null)
                    Text(
                        text = stringResource(R.string.project_settings_theme_colors),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.themeColors.forEach { color ->
                        AssistChip(
                            onClick = { onThemeColorClick(color) },
                            label = { Text(color.label) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(color.color)
                                )
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Icon(Icons.Default.Close, contentDescription = null)
                Text(text = stringResource(R.string.common_word_cancel), modifier = Modifier.padding(start = 6.dp))
            }
            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Text(
                    text = if (state.isSaving) {
                        stringResource(R.string.project_settings_saving)
                    } else {
                        stringResource(R.string.common_word_save)
                    },
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProjectSettingsScreenPreview() {
    SketchwareComposeTheme(dynamicColor = false) {
        ProjectSettingsScreen(
            state = ProjectSettingsUiState(
                projectName = "ComposeLab",
                appName = "Compose Lab",
                packageName = "com.example.composelab",
                versionCode = "7",
                versionName = "1.3"
            ),
            onProjectNameChanged = {},
            onAppNameChanged = {},
            onPackageNameChanged = {},
            onVersionCodeChanged = {},
            onVersionNameChanged = {},
            onThemeColorClick = {},
            onCancel = {},
            onSave = {}
        )
    }
}
