package com.example.myapplication

import android.app.Application
import com.example.myapplication.di.AppContainer

/**
 * Application class. Holds the [AppContainer] so any Activity / ViewModel /
 * Service can reach the same repository instances via `(applicationContext as PotsApp).container`.
 */
class PotsApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
