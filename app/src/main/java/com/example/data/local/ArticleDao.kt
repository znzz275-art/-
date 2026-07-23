package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query("SELECT * FROM articles ORDER BY timestamp DESC")
    fun getAllArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :articleId LIMIT 1")
    suspend fun getArticleById(articleId: Long): ArticleEntity?

    @Query("SELECT * FROM articles WHERE id = :articleId LIMIT 1")
    fun getArticleFlowById(articleId: Long): Flow<ArticleEntity?>

    @Query("SELECT * FROM articles WHERE userId = :userId ORDER BY timestamp DESC")
    fun getArticlesByUserId(userId: Long): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE category = :category ORDER BY timestamp DESC")
    fun getArticlesByCategory(category: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchArticles(query: String): Flow<List<ArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: ArticleEntity): Long

    @Update
    suspend fun updateArticle(article: ArticleEntity)

    @Query("DELETE FROM articles WHERE id = :articleId")
    suspend fun deleteArticleById(articleId: Long)

    @Query("UPDATE articles SET likesCount = likesCount + 1 WHERE id = :articleId")
    suspend fun incrementLikes(articleId: Long)

    @Query("UPDATE articles SET viewsCount = viewsCount + 1 WHERE id = :articleId")
    suspend fun incrementViews(articleId: Long)

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getArticlesCount(): Int
}
