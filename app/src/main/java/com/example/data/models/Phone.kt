package com.example.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "phones")
data class PhoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val releaseDate: String,
    val priceRange: String,
    val imageUrl: String,
    val cpuName: String,
    val cpuSingleCore: Int,
    val cpuMultiCore: Int,
    val gpuGflops: Int,
    val antutuScore: Int,
    val photoDxoMarkScore: Int,
    val photoNoiseLevel: Int, // 1 - 100 rating
    val photoDynamicRange: Int, // 1 - 100 rating
    val photoLowLight: Int, // 1 - 100 rating
    val photoColorAccuracy: Int, // 1 - 100 rating
    val cameraSpecs: String,
    val displaySpecs: String,
    val batterySpecs: String,
    val weightGrams: Int,
    val osVersion: String
) : Serializable

@Entity(
    tableName = "user_reviews",
    foreignKeys = [
        ForeignKey(
            entity = PhoneEntity::class,
            parentColumns = ["id"],
            childColumns = ["phoneId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["phoneId"])]
)
data class UserReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneId: Long,
    val userName: String,
    val rating: Int, // 1 to 5 stars
    val reviewText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val cpuFeedback: String = "",
    val cameraFeedback: String = ""
) : Serializable
