package org.beem.tastymap.di

import org.beem.tastymap.core.IosDeviceInfoProvider
import org.beem.tastymap.core.provider.DeviceInfoProvider
import org.koin.dsl.module

val iosModule = module {
    single<SqlDriver> {
        NativeSqliteDriver(
            schema = TastyDatabase.Schema.synchronous(),
            name = "tasty.db"
        )
    }
    single<DeviceInfoProvider> { IosDeviceInfoProvider() }
    single<HttpClientFactory> { MobileHttpClientFactory(get(), get()) }
    single<Settings> {
        KeychainSettings(service = "TastyMapService")
    }
    single<UserManager> { MobileUserManager(get()) }
    single <AuthValidator>{ MobileAuthValidator(get(),get()) }
    single { PermissionsController() }
    single<PermissionManager> { IosPermissionManager(get()) }
    single { AuthNavigationHandler() }
    single { ShareManager() }
}