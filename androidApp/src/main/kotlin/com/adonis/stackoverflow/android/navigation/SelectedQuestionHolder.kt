package com.adonis.stackoverflow.android.navigation

import com.adonis.stackoverflow.domain.model.Question

object SelectedQuestionHolder {
    private var question: Question? = null

    fun set(question: Question) {
        this.question = question
    }

    fun get(): Question? = question

    fun clear() {
        question = null
    }
}
