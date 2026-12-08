# Arquitectura

La app sigue MVVM y mantiene la misma estructura de carpetas que el proyecto de referencia.

```
app/src/main/java/com/example/julioyclaudioproyecto/
├── data/model/        Modelos, roles (UserRole), permisos, excepciones y DTOs remotos
├── local/             Room (AppDatabase, dao/, entity/), datos demo, sesión y fotos
├── validation/        Reglas y validadores de formularios
├── remote/            ApiService, RetrofitInstance, OportunidadesApi, OrganizacionesApi, MicroserviceInstance, ApiConfig
├── repository/        AgenciaRepository, PostRepository, RemoteOpportunityRepository, RemoteOrganizationRepository
├── viewmodel/         AppViewModel, AuthViewModel, PostViewModel, RemoteOpportunityViewModel, RemoteOrganizationViewModel
└── ui/screens/        Pantallas Compose (PostScreen, RemoteOpportunitiesScreen, RemoteOrganizationsScreen, RemoteTab)
```

## Flujo de una operación remota (ejemplo: eliminar un post)

1. `PostScreen` muestra el diálogo y llama `vm.deletePost(id)`.
2. `PostViewModel` lanza una corutina en `viewModelScope` y llama `PostRepository.deletePost`.
3. `PostRepository` invoca `ApiService.deletePost` (Retrofit, `DELETE posts/{id}`).
4. Si responde bien, el ViewModel quita el elemento de `postList` y la pantalla se recompone sola. Si falla, guarda el mensaje en `error`.

La vista nunca llama a Retrofit; solo lee estado del ViewModel.

## Fuentes de datos

| Pestaña | Origen |
|---|---|
| Oportunidades, Activaciones, Alertas, Organizaciones, Usuarios, Cuenta | Room (base local) |
| Remoto > Oportunidades | Microservicio 8084 |
| Remoto > Organizaciones | Microservicio 8085 |
| Remoto > Posts | API externa jsonplaceholder |
