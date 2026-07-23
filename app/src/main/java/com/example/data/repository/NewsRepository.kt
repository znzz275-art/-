package com.example.data.local

import android.content.Context
import com.example.data.local.AdEntity
import com.example.data.local.ArticleDao
import com.example.data.local.ArticleEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

class NewsRepository(
    private val articleDao: ArticleDao,
    private val userDao: UserDao,
    private val adDao: AdDao
) {
    val allArticles: Flow<List<ArticleEntity>> = articleDao.getAllArticles()

    fun getArticlesByCategory(category: String): Flow<List<ArticleEntity>> {
        return if (category == "الكل") {
            articleDao.getAllArticles()
        } else {
            articleDao.getArticlesByCategory(category)
        }
    }

    fun getArticlesByUserId(userId: Long): Flow<List<ArticleEntity>> {
        return articleDao.getArticlesByUserId(userId)
    }

    fun searchArticles(query: String): Flow<List<ArticleEntity>> {
        return articleDao.searchArticles(query)
    }

    fun getArticleFlowById(articleId: Long): Flow<ArticleEntity?> {
        return articleDao.getArticleFlowById(articleId)
    }

    suspend fun getArticleById(articleId: Long): ArticleEntity? {
        return articleDao.getArticleById(articleId)
    }

    suspend fun publishArticle(
        userId: Long,
        authorName: String,
        authorAvatarUrl: String,
        authorBadge: String,
        title: String,
        category: String,
        imageUri: String,
        content: String,
        dateFormatted: String,
        timeFormatted: String
    ): Long {
        val article = ArticleEntity(
            userId = userId,
            authorName = authorName,
            authorAvatarUrl = authorAvatarUrl,
            authorBadge = authorBadge,
            title = title,
            category = category,
            imageUri = imageUri,
            content = content,
            publishedDateFormatted = dateFormatted,
            publishedTimeFormatted = timeFormatted,
            timestamp = System.currentTimeMillis()
        )
        return articleDao.insertArticle(article)
    }

    suspend fun incrementLikes(articleId: Long) {
        articleDao.incrementLikes(articleId)
    }

    suspend fun incrementViews(articleId: Long) {
        articleDao.incrementViews(articleId)
    }

    suspend fun deleteArticle(articleId: Long) {
        articleDao.deleteArticleById(articleId)
    }

    suspend fun getRandomAd(): AdEntity? {
        return adDao.getRandomAd()
    }
}
