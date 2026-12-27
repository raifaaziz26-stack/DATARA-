package com.datara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.datara.app.data.local.SessionPreferences
import com.datara.app.data.model.User
import com.datara.app.data.repository.DataraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val user: User) : SessionState
}

class SessionViewModel(
    private val repository: DataraRepository,
    private val preferences: SessionPreferences
) : ViewModel() {

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.currentUserId.collect { userId ->
                if (userId == null) {
                    _state.value = SessionState.LoggedOut
                } else {
                    val user = runCatching { repository.getUserById(userId) }.getOrNull()
                    if (user != null) {
                        _state.value = SessionState.LoggedIn(user)
                    } else {
                        _state.value = SessionState.LoggedOut
                        preferences.setLoggedIn(null)
                    }
                }
            }
        }
    }

    fun onLoggedIn(user: User) {
        _state.value = SessionState.LoggedIn(user)
        viewModelScope.launch { preferences.setLoggedIn(user.userId) }
    }

    fun onLoggedOut() {
        _state.value = SessionState.LoggedOut
        viewModelScope.launch { preferences.setLoggedIn(null) }
    }

    companion object {
        fun factory(repository: DataraRepository, preferences: SessionPreferences) = viewModelFactory {
            initializer { SessionViewModel(repository, preferences) }
        }
    }
}
