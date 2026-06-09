package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.database.SbxDatabase
import com.example.data.repository.SbxRepository
import com.example.ui.SbxViewModel
import com.example.ui.SbxViewModelFactory
import com.example.ui.screens.SbxAppContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize local Room DB and repository
        val database = SbxDatabase.getDatabase(this)
        val repository = SbxRepository(database.sbxDao())
        
        // Instantiate stateful ViewModel utilizing modern custom provider
        val viewModel: SbxViewModel by viewModels {
            SbxViewModelFactory(repository)
        }
        
        enableEdgeToEdge()
        
        setContent {
            SbxAppContainer(viewModel = viewModel)
        }
    }
}
