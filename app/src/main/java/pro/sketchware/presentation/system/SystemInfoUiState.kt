package pro.sketchware.presentation.system

import pro.sketchware.domain.system.DeviceInfo

data class SystemInfoUiState(
    val isLoading: Boolean = true,
    val deviceInfo: DeviceInfo? = null
)
