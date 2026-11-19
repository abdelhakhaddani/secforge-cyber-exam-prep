package com.epicshinobi.secforge.cybersec.exam.prep.core.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AccessState {
    data object Granted : AccessState
    data class Blocked(val reason: String, val requiresInternet: Boolean) : AccessState
}

interface AppAccessGate {
    val accessState: StateFlow<AccessState>
    suspend fun refreshAccessState()
}

@Singleton
class OfflineUnlockedGate @Inject constructor() : AppAccessGate {
    private val _accessState = MutableStateFlow<AccessState>(AccessState.Granted)
    override val accessState: StateFlow<AccessState> = _accessState.asStateFlow()

    override suspend fun refreshAccessState() {
        _accessState.value = AccessState.Granted
    }
}
