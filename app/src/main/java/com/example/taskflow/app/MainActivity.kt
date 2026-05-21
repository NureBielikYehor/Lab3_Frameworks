package com.example.taskflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.taskflow.core.designsystem.theme.TaskFlowTheme
import com.example.taskflow.core.navigation.TaskFlowApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaskFlowTheme {
                TaskFlowApp()
            }
        }
    }
}
