package mz.pridebet.app.aviator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class AviatorUiState(
    val loading: Boolean = false,
    val initialized: Boolean = false,
    val providerHost: String? = null,
    val error: String? = null
)

class AviatorViewModel(private val api: AviatorApi = AviatorApi()) : ViewModel() {
    var state by mutableStateOf(AviatorUiState())
        private set
    private var job: Job? = null
    private var launch: GameLaunch? = null

    fun initialize(token: String) {
        if (state.loading || token.isBlank()) return
        state = AviatorUiState(loading = true)
        job = viewModelScope.launch {
            try {
                api.game(token)
                launch = api.initialize(token)
                state = AviatorUiState(initialized = true, providerHost = launch?.providerHost)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Never surface backend bodies/URLs or exception messages that might contain session data.
                state = AviatorUiState(error = "Não foi possível iniciar a sessão HTTP. Verifica o acesso e a sessão da conta.")
            }
        }
    }

    fun clearSession() {
        job?.cancel()
        launch = null
        state = AviatorUiState()
    }
}
