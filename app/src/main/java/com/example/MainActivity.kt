package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.KisiDatabase
import com.example.data.KisiRepository
import com.example.ui.KisiScreen
import com.example.ui.KisiViewModel
import com.example.ui.KisiViewModelFactory
import com.example.ui.theme.KisiShopeeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    )

    val database = KisiDatabase.getInstance(applicationContext)
    val repository = KisiRepository(database.kisiDao(), applicationContext)
    val viewModel =
      ViewModelProvider(this, KisiViewModelFactory(repository))[KisiViewModel::class.java]

    setContent {
      KisiShopeeTheme {
        KisiScreen(viewModel = viewModel)
      }
    }
  }
}
