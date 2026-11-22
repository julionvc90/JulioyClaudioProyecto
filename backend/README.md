# Backend: microservicios de la agencia

Dos microservicios Spring Boot 3.3.5 (Java 17) con Spring Web, Spring Data JPA, Validation y H2 en archivo. Todos los datos son ficticios.

| Servicio | Puerto | Base de datos H2 | Base de la API |
|---|---|---|---|
| `oportunidades-service` | 8081 | `./data/oportunidades-db` | `/api/oportunidades` |
| `organizaciones-service` | 8082 | `./data/organizaciones-db` | `/api/organizaciones` |

## Requisitos

JDK 17 y Maven 3.9 o superior (o abrir cada carpeta en IntelliJ IDEA).

## Ejecutar

```bash
cd oportunidades-service
mvn spring-boot:run
```

En otra terminal:

```bash
cd organizaciones-service
mvn spring-boot:run
```

Al iniciar por primera vez se cargan datos de ejemplo si la tabla está vacía. La consola H2 queda en `http://localhost:8081/h2-console` y `http://localhost:8082/h2-console` (JDBC URL como figura en `application.properties`, usuario `sa`, sin contraseña).

## Endpoints

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/oportunidades` (`?estado=`) | Lista, ordenada por fecha del evento | 200 |
| GET | `/api/oportunidades/{id}` | Obtiene una | 200 o 404 |
| POST | `/api/oportunidades` | Crea | 201 o 400 |
| PUT | `/api/oportunidades/{id}` | Actualiza | 200, 400 o 404 |
| DELETE | `/api/oportunidades/{id}` | Elimina | 204 o 404 |
| GET | `/api/organizaciones` (`?region=`) | Lista, ordenada por nombre | 200 |
| GET | `/api/organizaciones/{id}` | Obtiene una | 200 o 404 |
| POST | `/api/organizaciones` | Crea | 201 o 400 |
| PUT | `/api/organizaciones/{id}` | Actualiza | 200, 400 o 404 |
| DELETE | `/api/organizaciones/{id}` | Elimina | 204 o 404 |

Ejemplo:

```bash
curl -X POST http://localhost:8082/api/organizaciones \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Empresa Demo","tipo":"EMPRESA","rubro":"Retail","comuna":"Puente Alto","region":"Región Metropolitana"}'
```

## Conexión desde la app

- Emulador Android: `http://10.0.2.2:8081/` y `http://10.0.2.2:8082/` (ya configurado en `remote/ApiConfig.kt`).
- Teléfono físico: usar la IP del computador en la misma red y agregarla en `res/xml/network_security_config.xml`.
