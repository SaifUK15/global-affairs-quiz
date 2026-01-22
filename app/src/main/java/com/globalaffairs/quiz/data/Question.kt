package com.globalaffairs.quiz.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class representing a quiz question
 */
@Parcelize
data class Question(
    val id: Int,
    val category: String,
    val difficulty: String,
    val question: String,
    val options: List<String>,
    val correct: Int,
    val explanation: String
) : Parcelable

/**
 * Enum for question difficulty levels
 */
enum class Difficulty {
    EASY, MEDIUM, HARD
}

/**
 * Enum for quiz categories
 */
enum class Category(val id: String, val displayName: String) {
    ALL("all", "All Questions"),
    SYRIA("syria", "Syria Transition"),
    VENEZUELA("venezuela", "Venezuela Operations"),
    IRAN("iran", "Iranian Protests"),
    GAZA("gaza", "Gaza Peace Process"),
    PAKISTAN("pakistan", "Pakistan Global Role"),
    SUMMITS("summits", "International Summits"),
    ECONOMIC("economic", "Economic Warfare"),
    CONFLICTS("conflicts", "Ongoing Conflicts"),
    REGIONAL("regional", "Regional Developments"),
    CLIMATE("climate", "Climate & Technology"),
    DETAILS("details", "Dates & Details");

    companion object {
        fun fromId(id: String): Category {
            return values().find { it.id == id } ?: ALL
        }
    }
}
