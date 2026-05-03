package com.besome.sketch.help

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.besome.sketch.lib.base.BaseAppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import pro.sketchware.presentation.system.SystemInfoRoute
import pro.sketchware.presentation.system.SystemInfoViewModel
import pro.sketchware.presentation.theme.SketchwareComposeTheme

@AndroidEntryPoint
class SystemInfoActivity : BaseAppCompatActivity() {

    private val viewModel: SystemInfoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdgeNoContrast()
        super.onCreate(savedInstanceState)

        setContent {
            SketchwareComposeTheme {
                SystemInfoRoute(
                    viewModel = viewModel,
                    onNavigateUp = ::finish,
                    onOpenDeveloperOptions = ::openDeveloperOptions
                )
            }
        }
    }

    private fun openDeveloperOptions() {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            // Some OEM builds hide this panel.
        }
    }
}
