package com.mhlengi.busticketscompose


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signUp(name: String, email: String, password: String): Result<Unit>
}


class FakeAuthRepository @Inject constructor() : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<Unit> {
        delay(1000)
        return Result.success(Unit)
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<Unit> {
        delay(1000)
        return Result.success(Unit)
    }
}

data class LoginUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isSignUp: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val signedIn: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onName(v: String) = _state.update { it.copy(name = v, error = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }
    fun toggleMode() = _state.update { it.copy(isSignUp = !it.isSignUp, error = null) }
    fun signOut() = _state.update { LoginUiState() }

    fun submit() {
        val s = _state.value
        val problem = when {
            s.isSignUp && s.name.isBlank() -> "Enter your name"
            !s.email.contains("@") -> "Enter a valid email"
            s.password.length < 6 -> "Password needs 6+ characters"
            else -> null
        }
        if (problem != null) {
            _state.update { it.copy(error = problem) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val result = if (s.isSignUp) repo.signUp(s.name, s.email, s.password)
            else repo.signIn(s.email, s.password)
            _state.update { st ->
                result.fold(
                    onSuccess = { st.copy(loading = false, signedIn = true) },
                    onFailure = { e -> st.copy(loading = false, error = e.message ?: "Failed") }
                )
            }
        }
    }
}