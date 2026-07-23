package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val authorName: String,
    val authorAvatarUrl: String = "",
    val authorBadge: String = "صحفي معتمد",
    val title: String,
    val category: String = "الفريق الأول",
    val imageUri: String,
    val content: String,
    val publishedDateFormatted: String,
    val publishedTimeFormatted: String,
    val timestamp: Long = System.currentTimeMillis(),
    val viewsCount: Int = 120,
    val likesCount: Int = 15,
    val isPinned: Boolean = false,
    val adTitleOverride: String? = null,
    val adImageOverride: String? = null
)
