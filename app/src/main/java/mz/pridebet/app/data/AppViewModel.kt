package mz.pridebet.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AuthUiState(
    val phone: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class HomeUiState(
    val balance: Double = 0.0,
    val displayName: String = "",
    val phone: String = "",
    val lastUpdatedMillis: Long? = null,
    val isRefreshing: Boolean = false,
    val isLive: Boolean = true,
    val error: String? = null
)

class AppViewModel(
    private val api: PrideBetApi = PrideBetApi(),
    private val sessionStore: SessionStore
) : ViewModel() {

    var session by mutableStateOf<Session?>(null)
        private set

    var authState by mutableStateOf(AuthUiState())
        private set

    var homeState by mutableStateOf(HomeUiState())
        private set

    var splashDone by mutableStateOf(false)
        private set

    private var pollingJob: Job? = null

    init {
        val saved = sessionStore.load()
        if (saved != null) {
            session = saved
            homeState = HomeUiState(
                balance = saved.balance,
                displayName = saved.displayName,
                phone = saved.phone,
                isLive = true
            )
        }
    }

    fun markSplashDone() {
        splashDone = true
        if (session != null) {
            startBalancePolling()
            refreshBalance(silent = true)
        }
    }

    fun onPhoneChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == ' ' }.take(12)
        authState = authState.copy(phone = filtered, error = null)
    }

    fun onPasswordChange(value: String) {
        authState = authState.copy(password = value.take(32), error = null)
    }

    fun toggleRememberMe() {
        authState = authState.copy(rememberMe = !authState.rememberMe)
    }

    fun login() {
        val phone = authState.phone.trim()
        val password = authState.password
        when {
            phone.filter { it.isDigit() }.length < 9 -> {
                authState = authState.copy(error = "Insere um número de telefone válido.")
                return
            }
            password.isBlank() -> {
                authState = authState.copy(error = "Insere a senha.")
                return
            }
        }

        viewModelScope.launch {
            authState = authState.copy(isLoading = true, error = null)
            val result = api.login(phoneDigits = phone, password = password)
            result.onSuccess { newSession ->
                session = newSession
                if (authState.rememberMe) {
                    sessionStore.save(newSession)
                } else {
                    sessionStore.clear()
                }
                homeState = HomeUiState(
                    balance = newSession.balance,
                    displayName = newSession.displayName,
                    phone = newSession.phone,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    isLive = true,
                    isRefreshing = false,
                    error = null
                )
                authState = authState.copy(isLoading = false, error = null, password = "")
                startBalancePolling()
                refreshBalance(silent = true)
            }.onFailure { e ->
                authState = authState.copy(
                    isLoading = false,
                    error = e.message?.takeIf { it.isNotBlank() } ?: "Não foi possível entrar."
                )
            }
        }
    }

    fun refreshBalance(silent: Boolean = false) {
        val token = session?.accessToken ?: return
        viewModelScope.launch {
            if (!silent) {
                homeState = homeState.copy(isRefreshing = true, error = null)
            }
            val result = api.getUser(token)
            result.onSuccess { user ->
                val current = session ?: return@onSuccess
                val updatedSession = current.copy(
                    phone = user.phone?.takeIf { it.isNotBlank() } ?: current.phone,
                    firstName = user.firstName?.takeIf { it.isNotBlank() } ?: current.firstName,
                    lastName = user.lastName?.takeIf { it.isNotBlank() } ?: current.lastName,
                    balance = user.balance ?: current.balance
                )
                session = updatedSession
                if (authState.rememberMe) {
                    sessionStore.save(updatedSession)
                }
                homeState = homeState.copy(
                    balance = updatedSession.balance,
                    displayName = updatedSession.displayName,
                    phone = updatedSession.phone,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    isRefreshing = false,
                    isLive = true,
                    error = null
                )
            }.onFailure { e ->
                val msg = e.message?.takeIf { it.isNotBlank() } ?: "Falha ao atualizar saldo."
                val lower = msg.lowercase()
                val shouldLogout = lower.contains("unauthorized") || lower.contains("401") || lower.contains("token")
                if (shouldLogout) {
                    logout(message = "Sessão expirada. Entra novamente.")
                } else {
                    homeState = homeState.copy(isRefreshing = false, error = msg, isLive = false)
                }
            }
        }
    }

    fun startBalancePolling() {
        if (pollingJob?.isActive == true) return
        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(5000)
                if (session != null) {
                    refreshBalance(silent = true)
                }
            }
        }
    }

    fun stopBalancePolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun logout(message: String? = null) {
        stopBalancePolling()
        sessionStore.clear()
        session = null
        homeState = HomeUiState()
        authState = authState.copy(isLoading = false, password = "", error = message)
    }

    override fun onCleared() {
        stopBalancePolling()
        super.onCleared()
    }
}
