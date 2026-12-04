package com.alirahimi.shirazmetro

import android.app.Application
import com.alirahimi.shirazmetro.core.data.AndroidPlatformContext
import com.alirahimi.shirazmetro.di.initKoin

class ShirazMetroApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidPlatformContext.init(this)
        initKoin()
    }
}
