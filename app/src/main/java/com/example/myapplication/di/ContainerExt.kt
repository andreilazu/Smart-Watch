package com.example.myapplication.di

import android.app.Application
import com.example.myapplication.PotsApp

/** Convenience: get the singleton [AppContainer] from any [Application]. */
val Application.container: AppContainer
    get() = (this as PotsApp).container
