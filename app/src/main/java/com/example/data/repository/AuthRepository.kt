package com.example.data.repository

import com.example.data.local.UserDao
import com.example.data.local.UserEntity

class AuthRepository(private val userDao: UserDao) {

    suspend fun getUserByUsername(username: String): UserEntity? {
        return userDao.getUserByUsername(username)
    }

    suspend fun registerUser(
        fullName: String,
        username: String,
        email: String,
        passwordHash: String,
        badgeTitle: String = "صحفي بالقلعة البيضاء",
        bio: String = "كاتب ومتابع لأخبار نادي الزمالك الملكي."
    ): Result<UserEntity> {
        val existingUser = userDao.getUserByUsername(username)
        if (existingUser != null) {
            return Result.failure(Exception("اسم المستخدم مستخدم بالفعل"))
        }

        val existingEmail = userDao.getUserByEmail(email)
        if (existingEmail != null) {
            return Result.failure(Exception("البريد الإلكتروني مسجل بالفعل"))
        }

        val newUser = UserEntity(
            username = username,
            fullName = fullName,
            email = email,
            passwordHash = passwordHash,
            badgeTitle = badgeTitle,
            bio = bio
        )
        val id = userDao.insertUser(newUser)
        val created = newUser.copy(id = id)
        return Result.success(created)
    }

    suspend fun loginUser(usernameOrEmail: String, passwordHash: String): Result<UserEntity> {
        val user = userDao.getUserByUsername(usernameOrEmail)
            ?: userDao.getUserByEmail(usernameOrEmail)

        if (user == null) {
            return Result.failure(Exception("اسم المستخدم غير موجود"))
        }

        if (user.passwordHash != passwordHash) {
            return Result.failure(Exception("كلمة المرور غير صحيحة"))
        }

        return Result.success(user)
    }

    suspend fun getUserById(userId: Long): UserEntity? {
        return userDao.getUserById(userId)
    }
}
