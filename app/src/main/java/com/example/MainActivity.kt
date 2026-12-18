package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.StaticContentRepository
import com.example.data.local.UkuxDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.UkuxRepository
import com.example.ui.UkuxApp
import com.example.ui.UkuxViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = UkuxDatabase.getInstance(applicationContext)
        val preferencesRepository = UserPreferencesRepository(applicationContext)
        val staticContentRepository = StaticContentRepository(applicationContext)
        val repository = UkuxRepository(
            database = database,
            preferencesRepository = preferencesRepository,
            staticContentRepository = staticContentRepository
        )
        val viewModel = ViewModelProvider(
            this,
            UkuxViewModel.Factory(repository)
        )[UkuxViewModel::class.java]

        setContent {
            UkuxApp(viewModel = viewModel)
        }
    }
}
