package com.example.data.local

import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val dao: BrowserDao) {
    val allBookmarks: Flow<List<BookmarkEntity>> = dao.observeAllBookmarks()
    val quickAccessBookmarks: Flow<List<BookmarkEntity>> = dao.observeQuickAccessBookmarks()
    val history: Flow<List<HistoryEntity>> = dao.observeHistory()
    val downloads: Flow<List<DownloadEntity>> = dao.observeDownloads()
    val siteExceptions: Flow<List<SiteExceptionEntity>> = dao.observeSiteExceptions()
    val credentials: Flow<List<SavedCredentialEntity>> = dao.observeCredentials()
    val addresses: Flow<List<SavedAddressEntity>> = dao.observeAddresses()
    val payments: Flow<List<SavedPaymentEntity>> = dao.observePayments()

    suspend fun ensureDefaultBookmarks() {
        if (dao.countBookmarks() == 0) {
            val defaults = listOf(
                BookmarkEntity(title = "Google", url = "https://www.google.com", isQuickAccess = true, accentIndex = 0),
                BookmarkEntity(title = "YouTube", url = "https://m.youtube.com", isQuickAccess = true, accentIndex = 1),
                BookmarkEntity(title = "Wikipedia", url = "https://ru.wikipedia.org", isQuickAccess = true, accentIndex = 2),
                BookmarkEntity(title = "GitHub", url = "https://github.com", isQuickAccess = true, accentIndex = 3),
                BookmarkEntity(title = "Telegram", url = "https://web.telegram.org", isQuickAccess = true, accentIndex = 4),
                BookmarkEntity(title = "Habr", url = "https://habr.com", isQuickAccess = true, accentIndex = 5)
            )
            defaults.forEach { dao.insertBookmark(it) }
        }
    }

    suspend fun addBookmark(title: String, url: String, isQuickAccess: Boolean = true, accentIndex: Int = 0) {
        dao.insertBookmark(
            BookmarkEntity(
                title = title.trim().ifEmpty { url },
                url = url.trim(),
                isQuickAccess = isQuickAccess,
                accentIndex = accentIndex
            )
        )
    }

    suspend fun removeBookmark(id: Long) = dao.deleteBookmarkById(id)

    suspend fun removeBookmarkByUrl(url: String) = dao.deleteBookmarkByUrl(url)

    suspend fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url.startsWith("oretm://") || url == "about:blank") return
        dao.insertHistory(HistoryEntity(title = title.ifBlank { url }, url = url))
    }

    suspend fun deleteHistoryItem(id: Long) = dao.deleteHistoryById(id)

    suspend fun deleteHistorySince(sinceTimestamp: Long) = dao.deleteHistorySince(sinceTimestamp)

    suspend fun clearAllHistory() = dao.clearHistory()

    suspend fun recordDownload(
        fileName: String,
        url: String,
        mimeType: String,
        sizeBytes: Long,
        status: String,
        localPath: String
    ): Long {
        return dao.insertDownload(
            DownloadEntity(
                fileName = fileName,
                url = url,
                mimeType = mimeType,
                sizeBytes = sizeBytes,
                status = status,
                localPath = localPath
            )
        )
    }

    suspend fun deleteDownload(id: Long) = dao.deleteDownloadById(id)

    suspend fun clearDownloads() = dao.clearDownloads()

    suspend fun addSiteException(domain: String) {
        val clean = domain.trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
        if (clean.isNotBlank()) {
            dao.insertSiteException(SiteExceptionEntity(domain = clean))
        }
    }

    suspend fun deleteSiteException(id: Long) = dao.deleteSiteException(id)

    suspend fun addCredential(siteDomain: String, username: String, secretValue: String) {
        dao.insertCredential(
            SavedCredentialEntity(
                siteDomain = siteDomain.trim(),
                username = username.trim(),
                secretValue = secretValue
            )
        )
    }

    suspend fun deleteCredential(id: Long) = dao.deleteCredential(id)

    suspend fun addAddress(fullName: String, streetLine: String, city: String, postalCode: String, phone: String) {
        dao.insertAddress(
            SavedAddressEntity(
                fullName = fullName.trim(),
                streetLine = streetLine.trim(),
                city = city.trim(),
                postalCode = postalCode.trim(),
                phone = phone.trim()
            )
        )
    }

    suspend fun deleteAddress(id: Long) = dao.deleteAddress(id)

    suspend fun addPayment(label: String, cardHolder: String, rawNumber: String, expiry: String) {
        val digits = rawNumber.filter { it.isDigit() }
        val lastFour = if (digits.length >= 4) digits.takeLast(4) else digits.padStart(4, '*')
        dao.insertPayment(
            SavedPaymentEntity(
                label = label.trim().ifBlank { "Банковская карта" },
                cardHolder = cardHolder.trim(),
                lastFourDigits = lastFour,
                expiryMonthYear = expiry.trim()
            )
        )
    }

    suspend fun deletePayment(id: Long) = dao.deletePayment(id)
}
