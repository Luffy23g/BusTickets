package com.mhlengi.busticketscompose


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validSignIn_callsRepositoryAndSignsIn() = runTest {
        val repo = mock<AuthRepository> {
            onBlocking { signIn("a@b.com", "secret1") } doReturn Result.success(Unit)
        }
        val vm = LoginViewModel(repo)

        vm.onEmail("a@b.com")
        vm.onPassword("secret1")
        vm.submit()

        verify(repo).signIn("a@b.com", "secret1")
        assertTrue(vm.state.value.signedIn)
    }

    @Test
    fun invalidEmail_showsErrorAndNeverCallsRepository() = runTest {
        val repo = mock<AuthRepository>()
        val vm = LoginViewModel(repo)

        vm.onEmail("not-an-email")
        vm.onPassword("secret1")
        vm.submit()

        verify(repo, never()).signIn(any(), any())
        assertEquals("Enter a valid email", vm.state.value.error)
        assertFalse(vm.state.value.signedIn)
    }

    @Test
    fun repositoryFailure_showsItsMessage() = runTest {
        val repo = mock<AuthRepository> {
            onBlocking { signIn("a@b.com", "secret1") } doReturn
                    Result.failure(Exception("Wrong password"))
        }
        val vm = LoginViewModel(repo)

        vm.onEmail("a@b.com")
        vm.onPassword("secret1")
        vm.submit()

        assertEquals("Wrong password", vm.state.value.error)
        assertFalse(vm.state.value.signedIn)
    }
}