package com.inls.data.model

/**
 * Data class representing a frequently asked question (FAQ)
 */
data class Faq(
    val faqId: String,
    val question: String,
    val answer: String,
    val category: String,
    val order: Int
)
