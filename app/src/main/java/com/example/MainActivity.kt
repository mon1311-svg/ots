package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.WorkOrderRepository
import com.example.ui.TallerOpsApp
import com.example.ui.WorkOrdersViewModel
import com.example.ui.theme.TallerOpsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = WorkOrderRepository(database.workOrderDao())

        setContent {
            TallerOpsTheme {
                val viewModel: WorkOrdersViewModel = viewModel(
                    factory = WorkOrdersViewModel.Factory(repository)
                )
                TallerOpsApp(viewModel = viewModel)
            }
        }
    }
}
