package com.datara.app.di

import android.content.Context
import com.datara.app.data.local.DataraDatabase
import com.datara.app.data.local.SessionPreferences
import com.datara.app.data.repository.DataraRepository
import com.datara.app.data.repository.RoomDataraRepository

class AppContainer(context: Context) {
    private val database = DataraDatabase.getInstance(context)

    val sessionPreferences = SessionPreferences(context)

    val repository: DataraRepository = RoomDataraRepository(database)
}
