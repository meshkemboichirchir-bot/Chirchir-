package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.auth.AdminAuthManager
import com.example.data.local.StudioDatabase
import com.example.data.repository.StudioRepository
import com.example.ui.CreativeEmpireApp
import com.example.ui.StudioViewModel
import com.example.ui.theme.CreativeEmpireTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = StudioDatabase.getInstance(applicationContext)
        val repository = StudioRepository(db.studioDao())
        val authManager = AdminAuthManager(applicationContext)

        setContent {
            CreativeEmpireTheme {
                val studioViewModel: StudioViewModel = viewModel(
                    factory = StudioViewModel.Factory(repository, authManager)
                )
                CreativeEmpireApp(viewModel = studioViewModel)
            }
        }
    }
}
