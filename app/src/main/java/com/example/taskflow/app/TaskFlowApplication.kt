package com.example.taskflow.app

import android.app.Application
import com.example.taskflow.core.di.analyticsModule
import com.example.taskflow.core.di.sessionModule
import com.example.taskflow.core.di.tasksModule
import com.example.taskflow.core.di.usersModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TaskFlowApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TaskFlowApplication)
            modules(
                sessionModule,
                usersModule,
                tasksModule,
                analyticsModule
            )
        }
    }
}
