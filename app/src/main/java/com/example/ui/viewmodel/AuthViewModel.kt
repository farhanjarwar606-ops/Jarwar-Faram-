package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.UserAccount
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Checking : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(val userId: String, val userName: String, val farmName: String) : AuthUiState
    data object Locked : AuthUiState
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val authRepo = AuthRepository(application, db)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Checking)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val isAppLockEnabled = authRepo.isAppLockEnabledFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val currentFarmName = authRepo.currentFarmNameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Zamindar Farm"
    )

    init {
        checkCurrentSession()
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun checkCurrentSession() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Auto seed / load demo user if fresh install, or check current session
                val userId = authRepo.autoLoginDemoIfNoUser()
                val user = authRepo.getUserAccount(userId)
                val isLocked = authRepo.getAppLockPinHash() != null

                if (isLocked) {
                    _uiState.value = AuthUiState.Locked
                } else if (user != null) {
                    _uiState.value = AuthUiState.Authenticated(user.userId, user.fullName, user.farmName)
                } else {
                    _uiState.value = AuthUiState.Unauthenticated
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Unauthenticated
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun unlockApp(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val valid = authRepo.verifyAppLockPin(pin)
            if (valid) {
                val userId = authRepo.autoLoginDemoIfNoUser()
                val user = authRepo.getUserAccount(userId)
                if (user != null) {
                    _uiState.value = AuthUiState.Authenticated(user.userId, user.fullName, user.farmName)
                } else {
                    _uiState.value = AuthUiState.Unauthenticated
                }
                onResult(true)
            } else {
                _errorMessage.value = "Incorrect PIN. Please try again."
                onResult(false)
            }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            clearMessages()
            val res = authRepo.login(email, pass)
            _isLoading.value = false
            res.onSuccess { user ->
                _uiState.value = AuthUiState.Authenticated(user.userId, user.fullName, user.farmName)
                _successMessage.value = "Welcome back, ${user.fullName}!"
            }.onFailure {
                _errorMessage.value = it.message ?: "Login failed"
            }
        }
    }

    fun signUp(
        email: String,
        pass: String,
        name: String,
        farmName: String,
        securityQ: String,
        securityA: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            clearMessages()
            val res = authRepo.signUp(email, pass, name, farmName, securityQ, securityA)
            _isLoading.value = false
            res.onSuccess { user ->
                _uiState.value = AuthUiState.Authenticated(user.userId, user.fullName, user.farmName)
                _successMessage.value = "Account created successfully!"
            }.onFailure {
                _errorMessage.value = it.message ?: "Sign up failed"
            }
        }
    }

    fun recoverPassword(email: String, answer: String, newPass: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            clearMessages()
            val res = authRepo.recoverPassword(email, answer, newPass)
            _isLoading.value = false
            res.onSuccess {
                _successMessage.value = "Password reset successfully. You can now login."
                onDone()
            }.onFailure {
                _errorMessage.value = it.message ?: "Password recovery failed"
            }
        }
    }

    fun changePassword(userId: String, oldPass: String, newPass: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            clearMessages()
            val res = authRepo.changePassword(userId, oldPass, newPass)
            _isLoading.value = false
            res.onSuccess {
                _successMessage.value = "Password updated successfully!"
                onDone()
            }.onFailure {
                _errorMessage.value = it.message ?: "Failed to update password"
            }
        }
    }

    fun setAppLock(enabled: Boolean, pin: String?) {
        viewModelScope.launch {
            authRepo.setAppLock(enabled, pin)
            _successMessage.value = if (enabled) "App lock enabled with PIN" else "App lock disabled"
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepo.logout()
            _uiState.value = AuthUiState.Unauthenticated
        }
    }
}
