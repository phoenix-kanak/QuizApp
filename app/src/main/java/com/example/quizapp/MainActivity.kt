package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.quizapp.data.QuizRepository
import com.example.quizapp.ui.screen.QuizApp
import com.example.quizapp.ui.state.QuizUiState
import com.example.quizapp.ui.state.QuizViewModel
import com.example.quizapp.ui.theme.QuizAppTheme

class MainActivity : ComponentActivity() {

    private val viewModel: QuizViewModel by viewModels {
        QuizViewModel.factory(QuizRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizAppTheme {
                QuizApp(viewModel)
            }
        }
    }
}
