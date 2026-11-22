# Pruebas

## Unitarias (`app/src/test`): 4 pruebas

Kotest (`FunSpec`) con JUnit 5, MockK y `kotlinx-coroutines-test`.

| Archivo | Prueba | Qué comprueba |
|---|---|---|
| `PostRepositoryTest` | `getPosts devuelve la lista entregada por la API` | El repositorio llama a la API (simulada con MockK) y devuelve su lista |
| `PostViewModelTest` | `fetchPosts carga la lista y termina sin error` | El ViewModel guarda la lista, `loading` queda en falso y no hay error |
| `PostViewModelTest` | `fetchPosts informa el error cuando la API falla` | Si la API falla, la lista queda vacía y `error` trae el mensaje |
| `PostViewModelTest` | `deletePost quita el post de la lista` | Al eliminar, el post desaparece de `postList` |

Ejecutar: `./gradlew test` o clic derecho en `app/src/test` > *Run Tests*.

## Interfaz (`app/src/androidTest`): 1 prueba

`PostScreenTest.muestraElTituloDeLosPosts` usa `createComposeRule` con un `FakePostViewModel` y verifica que se muestren los títulos de los posts. Requiere emulador o dispositivo.

## Cómo explicarlas en la defensa

- Se aísla la capa a probar: el repositorio con una API falsa y el ViewModel con un repositorio falso.
- Cada prueba tiene tres partes: preparar datos, ejecutar la acción y verificar el resultado.
- Se prueba un caso de éxito y uno de error.
