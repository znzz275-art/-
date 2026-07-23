package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ads")
data class AdEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sponsorName: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val ctaText: String = "احصل على العرض الآن",
    val targetUrl: String = "https://www.zamaleksc.com",
    val badgeText: String = "إعلان ممول - الراعي الرسمي"
)
