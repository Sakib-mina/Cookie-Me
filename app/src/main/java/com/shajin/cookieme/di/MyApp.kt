package com.shajin.cookieme.di

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * The core application class and Hilt dependency injection root.
 * * * @HiltAndroidApp: This annotation is mandatory for using Hilt. It initiates
 * the generation of the Hilt components and attaches them to the application's
 * lifecycle.
 * * It provides the SingletonComponent] which manages the lifecycle of
 * global dependencies (e.g., Firebase instances, Repositories).
 */
@HiltAndroidApp
class MyApp : Application()