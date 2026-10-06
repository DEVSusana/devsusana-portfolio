package com.devsusana.portfolio.models

/**
 * Metadata representation for a Markdown blog post.
 */
data class BlogPostMetadata(
    val title: String,
    val slug: String,
    val date: String,
    val author: String,
    val description: String,
    val tags: List<String>,
    val imagePath: String,
    val readingTimeMinutes: Int = 5
)
