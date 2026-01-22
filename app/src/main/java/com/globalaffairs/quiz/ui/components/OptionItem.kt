package com.globalaffairs.quiz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.globalaffairs.quiz.ui.theme.Background
import com.globalaffairs.quiz.ui.theme.Error
import com.globalaffairs.quiz.ui.theme.Indigo400
import com.globalaffairs.quiz.ui.theme.Indigo500
import com.globalaffairs.quiz.ui.theme.Indigo600
import com.globalaffairs.quiz.ui.theme.Primary
import com.globalaffairs.quiz.ui.theme.Purple500
import com.globalaffairs.quiz.ui.theme.Slate700
import com.globalaffairs.quiz.ui.theme.Slate800
import com.globalaffairs.quiz.ui.theme.Success

@Composable
fun OptionItem(
    text: String,
    index: Int,
    isSelected: Boolean,
    isCorrect: Boolean = false,
    isIncorrect: Boolean = false,
    onClick: () -> Unit
) {
    // Determine styles based on state
    val borderColor = when {
        isCorrect -> Success
        isIncorrect -> Error
        isSelected -> Primary
        else -> Slate700
    }
    
    val backgroundBrush = when {
        isCorrect -> Brush.linearGradient(listOf(Success.copy(alpha = 0.2f), Success.copy(alpha = 0.1f)))
        isIncorrect -> Brush.linearGradient(listOf(Error.copy(alpha = 0.2f), Error.copy(alpha = 0.1f)))
        isSelected -> Brush.linearGradient(listOf(Indigo500.copy(alpha = 0.2f), Purple500.copy(alpha = 0.2f)))
        else -> Brush.linearGradient(listOf(Slate800, Slate800))
    }
    
    val borderAlpha = if (isSelected || isCorrect || isIncorrect) 1f else 0.5f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundBrush)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor.copy(alpha = borderAlpha),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Option Label (A, B, C, D)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) Primary else Slate700),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ('A' + index).toString(),
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) Color.White else Indigo400
            )
        }
        
        // Option Text
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
