# Gestión móvil de oportunidades y activaciones corporativas

Aplicación móvil Android (MVP académico) para que un equipo comercial identifique, organice, priorice y haga seguimiento de eventos y activaciones corporativas: ferias empresariales, actividades municipales, jornadas de beneficios y otras instancias con alta concentración de público.

> **Asignatura:** DSY1105 · Desarrollo de Aplicaciones Móviles
> **Institución:** Duoc UC · Escuela de Informática y Telecomunicaciones · CITT
> **Estado:** MVP en desarrollo. No es una aplicación productiva.

## Integrantes

- Julio Navarro
- Claudio Carril

Sede Puente Alto · Evaluación Parcial 4

## Problema que resuelve

La gestión actual de oportunidades es manual y la información queda dispersa en sitios web, redes sociales, correos y registros personales. Esto provoca que los eventos se detecten con poca anticipación, que no se sepa quién contactó a quién y que se pierdan oportunidades comerciales. La app centraliza esa información y entrega alertas para actuar a tiempo.

## Funcionalidades

- **Autenticación:** inicio de sesión con cuentas ficticias y sesión persistente.
- **Oportunidades:** registro de la oportunidad junto con su evento (fecha, horario, comuna, región, público esperado, condiciones y costo referencial ficticio), prioridad, potencial 1 a 5 y responsable interno.
- **Búsqueda y filtros:** por texto, estado, prioridad, región y "solo mías".
- **Seguimiento:** registro de acciones (primer contacto, envío de propuesta, reunión, llamada, etc.), resultado y próxima acción con fecha.
- **Estados:** flujo desde *Evento identificado* hasta *Activación realizada*, con historial de cambios. Algunas acciones sugieren el cambio de estado automáticamente.
- **Alertas internas:** eventos próximos (14 días), oportunidades sin contacto, seguimientos atrasados y próximos, y propuestas sin respuesta.
- **CRUD completo:** crear, consultar, editar y eliminar oportunidades (con su evento), organizaciones, contactos y acciones de seguimiento, con confirmación antes de eliminar.
- **Organizaciones y contactos:** gestión de organizaciones y contactos ficticios asociados.
- **Resultado de activación:** asistentes, contactos generados, interesados, inscripciones, evaluación y aprendizajes.

## Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| Arquitectura | MVVM (ViewModel + estado con Compose) |
| Persistencia | SQLite nativo (`SQLiteOpenHelper`) |
| Consumo de API | Retrofit 2 + Gson + corutinas (API externa y microservicios propios) |
| Backend | Spring Boot 3 (Java 17) + JPA + H2, dos microservicios |
| Pruebas | Kotest + JUnit 5 + MockK + coroutines-test (unitarias) y Compose UI Test |
| Build | Gradle (Kotlin DSL) · AGP 9.x · Android Studio |
| Control de versiones | Git y GitHub |

Quedan pendientes: notificaciones locales (ver Próximos pasos).

## Arquitectura MVVM

```
app/src/main/java/com/example/julioyclaudioproyecto/
├── MainActivity.kt          Punto de entrada: crea el repositorio y los ViewModels
├── data/
│   └── model/               MODEL: un archivo por modelo, enum o DTO remoto, más reglas y fechas
├── local/                   Base SQLite con datos ficticios y sesión
├── remote/                  Retrofit: ApiService (jsonplaceholder), OportunidadesApi, OrganizacionesApi
├── repository/              AgenciaRepository (SQLite), PostRepository y repositorios remotos
├── ui/
│   ├── screens/             VIEW: pantallas en Jetpack Compose, una carpeta por sección
│   │   ├── AppRoot.kt       Decide entre login y la app según la sesión
│   │   ├── login/           Inicio de sesión
│   │   ├── home/            Pantalla principal con la barra de pestañas
│   │   ├── opportunities/   Listado, detalle y formulario de oportunidades
│   │   ├── alerts/          Alertas internas
│   │   ├── organizations/   Organizaciones y contactos
│   │   ├── remote/          Microservicios y API externa (posts)
│   │   ├── profile/         Cuenta del usuario y cierre de sesión
│   │   └── common/          Componentes compartidos
│   └── theme/               Tema Material 3
└── viewmodel/               VIEWMODEL: App, Auth, Post, RemoteOpportunity, RemoteOrganization, fábricas y navegación
```

Flujo de dependencias: `ui` -> `viewmodel` -> `repository` -> `local` o `remote`. Las pantallas solo leen el estado del ViewModel y le notifican eventos; nunca acceden a la base de datos.

## Cómo ejecutar

1. Clonar el repositorio:
   ```bash
   git clone <URL-DEL-REPOSITORIO>
   ```
2. Abrir la carpeta en **Android Studio** y esperar la sincronización de Gradle.
3. Ejecutar en un emulador o dispositivo Android (minSdk 24).

### Cuentas de prueba (ficticias)

| Correo | Contraseña |
|---|---|
| `usuario1@demo.cl` | `1234` |
| `usuario2@demo.cl` | `1234` |
| `usuario3@demo.cl` | `1234` |

Al primer arranque la base de datos se crea con organizaciones, contactos, eventos y oportunidades de ejemplo. Si ya tenías la app instalada de una versión anterior, desinstálala para que se creen los usuarios nuevos; lo mismo sirve para reiniciar los datos. Desinstala la app o borra sus datos desde el emulador.

## Endpoints utilizados

### API externa (Retrofit): `https://jsonplaceholder.typicode.com/`

| Método | Ruta | Uso en la app |
|---|---|---|
| GET | `/posts` | Lista los posts en Remoto > Posts |
| GET | `/posts/{id}` | Consulta un post |
| POST | `/posts` | Crea un post |
| PUT | `/posts/{id}` | Edita un post |
| DELETE | `/posts/{id}` | Elimina un post |

### Microservicio de oportunidades: `http://10.0.2.2:8081/`

| Método | Ruta |
|---|---|
| GET | `/api/oportunidades` (`?estado=`) |
| GET | `/api/oportunidades/{id}` |
| POST | `/api/oportunidades` |
| PUT | `/api/oportunidades/{id}` |
| DELETE | `/api/oportunidades/{id}` |

### Microservicio de organizaciones: `http://10.0.2.2:8082/`

| Método | Ruta |
|---|---|
| GET | `/api/organizaciones` (`?region=`) |
| GET | `/api/organizaciones/{id}` |
| POST | `/api/organizaciones` |
| PUT | `/api/organizaciones/{id}` |
| DELETE | `/api/organizaciones/{id}` |

## Microservicios y API REST

La carpeta `backend/` contiene dos microservicios Spring Boot (oportunidades en el puerto 8081 y organizaciones en el 8082) con CRUD completo y persistencia H2 en archivo. La pestaña **Remoto** de la app los consume con Retrofit y también consume la API externa `jsonplaceholder.typicode.com/posts` (GET, POST, PUT, DELETE).

```bash
cd backend/oportunidades-service && mvn spring-boot:run
cd backend/organizaciones-service && mvn spring-boot:run
```

El emulador accede al computador mediante `10.0.2.2`. Los datos del microservicio no se mezclan con los de SQLite ni con los posts externos: cada sección de la pestaña Remoto usa su propio ViewModel y repositorio. Más detalle en `backend/README.md` y `docs/`.

## Pruebas unitarias

4 pruebas unitarias con Kotest y MockK sobre `PostRepository` y `PostViewModel`, más 1 prueba de interfaz (`PostScreenTest`) en `androidTest`. Desde Android Studio, clic derecho sobre `app/src/test` > *Run Tests*, o por terminal:

```bash
./gradlew test
```

## APK firmado y llave

El keystore está en `app/keystore/agencia-release.jks` y la configuración de firma en `app/build.gradle.kts` (bloque `signingConfigs`, alias `agencia`). Es una llave de uso académico, no de producción.

Generar el APK: **Build > Generate Signed App Bundle / APK > APK > release** (elegir el keystore existente) o por terminal:

```bash
./gradlew assembleRelease
```

El archivo queda en `app/build/outputs/apk/release/app-release.apk`. Para la entrega, copiarlo a `entrega/app-release.apk`.

Capturas del APK firmado y del `.jks`: carpeta `docs/capturas/` (ver `docs/capturas/LEEME.md`).

## Planificación y trabajo en equipo

- GitHub: commits de ambos integrantes (guía de commits en `docs/DEFENSA.md`).
- Trello: tablero con tareas repartidas (plan en `docs/TRELLO.md`).

## Datos y privacidad

El caso exige trabajar solo con información ficticia, pública o autorizada. Por eso:

- Todos los nombres, correos, teléfonos, organizaciones y costos son **ficticios**.
- No se usan RUT, domicilios, datos de salud ni datos financieros o laborales reales.
- No hay integración con sistemas, correos o redes sociales reales, ni se envían mensajes a terceros.
- La ubicación se representa con comuna y región, sin seguimiento del dispositivo.
- Las contraseñas de prueba son solo para uso académico y no representan una solución de seguridad productiva.

## Próximos pasos

- [ ] Notificaciones locales para recordatorios (WorkManager)
- [x] Backend con Spring Boot y consumo con Retrofit
- [ ] Mapa con ubicaciones ficticias y calendario de eventos
- [ ] Funcionamiento parcial sin conexión e indicadores generales
- [x] APK firmado en modo release

## Licencia

Proyecto académico. Uso educativo.
