package com.alirahimi.shirazmetro.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

object AndroidPlatformContext {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun requireContext(): Context {
        return requireNotNull(appContext) {
            "AndroidPlatformContext.init(context) must be called before accessing DataStore."
        }
    }
}

actual fun createPlatformDataStore(): DataStore<Preferences> {
    val context = AndroidPlatformContext.requireContext()
    return createPreferencesDataStore {
        context.filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath
    }
}
