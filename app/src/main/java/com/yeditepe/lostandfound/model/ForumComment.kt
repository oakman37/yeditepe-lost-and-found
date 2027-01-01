package com.yeditepe.lostandfound.model

data class ForumComment(
    val id: String,
    val authorName: String,
    val authorInitials: String,
    val isOwnerBadge: Boolean = false,
    val timeAgo: String,
    val message: String
)
