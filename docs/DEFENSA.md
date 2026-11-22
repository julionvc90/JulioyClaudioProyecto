# Guía para la defensa individual (15 minutos)

Ten abiertos: Android Studio con el proyecto, los dos microservicios corriendo, el emulador, GitHub y Trello.

| # | Qué mostrar | Qué decir |
|---|---|---|
| 1 | `backend/` y la estructura de cada microservicio | Qué hace cada uno, por qué dos servicios, puertos 8081 y 8082 |
| 2 | Controladores | Los endpoints GET, POST, PUT y DELETE y los códigos que devuelven |
| 3 | Modelo, repositorio y `application.properties` | Persistencia con JPA y H2 en archivo; consola H2 en `/h2-console` |
| 4 | Pestaña Remoto en el emulador | Datos que vienen del microservicio y de jsonplaceholder |
| 5 | Modificación en vivo (40 %) | Ejemplo: agregar un campo, cambiar un puerto o una validación, y verlo reflejado en la app. Practícalo antes |
| 6 | `app/src/test` y ejecución de los tests | Qué prueba cada uno, MockK y Kotest, patrón preparar, ejecutar, verificar |
| 7 | `PostScreenTest` | Qué verifica la prueba de interfaz |
| 8 | APK firmado | `signingConfigs` en `build.gradle.kts`, el `.jks` y pasos de `docs/APK_FIRMADO.md` |
| 9 | GitHub y Trello | Commits, ramas y tablero con tareas |

## Modificaciones típicas que te pueden pedir

- Nuevo campo en una entidad: modelo Java, DTO de Kotlin (`RemoteModels.kt`), diálogo de la pantalla.
- Nuevo endpoint: método en el controlador y en la interfaz Retrofit.
- Cambiar una validación: anotaciones en el modelo Java.
- Cambiar la URL base: `remote/ApiConfig.kt`.

## Plan de GitHub y Trello

Ver `docs/TRELLO.md`.
