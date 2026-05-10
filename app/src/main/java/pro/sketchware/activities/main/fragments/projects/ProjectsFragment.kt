package pro.sketchware.activities.main.fragments.projects

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.SearchView
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.viewModels
import a.a.a.DA
import com.besome.sketch.design.DesignActivity
import com.besome.sketch.export.ExportProjectActivity
import com.besome.sketch.projects.MyProjectSettingActivity
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.transition.MaterialFadeThrough
import dagger.hilt.android.AndroidEntryPoint
import dev.chrisbanes.insetter.Insetter
import mod.hey.studios.project.ProjectTracker
import mod.hey.studios.project.backup.BackupRestoreManager
import pro.sketchware.R
import pro.sketchware.activities.main.activities.MainActivity
import pro.sketchware.domain.projects.ProjectSummary
import pro.sketchware.presentation.projects.ProjectsScreen
import pro.sketchware.presentation.projects.ProjectsViewModel
import pro.sketchware.presentation.theme.SketchwareComposeTheme

@AndroidEntryPoint
class ProjectsFragment : DA() {
    private val viewModel: ProjectsViewModel by viewModels()
    private var composeView: ComposeView? = null
    private var projectsSearchView: SearchView? = null
    private var menuProvider: MenuProvider? = null

    @JvmField
    val openProjectSettings: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) {
                return@registerForActivityResult
            }

            val data = result.data ?: return@registerForActivityResult
            val scId = data.getStringExtra("sc_id").orEmpty()
            if (scId.isEmpty()) {
                return@registerForActivityResult
            }

            if (data.getBooleanExtra("is_new", false)) {
                toDesignActivity(scId)
            }
            viewModel.refreshAfterProjectChanged()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enterTransition = MaterialFadeThrough()
        returnTransition = MaterialFadeThrough()
        exitTransition = MaterialFadeThrough()
        reenterTransition = MaterialFadeThrough()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        parent: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).also { view ->
            composeView = view
            view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            view.setContent {
                val state by viewModel.uiState.collectAsState()

                LaunchedEffect(state.errorMessage) {
                    state.errorMessage?.let { message ->
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                        viewModel.clearError()
                    }
                }

                SketchwareComposeTheme {
                    ProjectsScreen(
                        state = state,
                        onRefresh = ::refreshProjectsList,
                        onRestoreProjects = ::restoreProject,
                        onOpenProject = ::toDesignActivity,
                        onOpenSettings = ::openProjectSettingsForUpdate,
                        onBackupProject = ::backupProject,
                        onExportProject = ::toExportProjectActivity,
                        onTogglePin = viewModel::togglePin,
                        onDeleteProject = viewModel::deleteProject,
                        onSortChanged = viewModel::updateSort
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val fab = requireActivity().findViewById<ExtendedFloatingActionButton>(R.id.create_new_project)
        fab.setOnClickListener { toProjectSettingsActivity() }
        Insetter.builder().margin(androidx.core.view.WindowInsetsCompat.Type.navigationBars()).applyToView(fab)

        viewModel.loadCachedProjects()
        composeView?.post { refreshProjectsList() }
        installMenuProvider()
    }

    override fun onDestroyView() {
        menuProvider?.let { requireActivity().removeMenuProvider(it) }
        projectsSearchView = null
        composeView = null
        super.onDestroyView()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        val provider = menuProvider ?: return
        if (activity == null) {
            return
        }

        if (hidden) {
            requireActivity().removeMenuProvider(provider)
        } else {
            requireActivity().removeMenuProvider(provider)
            requireActivity().addMenuProvider(provider)
        }
    }

    override fun b(requestCode: Int) = refreshProjectsList()

    override fun c(requestCode: Int) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${requireContext().packageName}")
        }
        startActivity(intent)
    }

    override fun c(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            true
        } else {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun d() {
        (activity as? MainActivity)?.s()
    }

    override fun e() {
        (activity as? MainActivity)?.s()
    }

    fun refreshProjectsList() {
        if (!isAdded) {
            return
        }

        if (!c()) {
            (activity as? MainActivity)?.s()
            return
        }

        viewModel.refreshProjects()
    }

    fun toDesignActivity(scId: String) {
        val intent = Intent(requireContext(), DesignActivity::class.java).apply {
            ProjectTracker.setScId(scId)
            putExtra("sc_id", scId)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        requireActivity().startActivity(intent)
    }

    fun toProjectSettingsActivity() {
        val intent = Intent(requireContext(), MyProjectSettingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        openProjectSettings.launch(intent)
    }

    fun restoreProject() {
        BackupRestoreManager(requireActivity(), this).restore()
    }

    private fun backupProject(project: ProjectSummary) {
        BackupRestoreManager(requireActivity()).backup(project.scId, project.workspaceName)
    }

    private fun toExportProjectActivity(scId: String) {
        val intent = Intent(requireContext(), ExportProjectActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("sc_id", scId)
        }
        startActivity(intent)
    }

    private fun openProjectSettingsForUpdate(scId: String) {
        val intent = Intent(requireContext(), MyProjectSettingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("sc_id", scId)
            putExtra("is_update", true)
        }
        openProjectSettings.launch(intent)
    }

    private fun installMenuProvider() {
        val provider = object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.projects_fragment_menu, menu)
                projectsSearchView = menu.findItem(R.id.searchProjects).actionView as? SearchView
                projectsSearchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextChange(query: String): Boolean {
                        viewModel.updateQuery(query)
                        return true
                    }

                    override fun onQueryTextSubmit(query: String): Boolean {
                        viewModel.updateQuery(query)
                        projectsSearchView?.clearFocus()
                        return true
                    }
                })
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean = false
        }

        menuProvider = provider
        requireActivity().addMenuProvider(provider)
    }
}
