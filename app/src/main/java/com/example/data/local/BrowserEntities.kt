package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val isQuickAccess: Boolean = true,
    val accentIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val url: String,
    val mimeType: String,
    val sizeBytes: Long,
    val status: String, // "COMPLETED", "IN_PROGRESS", "FAILED"
    val localPath: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "site_exceptions")
data class SiteExceptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domain: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_credentials")
data class SavedCredentialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siteDomain: String,
    val username: String,
    val secretValue: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_addresses")
data class SavedAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val streetLine: String,
    val city: String,
    val postalCode: String,
    val phone: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_payments")
data class SavedPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val cardHolder: String,
    val lastFourDigits: String,
    val expiryMonthYear: String,
    val createdAt: Long = System.currentTimeMillis()
)
