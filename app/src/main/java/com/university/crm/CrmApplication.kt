package com.university.crm

import android.app.Application
import com.university.crm.core.data.AppContainer

class CrmApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
