package com.ami.inventory.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ami.inventory.data.models.UserProfile
import com.ami.inventory.data.models.UserRole
import com.ami.inventory.data.repository.InventoryRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val profile: UserProfile) : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class RegisterStaffState {
    object Idle : RegisterStaffState()
    object Loading : RegisterStaffState()
    data class Success(val message: String) : RegisterStaffState()
    data class Error(val message: String) : RegisterStaffState()
}

enum class ForgotPasswordStep {
    ENTER_EMAIL,
    LINK_SENT,
    NEW_PASSWORD,
    PASSWORD_UPDATED
}

data class ForgotPasswordUiState(
    val isVisible: Boolean = false,
    val step: ForgotPasswordStep = ForgotPasswordStep.ENTER_EMAIL,
    val email: String = "",
    val oobCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: InventoryRepository = InventoryRepository()
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _registerStaffState = MutableStateFlow<RegisterStaffState>(RegisterStaffState.Idle)
    val registerStaffState: StateFlow<RegisterStaffState> = _registerStaffState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow(ForgotPasswordUiState())
    val forgotPasswordState: StateFlow<ForgotPasswordUiState> = _forgotPasswordState.asStateFlow()

    init {
        checkCurrentSession()
    }

    fun checkCurrentSession() {
        val user = auth.currentUser
        if (user != null) {
            viewModelScope.launch {
                _authState.value = AuthState.Loading
                val profile = repository.getUserProfile(user.uid)
                if (profile != null) {
                    _authState.value = AuthState.Authenticated(profile)
                } else {
                    val fallback = UserProfile(user.uid, user.displayName ?: "Staff", user.email ?: "", UserRole.INVENTORY)
                    repository.saveUserProfile(fallback)
                    _authState.value = AuthState.Authenticated(fallback)
                }
            }
        } else {
            _authState.value = AuthState.Idle
        }
    }

    fun signIn(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Please fill in both email and password")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), pass.trim()).await()
                val uid = result.user?.uid ?: throw Exception("User not found")
                val profile = repository.getUserProfile(uid)
                    ?: UserProfile(uid, "User", email.trim(), UserRole.INVENTORY)
                _authState.value = AuthState.Authenticated(profile)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Sign in failed")
            }
        }
    }

    private fun validatePassword(pass: String): String? {
        if (pass.length < 8) return "Password must be at least 8 characters"
        if (!pass.any { it.isLetter() }) return "Password must include at least one letter"
        if (!pass.any { it.isDigit() }) return "Password must include at least one number"
        if (!pass.any { !it.isLetterOrDigit() }) return "Password must include at least one special character"
        return null
    }

    fun registerStaffByAdmin(
        context: Context,
        name: String,
        email: String,
        pass: String,
        confirmPass: String,
        role: UserRole
    ) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            _registerStaffState.value = RegisterStaffState.Error("Please fill in all fields")
            return
        }
        validatePassword(pass)?.let { err ->
            _registerStaffState.value = RegisterStaffState.Error(err)
            return
        }
        if (pass != confirmPass) {
            _registerStaffState.value = RegisterStaffState.Error("Password and Confirm Password do not match")
            return
        }
        viewModelScope.launch {
            _registerStaffState.value = RegisterStaffState.Loading
            try {
                // Use a secondary FirebaseApp so creating a new user does NOT sign out the Admin
                val appName = "StaffCreatorApp"
                val secondaryApp = FirebaseApp.getApps(context).find { it.name == appName }
                    ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, appName)
                val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

                val result = secondaryAuth.createUserWithEmailAndPassword(email.trim(), pass.trim()).await()
                val uid = result.user?.uid ?: throw Exception("User creation failed")
                val profile = UserProfile(
                    uid = uid,
                    name = name.trim(),
                    email = email.trim(),
                    role = role
                )
                repository.saveUserProfile(profile)
                secondaryAuth.signOut()
                _registerStaffState.value = RegisterStaffState.Success(
                    "Staff account created for ${name.trim()} (${role.name})."
                )
            } catch (e: Exception) {
                _registerStaffState.value = RegisterStaffState.Error(e.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun resetRegisterStaffState() {
        _registerStaffState.value = RegisterStaffState.Idle
    }

    fun openForgotPassword(prefillEmail: String = "") {
        _forgotPasswordState.value = ForgotPasswordUiState(
            isVisible = true,
            step = ForgotPasswordStep.ENTER_EMAIL,
            email = prefillEmail.trim()
        )
    }

    fun closeForgotPassword() {
        _forgotPasswordState.value = ForgotPasswordUiState(isVisible = false)
    }

    fun sendResetLink(email: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || !trimmedEmail.contains("@")) {
            _forgotPasswordState.value = _forgotPasswordState.value.copy(
                errorMessage = "Please enter a valid registered staff email."
            )
            return
        }

        viewModelScope.launch {
            _forgotPasswordState.value = _forgotPasswordState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            try {
                val exists = try {
                    repository.isStaffEmailRegistered(trimmedEmail)
                } catch (_: Exception) {
                    true
                }

                if (!exists) {
                    _forgotPasswordState.value = _forgotPasswordState.value.copy(
                        isLoading = false,
                        errorMessage = "This email is not registered as an existing staff account."
                    )
                    return@launch
                }

                auth.sendPasswordResetEmail(trimmedEmail).await()
                _forgotPasswordState.value = _forgotPasswordState.value.copy(
                    isLoading = false,
                    step = ForgotPasswordStep.LINK_SENT,
                    email = trimmedEmail
                )
            } catch (e: Exception) {
                _forgotPasswordState.value = _forgotPasswordState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Failed to send reset link."
                )
            }
        }
    }

    fun handlePasswordResetDeepLink(oobCode: String) {
        if (auth.currentUser != null) {
            repository.signOut()
            _authState.value = AuthState.Idle
        }
        _forgotPasswordState.value = ForgotPasswordUiState(
            isVisible = true,
            step = ForgotPasswordStep.NEW_PASSWORD,
            oobCode = oobCode,
            isLoading = true
        )
        viewModelScope.launch {
            try {
                val verifiedEmail = auth.verifyPasswordResetCode(oobCode).await()
                _forgotPasswordState.value = _forgotPasswordState.value.copy(
                    isLoading = false,
                    email = verifiedEmail,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _forgotPasswordState.value = _forgotPasswordState.value.copy(
                    isLoading = false,
                    step = ForgotPasswordStep.ENTER_EMAIL,
                    errorMessage = e.localizedMessage ?: "Reset link is invalid or expired. Please request a new one."
                )
            }
        }
    }

    fun confirmNewPassword(newPassword: String, confirmPassword: String) {
        validatePassword(newPassword)?.let { err ->
            _forgotPasswordState.value = _forgotPasswordState.value.copy(errorMessage = err)
            return
        }
        if (newPassword != confirmPassword) {
            _forgotPasswordState.value = _forgotPasswordState.value.copy(
                errorMessage = "New Password and Confirm Password do not match."
            )
            return
        }

        val code = _forgotPasswordState.value.oobCode
        viewModelScope.launch {
            _forgotPasswordState.value = _forgotPasswordState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            try {
                auth.confirmPasswordReset(code, newPassword).await()
                _forgotPasswordState.value = _forgotPasswordState.value.copy(
                    isLoading = false,
                    step = ForgotPasswordStep.PASSWORD_UPDATED
                )
            } catch (e: Exception) {
                _forgotPasswordState.value = _forgotPasswordState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Failed to update password."
                )
            }
        }
    }

    fun signOut() {
        repository.signOut()
        _authState.value = AuthState.Idle
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Idle
        }
    }
}
