package pro.sketchware.presentation.system

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pro.sketchware.R

@Composable
fun SystemInfoRoute(
    viewModel: SystemInfoViewModel,
    onNavigateUp: () -> Unit,
    onOpenDeveloperOptions: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SystemInfoScreen(
        uiState = uiState,
        onNavigateUp = onNavigateUp,
        onOpenDeveloperOptions = onOpenDeveloperOptions
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemInfoScreen(
    uiState: SystemInfoUiState,
    onNavigateUp: () -> Unit,
    onOpenDeveloperOptions: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.program_information_title_system_information))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_word_goback)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        val info = uiState.deviceInfo
        if (uiState.isLoading || info == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    SystemInfoItem(title = "API level", value = info.apiLevel)
                }
                item {
                    SystemInfoItem(
                        title = stringResource(R.string.system_information_title_android_version),
                        value = info.androidVersion
                    )
                }
                item {
                    SystemInfoItem(
                        title = stringResource(R.string.system_information_system_resolution),
                        value = info.screenResolution
                    )
                }
                item {
                    SystemInfoItem(
                        title = stringResource(R.string.system_information_dpi),
                        value = info.screenDpi
                    )
                }
                item {
                    SystemInfoItem(
                        title = stringResource(R.string.system_information_model_name),
                        value = info.modelName
                    )
                }
                item {
                    ListItem(
                        modifier = Modifier.clickable(onClick = onOpenDeveloperOptions),
                        headlineContent = {
                            Text(text = stringResource(R.string.system_information_developer_options))
                        },
                        trailingContent = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemInfoItem(
    title: String,
    value: String
) {
    ListItem(
        headlineContent = { Text(text = title) },
        supportingContent = { Text(text = value) }
    )
    HorizontalDivider()
}
