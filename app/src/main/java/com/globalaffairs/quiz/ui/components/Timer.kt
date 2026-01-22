package com.globalaffairs.quiz.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.globalaffairs.quiz.ui.theme.Error
import com.globalaffairs.quiz.ui.theme.Success
import com.globalaffairs.quiz.ui.theme.Warning
import java.util.Locale

@Composable
fun Timer(
    secondsRemaining: Long,
    modifier: Modifier = Modifier
) {
    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60
    
    val timeString = String.format(Locale.US, "%02d:%02d", minutes, seconds)
    
    // Color logic
    val timerColor = when {
        secondsRemaining < 60 -> Error // < 1 minute
        secondsRemaining < 300 -> Warning // < 5 minutes
        else -> Success
    }
    
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = timeString,
            style = MaterialTheme.typography.headlineMedium, // Use monospace if available/configured
            color = timerColor,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )
    }
}
