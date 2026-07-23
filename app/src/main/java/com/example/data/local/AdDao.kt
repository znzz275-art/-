package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AdDao {
    @Query("SELECT * FROM ads")
    fun getAllAds(): Flow<List<AdEntity>>

    @Query("SELECT * FROM ads ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomAd(): AdEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAd(ad: AdEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ads: List<AdEntity>)

    @Query("SELECT COUNT(*) FROM ads")
    suspend fun getAdsCount(): Int
}
