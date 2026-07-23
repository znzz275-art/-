package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val user: UserEntity, val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSavedSession()
    }

    fun checkSavedSession() {
        viewModelScope.launch {
            val savedId = sessionManager.currentUserId.value
            if (savedId != null) {
                val user = authRepository.getUserById(savedId)
                if (user != null) {
                    _currentUser.value = user
                } else {
                    sessionManager.clearSession()
                }
            }
        }
    }

    fun register(
        fullName: String,
        username: String,
        email: String,
        password: String,
        badgeTitle: String,
        bio: String
    ) {
        if (fullName.isBlank() || username.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("يرجى ملء كافة الحقول المطلوبة")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.registerUser(
                fullName = fullName.trim(),
                username = username.trim().lowercase(),
                email = email.trim().lowercase(),
                passwordHash = password,
                badgeTitle = if (badgeTitle.isBlank()) "صحفي بالقلعة البيضاء" else badgeTitle,
                bio = if (bio.isBlank()) "كاتب ومتابع لأخبار نادي الزمالك الملكي." else bio
            )

            result.fold(
                onSuccess = { newUser ->
                    sessionManager.saveUserSession(newUser.id)
                    _currentUser.value = newUser
                    _uiState.value = AuthUiState.Success(newUser, "تم إنشاء الحساب بنجاح!")
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "حدث خطأ أثناء إنشاء الحساب")
                }
            )
        }
    }

    fun login(usernameOrEmail: String, password: String) {
        if (usernameOrEmail.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("يرجى أدخال اسم المستخدم وكلمة المرور")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.loginUser(
                usernameOrEmail = usernameOrEmail.trim().lowercase(),
                passwordHash = password
            )

            result.fold(
                onSuccess = { user ->
                    sessionManager.saveUserSession(user.id)
                    _currentUser.value = user
                    _uiState.value = AuthUiState.Success(user, "مرحباً بك مجدداً يا زملكاوي!")
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "بيانات الدخول غير صحيحة")
                }
            )
        }
    }

    fun logout() {
        sessionManager.clearSession()
        _currentUser.value = null
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
