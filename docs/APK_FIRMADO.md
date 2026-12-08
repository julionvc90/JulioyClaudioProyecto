# Generar el APK firmado (release)

El proyecto ya incluye un keystore: `app/keystore/agencia-release.jks` (alias `agencia`) y el bloque `signingConfigs` en `app/build.gradle.kts`. Es una llave académica; en un proyecto real no se publica.

## Opción A: por Android Studio

1. **Build > Generate Signed App Bundle / APK**.
2. Elegir **APK** y *Next*.
3. En *Key store path* pulsar **Choose existing...** y seleccionar `app/keystore/agencia-release.jks`. Ingresar la contraseña del keystore, el alias `agencia` y la contraseña de la clave.
4. Elegir la variante **release**, marcar las firmas V1 y V2 y pulsar **Create**.
5. El archivo queda en `app/release/app-release.apk`.

## Opción B: por terminal

```bash
./gradlew assembleRelease
```

Resultado: `app/build/outputs/apk/release/app-release.apk`, firmado con la configuración de `build.gradle.kts`.

## Comprobar la firma

```bash
apksigner verify --verbose app-release.apk
```

## Instalar

Arrastrar el APK al emulador o `adb install app-release.apk`. Para que funcione la parte remota, los microservicios deben estar corriendo y ser alcanzables.

## Entrega

Copiar el APK a `entrega/ActivaPro-release.apk`, dejar el `.jks` en `app/keystore/` y tomar las capturas descritas en `docs/capturas/LEEME.md`.
