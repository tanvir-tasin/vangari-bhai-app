package com.vangaribhai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vangaribhai.app.ui.VangariBhaiApp
import com.vangaribhai.app.ui.theme.VangariBhaiTheme
import com.vangaribhai.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
            VangariBhaiTheme {
                VangariBhaiApp(viewModel = viewModel)
            }
        }
    }
}

