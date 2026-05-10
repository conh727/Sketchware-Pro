package pro.sketchware.presentation.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pro.sketchware.data.projects.SketchwareProjectRepository
import javax.inject.Inject

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    private val repository: SketchwareProjectRepository
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(
        ProjectsUiState(sortValue = repository.getSortValue())
    )

    val uiState: StateFlow<ProjectsUiState> = mutableUiState

    fun loadCachedProjects() {
        viewModelScope.launch {
            runCatching { repository.loadCachedProjects() }
                .onSuccess { projects ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = projects.isEmpty(),
                            projects = projects,
                            sortValue = repository.getSortValue(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun refreshProjects() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isRefreshing = true) }
            runCatching { repository.refreshProjects() }
                .onSuccess { projects ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            projects = projects,
                            sortValue = repository.getSortValue(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    mutableUiState.update { it.copy(isLoading = false, isRefreshing = false) }
                    showError(throwable)
                }
        }
    }

    fun refreshAfterProjectChanged() {
        viewModelScope.launch {
            runCatching { repository.refreshAfterProjectChanged() }
                .onSuccess { projects ->
                    mutableUiState.update {
                        it.copy(projects = projects, sortValue = repository.getSortValue())
                    }
                }
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun deleteProject(scId: String) {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isRefreshing = true) }
            runCatching { repository.deleteProject(scId) }
                .onSuccess { projects ->
                    mutableUiState.update {
                        it.copy(isRefreshing = false, projects = projects, errorMessage = null)
                    }
                }
                .onFailure { throwable ->
                    mutableUiState.update { it.copy(isRefreshing = false) }
                    showError(throwable)
                }
        }
    }

    fun togglePin(scId: String) {
        viewModelScope.launch {
            runCatching { repository.togglePin(scId) }
                .onSuccess { projects ->
                    mutableUiState.update {
                        it.copy(projects = projects, sortValue = repository.getSortValue())
                    }
                }
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun updateSort(sortValue: Int) {
        viewModelScope.launch {
            runCatching { repository.updateSort(sortValue) }
                .onSuccess { projects ->
                    mutableUiState.update {
                        it.copy(projects = projects, sortValue = repository.getSortValue())
                    }
                }
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun updateQuery(query: String) {
        mutableUiState.update { it.copy(query = query) }
    }

    fun clearError() {
        mutableUiState.update { it.copy(errorMessage = null) }
    }

    private fun showError(throwable: Throwable) {
        mutableUiState.update {
            it.copy(errorMessage = throwable.message ?: throwable.javaClass.simpleName)
        }
    }
}
