package com.example.tasks_lab9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface { TasksApp() }
            }
        }
    }
}

@Composable
private fun TasksApp() {
    Text("Задачи")
}

@Preview(showBackground = true)
@Composable
private fun TasksPreview() {
    MaterialTheme { TasksApp() }
}
