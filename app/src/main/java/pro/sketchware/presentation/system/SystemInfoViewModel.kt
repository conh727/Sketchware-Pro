package pro.sketchware.presentation.system

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pro.sketchware.core.coroutines.DispatcherProvider
import pro.sketchware.domain.system.GetDeviceInfoUseCase

@HiltViewModel
class SystemInfoViewModel @Inject constructor(
    private val getDeviceInfo: GetDeviceInfoUseCase,
    private val dispatchers: DispatcherProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(SystemInfoUiState())
    val uiState: StateFlow<SystemInfoUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch(dispatchers.default) {
            _uiState.value = SystemInfoUiState(
                isLoading = false,
                deviceInfo = getDeviceInfo()
            )
        }
    }
}
