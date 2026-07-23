package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val avatarUrl: String = "",
    val badgeTitle: String = "صحفي نادي الزمالك",
    val bio: String = "عاشق للفارس الأبيض ومتابع لكافة الأخبار والبطولات الملكية.",
    val createdAt: Long = System.currentTimeMillis()
)
