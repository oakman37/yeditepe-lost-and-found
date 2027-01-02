package com.yeditepe.lostandfound.data

import android.content.Context
import com.yeditepe.lostandfound.data.local.LostAndFoundDatabase
import com.yeditepe.lostandfound.data.repository.DataStoreUserPreferencesRepository
import com.yeditepe.lostandfound.data.repository.LostAndFoundRepository
import com.yeditepe.lostandfound.data.repository.RoomLostAndFoundRepository
import com.yeditepe.lostandfound.data.repository.UserPreferencesRepository

/**
 * Lightweight dependency container shared across all feature ViewModels.
 * Developer 1 (Auth/Profile) and Developer 2 (Create Item) can access the same
 * repository instances via `(application as LostAndFoundApplication).container`.
 */
class AppContainer(context: Context) {
    private val database: LostAndFoundDatabase by lazy {
        LostAndFoundDatabase.getInstance(context)
    }

    val lostAndFoundRepository: LostAndFoundRepository by lazy {
        RoomLostAndFoundRepository(database.itemDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        DataStoreUserPreferencesRepository(context.applicationContext)
    }
}
