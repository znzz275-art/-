package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdEntity
import com.example.data.local.ArticleEntity
import com.example.data.local.NewsRepository
import com.example.data.local.UserEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface PublishUiState {
    data object Idle : PublishUiState
    data object Publishing : PublishUiState
    data class Success(val articleId: Long) : PublishUiState
    data class Error(val message: String) : PublishUiState
}

class NewsViewModel(private val repository: NewsRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val articlesList: StateFlow<List<ArticleEntity>> = _selectedCategory
        .flatMapLatest { category ->
            if (category == "الكل") {
                repository.allArticles
            } else {
                repository.getArticlesByCategory(category)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentArticleAd = MutableStateFlow<AdEntity?>(null)
    val currentArticleAd: StateFlow<AdEntity?> = _currentArticleAd.asStateFlow()

    private val _publishUiState = MutableStateFlow<PublishUiState>(PublishUiState.Idle)
    val publishUiState: StateFlow<PublishUiState> = _publishUiState.asStateFlow()

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getArticlesByUserId(userId: Long): Flow<List<ArticleEntity>> {
        return repository.getArticlesByUserId(userId)
    }

    fun loadAdForArticle() {
        viewModelScope.launch {
            _currentArticleAd.value = repository.getRandomAd()
        }
    }

    fun incrementArticleViews(articleId: Long) {
        viewModelScope.launch {
            repository.incrementViews(articleId)
        }
    }

    fun likeArticle(articleId: Long) {
        viewModelScope.launch {
            repository.incrementLikes(articleId)
        }
    }

    fun getArticleFlow(articleId: Long) = repository.getArticleFlowById(articleId)

    fun publishNewsArticle(
        currentUser: UserEntity?,
        title: String,
        category: String,
        imageUri: String,
        content: String,
        customDate: String?,
        customTime: String?
    ) {
        if (currentUser == null) {
            _publishUiState.value = PublishUiState.Error("يجب تسجيل الدخول بنشر خبر باسمك وحسابك الخاص")
            return
        }

        if (title.isBlank()) {
            _publishUiState.value = PublishUiState.Error("يرجى إدخال عنوان الخبر")
            return
        }

        if (content.isBlank()) {
            _publishUiState.value = PublishUiState.Error("يرجى كتابة نص المقالة كاملاً")
            return
        }

        if (imageUri.isBlank()) {
            _publishUiState.value = PublishUiState.Error("يرجى اختيار صورة المقالة")
            return
        }

        viewModelScope.launch {
            _publishUiState.value = PublishUiState.Publishing

            val now = Date()
            val arabicLocale = Locale("ar")
            val defaultDateFormat = SimpleDateFormat("EEEE d MMMM yyyy", arabicLocale)
            val defaultTimeFormat = SimpleDateFormat("hh:mm a", arabicLocale)

            val dateFormatted: String = if (!customDate.isNullOrBlank()) customDate!! else defaultDateFormat.format(now)
            val timeFormatted: String = if (!customTime.isNullOrBlank()) customTime!! else defaultTimeFormat.format(now)

            try {
                val newArticleId = repository.publishArticle(
                    userId = currentUser.id,
                    authorName = currentUser.fullName,
                    authorAvatarUrl = currentUser.avatarUrl,
                    authorBadge = currentUser.badgeTitle,
                    title = title.trim(),
                    category = category.ifBlank { "الفريق الأول" },
                    imageUri = imageUri,
                    content = content.trim(),
                    dateFormatted = dateFormatted,
                    timeFormatted = timeFormatted
                )
                _publishUiState.value = PublishUiState.Success(newArticleId)
            } catch (e: Exception) {
                _publishUiState.value = PublishUiState.Error("فشل نشر الخبر: ${e.message}")
            }
        }
    }

    fun resetPublishState() {
        _publishUiState.value = PublishUiState.Idle
    }
}
