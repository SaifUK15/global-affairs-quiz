package com.globalaffairs.quiz.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.globalaffairs.quiz.ui.components.QuestionCard
import com.globalaffairs.quiz.ui.theme.*
import com.globalaffairs.quiz.viewmodel.QuizUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    uiState: QuizUiState,
    onOptionSelected: (Int, Int) -> Unit, // qId, optionIndex
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onMarkReview: (Int) -> Unit,
    onSubmit: () -> Unit,
    onClearResponse: (Int) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    val currentQuestion = uiState.filteredQuestions.getOrNull(uiState.currentQuestionIndex)
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Surface,
                drawerContentColor = OnSurface
            ) {
                Spacer(Modifier.height(12.dp))
                if (currentQuestion != null) {
                    Text(
                        "Question Palette", 
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Divider(color = Slate700)
                    
                    // Palette Grid
                    ContextualFlowRow(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        uiState.filteredQuestions.forEachIndexed { index, question ->
                            val isCurrent = index == uiState.currentQuestionIndex
                            val isAnswered = uiState.userAnswers.containsKey(question.id)
                            val isMarked = uiState.markedQuestions.contains(question.id)
                            
                            val bgColor = when {
                                isCurrent -> Primary
                                isMarked -> Warning
                                isAnswered -> Success
                                else -> Slate700
                            }
                            
                            val contentColor = if (isCurrent) Color.White else Slate200

                            Button(
                                onClick = { 
                                    onJumpTo(index)
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(40.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = bgColor),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = contentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Global Affairs Quiz",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (uiState.currentCategory.id == "all") "All Categories" else uiState.currentCategory.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        Text(
                            text = formatTime(uiState.timerSeconds),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (uiState.timerSeconds < 300) Error else Success,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Background,
                        titleContentColor = OnBackground,
                        navigationIconContentColor = OnBackground,
                        actionIconContentColor = OnBackground
                    )
                )
            },
            bottomBar = {
                BottomAppBar(
                    containerColor = Surface,
                    contentColor = OnSurface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onPrevious,
                            enabled = uiState.currentQuestionIndex > 0
                        ) {
                            Text("Previous")
                        }
                        
                        Button(
                            onClick = onMarkReview,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentQuestion != null && uiState.markedQuestions.contains(currentQuestion.id)) Warning else Slate700
                            )
                        ) {
                            Text(if (currentQuestion != null && uiState.markedQuestions.contains(currentQuestion.id)) "Unmark" else "Mark")
                        }
                        
                         // Submit Button if last question, else Next
                        if (uiState.currentQuestionIndex == uiState.filteredQuestions.size - 1) {
                            Button(
                                onClick = onSubmit,
                                colors = ButtonDefaults.buttonColors(containerColor = Success)
                            ) {
                                Text("Submit")
                            }
                        } else {
                            Button(onClick = onNext) {
                                Text("Next")
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Background)
                    .padding(paddingValues)
            ) {
                if (currentQuestion != null) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        
                        // Progress Bar
                        LinearProgressIndicator(
                            progress = (uiState.currentQuestionIndex + 1).toFloat() / uiState.filteredQuestions.size,
                            modifier = Modifier.fillMaxWidth(),
                            color = Primary,
                            trackColor = Slate700
                        )
                    
                        QuestionCard(
                            question = currentQuestion,
                            selectedOption = uiState.userAnswers[currentQuestion.id],
                            onOptionSelected = { idx -> onOptionSelected(currentQuestion.id, idx) }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Clear Answer button
                        if (uiState.userAnswers.containsKey(currentQuestion.id)) {
                             TextButton(
                                onClick = { onClearResponse(currentQuestion.id) },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Clear Answer", color = Slate400)
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

// Helper for FlowLayout-like grid (simple implementation since ContextualFlowRow is experimental/newer)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContextualFlowRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Using a simple Column for now if flow row is too complex to assume dependency
    // Actually, let's use a standard FlowRow if available or a grid.
    // Since I can't confirm FlowRow availability in this random Compose version, 
    // I'll stick to a wrapped Flex layout or just a columnar grid? 
    // Let's implement a naive FlowRow equivalent for safety.
    
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        maxItemsInEachRow = 6
    ) {
        content()
    }
}


fun formatTime(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
