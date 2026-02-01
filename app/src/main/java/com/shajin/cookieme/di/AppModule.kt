package com.shajin.cookieme.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Global Dependency Provider Module.
 * * This object provides singleton instances of Firebase services.
 * * Annotated with [InstallIn(SingletonComponent::class)] to ensure these
 * dependencies live as long as the application process.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provides the [FirebaseAuth] instance for identity management.
     * Note: Firebase SDKs manage their own internal caching/singletons,
     * but providing them here allows for easier Mocking during Unit Tests.
     */
    @Provides
    @Singleton // Added for consistency
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * Provides the [FirebaseFirestore] instance for database operations.
     */
    @Provides
    @Singleton
    fun provideFirebaseFireStore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * Provides the [FirebaseStorage] instance for media/image hosting.
     * @return A thread-safe, singleton instance of FirebaseStorage.
     */
    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }
}