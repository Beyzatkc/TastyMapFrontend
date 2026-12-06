package org.beem.tastymap.domain.auth

import org.beem.tastymap.core.local.SettingsManager
import org.beem.tastymap.core.local.TokenManager
import org.beem.tastymap.core.local.UserManager
import org.beem.tastymap.core.network.AuthHttpClientManager
import org.beem.tastymap.data.cache.CacheManager
import org.beem.tastymap.data.cache.ProfileMemoryCache
import org.beem.tastymap.data.local.ProfileLocalDataSource
import org.beem.tastymap.data.local.SearchHistoryLocalDataSource

class ClearSessionUseCase(
    private val tokenManager: TokenManager,
    private val userManager: UserManager,
    private val cacheManager: CacheManager,
    private val localDataSource: ProfileLocalDataSource,
    private val localDataSourceHealth: SearchHistoryLocalDataSource,
    private val authHttpClientManager: AuthHttpClientManager
) {
    suspend operator fun invoke() {
        authHttpClientManager.close()
        tokenManager.clear()
        userManager.clear()
        cacheManager.clearAllMemoryCaches()
        localDataSource.clearAll()
        localDataSourceHealth.clearAll()
    }
}