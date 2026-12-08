package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.AppException
import com.example.julioyclaudioproyecto.data.model.User
import com.example.julioyclaudioproyecto.data.model.UserRole
import com.example.julioyclaudioproyecto.local.SessionManager
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.viewmodel.AuthScreen
import com.example.julioyclaudioproyecto.viewmodel.AuthViewModel
import com.example.julioyclaudioproyecto.viewmodel.RecoveryStep
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : FunSpec({

    val ana = User(1, "Ana", "ana@demo.cl", "Santiago", UserRole.Supervisor)
    lateinit var repo: AgenciaRepository
    lateinit var session: SessionManager

    fun newVm(savedId: Int = -1): AuthViewModel {
        every { session.userId() } returns savedId
        return AuthViewModel(repo, session, UnconfinedTestDispatcher()) { "123456" }
    }

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repo = mockk(relaxed = true)
        session = mockk(relaxed = true)
    }
    afterTest { Dispatchers.resetMain() }

    test("al iniciar recupera la sesión guardada") {
        every { repo.getUser(1) } returns ana
        val vm = newVm(savedId = 1)
        vm.user shouldBe ana
        vm.loading shouldBe false
    }

    test("sin sesión guardada no hay usuario") {
        val vm = newVm()
        vm.user.shouldBeNull()
        vm.loading shouldBe false
    }

    test("login con campos vacíos muestra errores y no llama al repositorio") {
        val vm = newVm()
        vm.login("", "")
        vm.fieldErrors.shouldContainKey("email")
        verify(exactly = 0) { repo.login(any(), any()) }
    }

    test("login correcto guarda la sesión") {
        every { repo.login("ana@demo.cl", "demo123") } returns ana
        val vm = newVm()
        vm.login("ana@demo.cl", "demo123")
        vm.user shouldBe ana
        vm.error.shouldBeNull()
        verify { session.save(1) }
    }

    test("login incorrecto muestra el mensaje de la excepción") {
        every { repo.login(any(), any()) } throws AppException.InvalidCredentials()
        val vm = newVm()
        vm.login("ana@demo.cl", "mala123")
        vm.user.shouldBeNull()
        vm.error shouldBe "Correo o contraseña incorrectos"
        vm.busy shouldBe false
    }

    test("un error inesperado muestra un mensaje genérico") {
        every { repo.login(any(), any()) } throws RuntimeException("boom")
        val vm = newVm()
        vm.login("ana@demo.cl", "demo123")
        vm.error shouldBe "Ocurrió un error inesperado. Intenta nuevamente"
    }

    test("registro crea la cuenta e informa el rol") {
        val nuevo = ana.copy(id = 9, role = UserRole.Ejecutivo)
        every { repo.register(any(), any(), any(), any(), any()) } returns nuevo
        val vm = newVm()
        vm.register("Ana Pérez", "ana@demo.cl", "abc123", "abc123", "Santiago", "")
        vm.user shouldBe nuevo
        vm.info shouldBe "Cuenta creada. Tu rol inicial es Ejecutivo comercial"
    }

    test("registro con correo repetido") {
        every { repo.register(any(), any(), any(), any(), any()) } throws AppException.EmailAlreadyRegistered()
        val vm = newVm()
        vm.register("Ana Pérez", "ana@demo.cl", "abc123", "abc123", "Santiago", "")
        vm.error shouldBe "Ese correo ya está registrado"
    }

    test("recuperación completa: correo, código y nueva contraseña") {
        every { repo.emailExists("ana@demo.cl") } returns true
        val vm = newVm()
        vm.goTo(AuthScreen.RECOVER)
        vm.requestRecovery("ana@demo.cl")
        vm.recoveryStep shouldBe RecoveryStep.CODE
        vm.info shouldBe "Código de verificación (simulado): 123456"

        vm.resetPassword("123456", "nueva99", "nueva99")
        verify { repo.resetPassword("ana@demo.cl", "nueva99") }
        vm.screen shouldBe AuthScreen.LOGIN
    }

    test("recuperación con correo inexistente") {
        every { repo.emailExists(any()) } returns false
        val vm = newVm()
        vm.requestRecovery("nadie@demo.cl")
        vm.error shouldBe "No existe una cuenta con ese correo"
        vm.recoveryStep shouldBe RecoveryStep.EMAIL
    }

    test("código de recuperación incorrecto") {
        every { repo.emailExists(any()) } returns true
        val vm = newVm()
        vm.requestRecovery("ana@demo.cl")
        vm.resetPassword("999999", "nueva99", "nueva99")
        vm.error shouldBe "El código de recuperación no es correcto"
        verify(exactly = 0) { repo.resetPassword(any(), any()) }
    }

    test("actualizar perfil y foto") {
        every { repo.getUser(1) } returns ana
        val editado = ana.copy(name = "Ana María")
        every { repo.updateProfile(1, any(), any(), any(), any()) } returns editado
        val vm = newVm(savedId = 1)

        vm.updateProfile("Ana María", "ana@demo.cl", "Santiago", "")
        vm.user shouldBe editado

        vm.updatePhoto("/fotos/a.jpg")
        vm.user?.photoPath shouldBe "/fotos/a.jpg"
        vm.info shouldBe "Foto de perfil actualizada"
    }

    test("cambiar contraseña con la actual incorrecta") {
        every { repo.getUser(1) } returns ana
        every { repo.changePassword(1, any(), any()) } throws AppException.WrongCurrentPassword()
        val vm = newVm(savedId = 1)
        vm.changePassword("mala123", "nueva99", "nueva99") shouldBe true
        vm.error shouldBe "La contraseña actual no es correcta"
        vm.changePassword("", "", "") shouldBe false
    }

    test("logout limpia la sesión") {
        every { repo.getUser(1) } returns ana
        val vm = newVm(savedId = 1)
        vm.logout()
        vm.user.shouldBeNull()
        verify { session.clear() }
    }
})
