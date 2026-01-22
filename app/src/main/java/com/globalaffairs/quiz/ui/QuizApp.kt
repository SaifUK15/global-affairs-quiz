package com.globalaffairs.quiz.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.globalaffairs.quiz.ui.screens.QuizScreen
import com.globalaffairs.quiz.ui.screens.ResultScreen
import com.globalaffairs.quiz.ui.screens.StartScreen
import com.globalaffairs.quiz.viewmodel.QuizViewModel

@Composable
fun QuizApp() {
    val navController = rememberNavController()
    val viewModel: QuizViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(navController = navController, startDestination = "start") {
        composable("start") {
            StartScreen(
                onStartQuiz = { category ->
                    viewModel.filterByCategory(category)
                    viewModel.startQuiz()
                    navController.navigate("quiz")
                }
            )
        }
        composable("quiz") {
            QuizScreen(
                uiState = uiState,
                onOptionSelected = viewModel::selectOption,
                onNext = viewModel::nextQuestion,
                onPrevious = viewModel::previousQuestion,
                onJumpTo = viewModel::jumpToQuestion,
                onMarkReview = viewModel::toggleMarkForReview,
                onSubmit = {
                    viewModel.submitQuiz()
                    navController.navigate("result") {
                        popUpTo("start") { inclusive = false }
                    }
                },
                onClearResponse = viewModel::clearResponse
            )
        }
        composable("result") {
            ResultScreen(
                uiState = uiState,
                onRetake = {
                    viewModel.retakeQuiz()
                    navController.navigate("start") {
                        popUpTo("start") { inclusive = true }
                    }
                }
            )
        }
    }
}
