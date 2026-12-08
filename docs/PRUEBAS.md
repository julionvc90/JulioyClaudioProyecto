# Pruebas

## Unitarias (`app/src/test`): 145 pruebas

Kotest (`FunSpec`) con JUnit 5, MockK y `kotlinx-coroutines-test`. En los ViewModels se usa
`Dispatchers.setMain(UnconfinedTestDispatcher())` y se les pasa el mismo dispatcher como `io`, así las corutinas
terminan antes de verificar.

| Archivo | Qué comprueba |
|---|---|
| `ValidationRulesTest` | Cada regla: obligatorio, correo, largo, contraseña segura, teléfono, rango numérico, fechas, código de 6 dígitos |
| `FormValidatorsTest` | Login, registro, recuperación, perfil, oportunidad (fechas, responsable), organización, contacto, resultado de activación |
| `RolesAndRulesTest` | Permisos de los 4 roles (polimorfismo), cambios de estado sugeridos, fechas, hash SHA-256, mensajes de excepciones |
| `AuthViewModelTest` | Sesión guardada, login correcto e incorrecto, registro, recuperación de contraseña, perfil, foto, cambio de contraseña, logout |
| `AppViewModelTest` | Datos según rol, permisos denegados, crear/editar/eliminar oportunidad, gestiones, confirmar participación, condiciones, resultado, evidencias, organizaciones, contactos y usuarios |
| `AgenciaRepositoryTest` / `RepositoryExtraTest` | Repositorio Room con DAOs simulados (login, registro, historial de estados, alertas, transacciones) y repositorios Retrofit |
| `RemoteViewModelsTest` / `PostViewModelTest` / `PostRepositoryTest` | ViewModels remotos y traducción de errores de red (sin conexión, HTTP 404/500, timeout) |

Cobertura de líneas: ViewModel 94 %, Repository 98 %, validación 100 %.

```bash
./gradlew testDebugUnitTest
./gradlew createDebugUnitTestCoverageReport   # informe en app/build/reports/coverage/test/debug/index.html
```

## Interfaz (`app/src/androidTest`): 1 prueba

`PostScreenTest` usa `createComposeRule` con un ViewModel falso y verifica que se muestren los títulos. Requiere emulador.

## Cómo explicarlas en la defensa

- Se aísla la capa a probar: el ViewModel con un repositorio falso (MockK) y el repositorio con DAOs o API falsos.
- Cada prueba tiene tres partes: preparar (`every { ... } returns ...`), ejecutar la acción y verificar (`shouldBe`, `verify { ... }`).
- Se prueba el caso correcto y el de error (validación, permiso denegado, excepción).
