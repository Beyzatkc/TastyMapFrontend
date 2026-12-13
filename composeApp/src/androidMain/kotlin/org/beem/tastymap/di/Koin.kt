package org.beem.tastymap.di

import com.russhwolf.settings.Settings
import org.beem.tastymap.core.AndroidDeviceInfoProvider
import org.beem.tastymap.core.provider.DeviceInfoProvider
import org.beem.tastymap.map.AndroidLocationTracker
import org.beem.tastymap.map.LocationTracker
import org.koin.dsl.module

import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.russhwolf.settings.SharedPreferencesSettings
import dev.icerock.moko.permissions.PermissionsController
import org.beem.tastymap.core.AndroidPermissionManager
import org.beem.tastymap.core.local.MobileUserManager
import org.beem.tastymap.core.local.UserManager
import org.beem.tastymap.core.network.MobileSessionValidator
import org.beem.tastymap.core.network.MobileHttpClientFactory
import org.beem.tastymap.core.permission.PermissionManager
import org.beem.tastymap.core.provider.AuthValidator
import org.beem.tastymap.core.provider.HttpClientFactory
import org.beem.tastymap.core.util.ShareManager
import org.beem.tastymap.core.util.log.AppLogger
import org.beem.tastymap.database.TastyDatabase
import org.beem.tastymap.map.SimulatedLocationTracker
import org.beem.tastymap.map.cache.MapStyleStorage
import org.beem.tastymap.map.cache.PlatformMapStyleStorage
import org.koin.android.ext.koin.androidContext


val androidModule = module {
    single<SqlDriver> {
        val schema = TastyDatabase.Schema.synchronous()

        AndroidSqliteDriver(
            schema = schema,
            context = get(),
            name = "tasty.db",
            callback = object : AndroidSqliteDriver.Callback(schema) {
                override fun onConfigure(db: SupportSQLiteDatabase) {
                    super.onConfigure(db)
                    db.setForeignKeyConstraintsEnabled(true)
                }
            }
        )
    }

    single<DeviceInfoProvider> { AndroidDeviceInfoProvider(get()) }
    single<LocationTracker> {
        if (AppLogger.isEnabled) {
            SimulatedLocationTracker()
        } else {
            AndroidLocationTracker(androidContext())
        }
    }
    single<HttpClientFactory> { MobileHttpClientFactory(get(), get(),get()) }
    single<Settings> {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

        val sharedPreferences = EncryptedSharedPreferences.create(
            "secure_settings",
            masterKeyAlias,
            get(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        SharedPreferencesSettings(sharedPreferences)
    }
    single<UserManager> { MobileUserManager(get()) }
    single <AuthValidator>{ MobileSessionValidator(get(),get()) }
    single { PermissionsController(androidContext()) }
    single<PermissionManager> { AndroidPermissionManager(androidContext(), get()) }
    single { ShareManager(androidContext()) }

    single<MapStyleStorage> { PlatformMapStyleStorage(androidContext()) }
}
