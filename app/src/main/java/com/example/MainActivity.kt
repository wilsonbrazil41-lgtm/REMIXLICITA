package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.LicitaAppContent
import com.example.ui.LicitaViewModel
import com.example.ui.LicitaViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val viewModel: LicitaViewModel by viewModels {
                LicitaViewModelFactory(application)
            }
            
            MyApplicationTheme {
                LicitaAppContent(viewModel = viewModel)
            }
        }
    }
}
