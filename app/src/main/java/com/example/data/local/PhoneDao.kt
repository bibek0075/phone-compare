package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.models.PhoneEntity
import com.example.data.models.UserReviewEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhoneDao {

    @Query("SELECT * FROM phones ORDER BY name ASC")
    fun getAllPhones(): Flow<List<PhoneEntity>>

    @Query("SELECT * FROM phones WHERE id = :id LIMIT 1")
    fun getPhoneById(id: Long): Flow<PhoneEntity?>

    @Query("SELECT * FROM user_reviews WHERE phoneId = :phoneId ORDER BY timestamp DESC")
    fun getReviewsForPhone(phoneId: Long): Flow<List<UserReviewEntity>>

    @Query("SELECT AVG(rating) FROM user_reviews WHERE phoneId = :phoneId")
    fun getAverageRatingForPhone(phoneId: Long): Flow<Float?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhone(phone: PhoneEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: UserReviewEntity): Long

    @Query("DELETE FROM phones WHERE id = :phoneId")
    suspend fun deletePhoneById(phoneId: Long)

    @Query("DELETE FROM user_reviews WHERE id = :reviewId")
    suspend fun deleteReviewById(reviewId: Long)

    @Query("SELECT COUNT(*) FROM phones")
    suspend fun getPhonesCount(): Int
}
