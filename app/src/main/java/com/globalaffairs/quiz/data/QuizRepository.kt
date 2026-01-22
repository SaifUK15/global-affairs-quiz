package com.globalaffairs.quiz.data

/**
 * Repository for accessing quiz data
 */
class QuizRepository {

    /**
     * Get all questions
     */
    fun getAllQuestions(): List<Question> {
        return QuestionData.questions
    }

    /**
     * Get questions filtered by category
     */
    fun getQuestionsByCategory(categoryId: String): List<Question> {
        if (categoryId == Category.ALL.id) {
            return getAllQuestions()
        }
        return QuestionData.questions.filter { it.category == categoryId }
    }

    /**
     * Get a specific question by ID
     */
    fun getQuestionById(id: Int): Question? {
        return QuestionData.questions.find { it.id == id }
    }

    /**
     * Get total question count
     */
    fun getQuestionCount(): Int {
        return QuestionData.questions.size
    }
}
