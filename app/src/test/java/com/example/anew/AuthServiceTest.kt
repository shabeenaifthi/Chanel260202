package com.example.anew

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class AuthServiceTest {

    @Mock
    private lateinit var apiService: ApiService
    
    private lateinit var authService: AuthService

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        authService = AuthService(apiService)
    }

    @Test
    fun `signIn handles successful Laravel authentication`() = runTest {
        // Given
        val email = "test@chanel.com"
        val pass = "password123"
        val loginRequest = LoginRequest(email, pass, "android_phone")
        val mockResponse = LoginResponse(
            success = true,
            data = LoginData(
                token = "mock_token",
                user = LaravelUser(1, "Test User", email)
            )
        )
        
        `when`(apiService.login(loginRequest)).thenReturn(mockResponse)

        // When
        val result = authService.signIn(email, pass)

        // Then
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()?.displayName).isEqualTo("Test User")
    }

    @Test
    fun `signIn handles failed authentication`() = runTest {
        // Given
        val email = "wrong@chanel.com"
        val pass = "wrong"
        `when`(apiService.login(LoginRequest(email, pass, "android_phone")))
            .thenThrow(RuntimeException("Unauthorized"))

        // When
        val result = authService.signIn(email, pass)

        // Then
        assertThat(result.isFailure).isTrue()
    }
}
