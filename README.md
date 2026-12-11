# ActivaPro · Gestión de oportunidades y activaciones corporativas

Aplicación Android para que un equipo comercial identifique, organice, priorice y haga seguimiento de eventos y activaciones corporativas (ferias empresariales, actividades municipales, jornadas de beneficios), y para que el equipo de activaciones coordine la participación y registre los resultados.

> **Asignatura:** DSY1105 · Desarrollo de Aplicaciones Móviles · Evaluación Final Transversal
> **Institución:** Duoc UC · Sede Puente Alto
> **Caso:** 003V – Gestión móvil de oportunidades y activaciones corporativas

## Integrantes

- Julio Navarro
- Claudio Carril

## Perfiles de usuario (4 roles)

Cada rol es una subclase de `UserRole` (clase sellada) con sus propios permisos y pestañas. La app oculta lo que el rol no puede usar y además el ViewModel vuelve a revisar el permiso antes de cada acción.

| Rol | Qué puede hacer | Pestañas |
|---|---|---|
| **Administrador** | Todo, más gestionar usuarios (cambiar rol, activar o desactivar cuentas) | Usuarios, Oportunidades, Organizaciones, Remoto, Cuenta |
| **Supervisor comercial** | Ver todas las oportunidades con filtros, ver detalle, seguimiento y **gestionar estado**, prioridad y responsable | Oportunidades, Alertas, Organizaciones, Remoto, Cuenta |
| **Ejecutivo comercial** | **Registrar oportunidades**, registrar gestiones (contacto, envío de propuesta) y editar **solo las suyas** | Mis oportunidades, Alertas, Organizaciones, Remoto, Cuenta |
| **Gestión de activaciones** | **Confirmar participación**, registrar condiciones, asignar responsable, **agregar evidencias** (foto con cámara o galería) y **registrar resultados** (resultado, observaciones, próximas acciones) | Activaciones, Alertas, Cuenta |

### Cuentas de prueba (ficticias)

Todas usan la contraseña **`demo123`**.

| Rol | Correo |
|---|---|
| Administrador | `admin@demo.cl` |
| Supervisor comercial | `supervisor@demo.cl` |
| Ejecutivo comercial | `ejecutivo1@demo.cl` · `ejecutivo2@demo.cl` |
| Gestión de activaciones | `activaciones@demo.cl` |

Las cuentas nuevas creadas desde **Registrarse** parten como *Ejecutivo comercial*; el administrador puede cambiarles el rol.

## Funcionalidades

- **Autenticación:** inicio de sesión, registro, recuperación de contraseña en dos pasos (código simulado de 6 dígitos) y sesión persistente. Contraseñas guardadas con hash SHA-256.
- **Perfil:** editar nombre, correo, zona y teléfono, cambiar contraseña y foto de perfil (cámara o galería).
- **Oportunidades:** registro junto con su evento (fechas, horario, comuna, región, público, asistentes estimados, condiciones, costo referencial ficticio), prioridad, potencial 1 a 5 y responsable.
- **Búsqueda y filtros:** por texto, estado, prioridad, región y "solo mías".
- **Seguimiento:** gestiones (primer contacto, envío de propuesta, reunión, llamada, etc.) con resultado y próxima acción con fecha. Algunas gestiones sugieren el cambio de estado automáticamente.
- **Estados con historial:** desde *Evento identificado* hasta *Activación realizada* / *Cerrada*.
- **Activaciones:** lista por confirmar / confirmadas / realizadas, confirmación de participación, condiciones, evidencias fotográficas y resultado.
- **Alertas internas:** eventos próximos (14 días), sin contacto, seguimientos atrasados y próximos, propuestas sin respuesta.
- **Organizaciones y contactos:** CRUD completo con confirmación antes de eliminar.
- **Remoto:** CRUD contra los dos microservicios propios y contra la API externa.

## Requisitos técnicos cubiertos

| Requisito | Dónde está |
|---|---|
| MVVM | `viewmodel/` (estado con `mutableStateOf`), `repository/`, `ui/screens/` |
| Persistencia local | **Room**: `local/AppDatabase.kt`, `local/dao/`, `local/entity/` |
| Validación fuera de la UI | `validation/` (`ValidationRule` abstracta + reglas, `AuthValidator`, `OpportunityValidator`, `OrganizationValidator`, `ActivationValidator`) |
| Formularios con íconos y mensajes | `ui/screens/common/Common.kt` → `AppTextField` (ícono de advertencia o check y mensaje animado) |
| Herencia y polimorfismo | `UserRole` (sellada, 4 subclases), `ValidationRule` (abstracta, 11 reglas), `AppException` (sellada) |
| Manejo de excepciones | `AppException` (errores de negocio), `try-catch` en ViewModels, `RemoteErrors` (sin conexión, HTTP 400/404/500, timeout) |
| Animaciones | `Crossfade`, `AnimatedContent` (login ↔ registro, pantallas), `AnimatedVisibility` (errores, FAB), `animateColorAsState`, `animateFloatAsState` (logo), `animateContentSize` |
| Personalización visual | Tema propio (azul marino, verde azulado, naranjo), logo vectorial `ic_logo.xml`, ícono de la app, nombre **ActivaPro** |
| Recursos nativos | **Cámara** (permiso `CAMERA` en tiempo de ejecución + `FileProvider`), **Galería** (Photo Picker), almacenamiento interno |
| Microservicios | `backend/` (Spring Boot, 2 servicios) consumidos con Retrofit |
| API externa | `jsonplaceholder.typicode.com/posts` con Retrofit |
| Pruebas unitarias | `app/src/test/` (Kotest + MockK), cobertura de lógica > 80 % |
| APK firmado | `app/keystore/agencia-release.jks` + `signingConfigs` en `app/build.gradle.kts` |

## Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| Arquitectura | MVVM |
| Persistencia | Room 2.8 (KSP) |
| Red | Retrofit 2 + Gson + corutinas |
| Backend | Spring Boot 3 (Java 17) + JPA + H2 |
| Pruebas | Kotest + JUnit 5 + MockK + kotlinx-coroutines-test |
| Build | Gradle Kotlin DSL · AGP 9 · Android Studio |

## Estructura del proyecto

```
app/src/main/java/com/example/julioyclaudioproyecto/
├── MainActivity.kt          Crea la base Room, el repositorio y los ViewModels
├── data/model/              Modelos, enums, roles (UserRole), permisos y excepciones
├── local/                   Room: AppDatabase, dao/, entity/, datos demo, sesión, fotos
├── remote/                  Retrofit: API externa, microservicios y manejo de errores de red
├── repository/              AgenciaRepository (Room) y repositorios remotos
├── validation/              Reglas y validadores de formularios
├── viewmodel/               AuthViewModel, AppViewModel, ViewModels remotos y fábricas
└── ui/
    ├── screens/
    │   ├── AppRoot.kt       Decide entre autenticación y la app según la sesión
    │   ├── login/           Login, registro y recuperación de contraseña
    │   ├── home/            Pestañas según el rol
    │   ├── opportunities/   Lista, detalle (con secciones por rol) y formulario
    │   ├── activations/     Activaciones por confirmar / confirmadas / realizadas
    │   ├── alerts/          Alertas internas
    │   ├── organizations/   Organizaciones y contactos
    │   ├── admin/           Gestión de usuarios (administrador)
    │   ├── remote/          Microservicios y API externa
    │   ├── profile/         Perfil, foto y contraseña
    │   └── common/          Componentes compartidos (campos, avatar, fotos)
    └── theme/               Colores y tema Material 3
```

Flujo: `ui` → `viewmodel` → `validation` / `repository` → `local` (Room) o `remote` (Retrofit). Las pantallas solo leen estado y envían eventos al ViewModel.

## Cómo ejecutar

1. Clonar el repositorio y abrirlo en **Android Studio**. Esperar la sincronización de Gradle.
2. (Opcional, para la pestaña Remoto) levantar los microservicios:
   ```bash
   cd backend/oportunidades-service && mvn spring-boot:run
   cd backend/organizaciones-service && mvn spring-boot:run
   ```
3. Ejecutar la app en un emulador o dispositivo (minSdk 24) e ingresar con una cuenta de prueba.

La base local `agencia_room.db` se crea al primer arranque con usuarios, organizaciones, contactos, eventos y oportunidades ficticias. Para reiniciar los datos, borrar los datos de la app desde el emulador.

## Endpoints

### Microservicio de oportunidades — `http://10.0.2.2:8084/`

| Método | Ruta |
|---|---|
| GET | `/api/oportunidades` (`?estado=`) |
| GET | `/api/oportunidades/{id}` |
| POST | `/api/oportunidades` |
| PUT | `/api/oportunidades/{id}` |
| DELETE | `/api/oportunidades/{id}` |

### Microservicio de organizaciones — `http://10.0.2.2:8085/`

| Método | Ruta |
|---|---|
| GET | `/api/organizaciones` (`?region=`) |
| GET | `/api/organizaciones/{id}` |
| POST | `/api/organizaciones` |
| PUT | `/api/organizaciones/{id}` |
| DELETE | `/api/organizaciones/{id}` |

### API externa — `https://jsonplaceholder.typicode.com/`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/posts` | Lista en Remoto > Posts |
| GET | `/posts/{id}` | Consulta un post |
| POST | `/posts` | Crea un post |
| PUT | `/posts/{id}` | Edita un post |
| DELETE | `/posts/{id}` | Elimina un post |

`10.0.2.2` es la dirección con la que el emulador llega al `localhost` del computador. Las URLs están en `remote/ApiConfig.kt`.

## Pruebas unitarias

145 pruebas en `app/src/test/` con Kotest, MockK y coroutines-test:

| Archivo | Qué prueba |
|---|---|
| `ValidationRulesTest` | Cada regla de validación |
| `FormValidatorsTest` | Validadores de login, registro, oportunidad, organización y activación |
| `RolesAndRulesTest` | Permisos de los 4 roles, reglas de estado, fechas, hash de contraseñas |
| `AuthViewModelTest` | Login, registro, recuperación, perfil, contraseña, logout |
| `AppViewModelTest` | Carga según rol, permisos, oportunidades, gestiones, activaciones, evidencias, usuarios |
| `AgenciaRepositoryTest`, `RepositoryExtraTest` | Repositorio Room (DAOs simulados) y repositorios Retrofit |
| `RemoteViewModelsTest`, `PostViewModelTest`, `PostRepositoryTest` | ViewModels remotos y manejo de errores de red |

Cobertura de líneas: **ViewModel 94 %**, **Repository 98 %**, validación 100 %.

```bash
./gradlew testDebugUnitTest
./gradlew createDebugUnitTestCoverageReport
```

El informe de cobertura queda en `app/build/reports/coverage/test/debug/index.html`.

## APK firmado

- Llave: `app/keystore/agencia-release.jks` (alias `agencia`, uso académico).
- Configuración de firma: bloque `signingConfigs` en `app/build.gradle.kts`.
- Generar: **Build > Generate Signed App Bundle / APK > APK > release**, o `./gradlew assembleRelease`.
- Salida: `app/build/outputs/apk/release/app-release.apk`. Copia para la entrega: `entrega/ActivaPro-release.apk`.

## Trabajo en equipo

- GitHub: commits de ambos integrantes.
- Trello: [tablero ActivaPro - DSY1105](https://trello.com/b/YtbZ2f2N/activapro-dsy1105) con las tareas repartidas (`docs/TRELLO.md`). Captura del tablero en `docs/capturas/trello-tablero.jpg`.

## Datos y privacidad

Todos los nombres, correos, teléfonos, organizaciones y costos son ficticios. No se usan datos personales reales, no se envían correos ni mensajes a terceros (el código de recuperación es simulado) y las fotos de evidencia quedan solo en el almacenamiento interno de la app.

## Licencia

Proyecto académico. Uso educativo.
