package com.gtech.samplefood

import android.app.Application
import com.gtech.samplefood.di.AppContainer

class SampleFoodApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
