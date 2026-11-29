package com.adonis.stackoverflow.android

import com.adonis.stackoverflow.domain.model.Question

object QuestionCache {
    private var cachedQuestion: Question? = null
    
    fun put(question: Question) {
        cachedQuestion = question
    }
    
    fun get(questionId: Int): Question? {
        return cachedQuestion?.takeIf { it.id == questionId }
    }
    
    fun clear() {
        cachedQuestion = null
    }
}
