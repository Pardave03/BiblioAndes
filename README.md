# BiblioAndes

Aplicación móvil para consultar el catálogo de la biblioteca, solicitar préstamos de libros y revisar el estado de los préstamos de un estudiante. Está escrita con Kotlin y Compose Multiplatform, con la interfaz en `commonMain` y la actividad Android en `androidMain`.

> **Estado:** versión de trabajo con datos simulados en memoria. No hay conexión a un backend: el repositorio `BibliotecaRepositoryFake` simula las operaciones.

## Funcionalidades

| Requisito | Pantalla | Descripción |
| --- | --- | --- |
| RF-01 | Inicio | Pantalla de bienvenida con tarjeta destacada |
| RF-02, RF-03 | Catálogo | Lista de libros filtrable por categoría |
| RF-04 | Detalle del libro | Información del libro y solicitud de préstamo |
| RF-05 | Préstamos | Lista de préstamos del estudiante (activos, devueltos y vencidos) |
| RF-06 | Perfil | Datos del estudiante y cambio entre modo claro y oscuro |

Los datos semilla están en `data/local/DatosSimulados.kt`: un estudiante, 12 libros en 5 categorías y 5 préstamos. Las solicitudes de préstamo nuevas y la reducción de ejemplares se registran solo en memoria: se pierden al cerrar la app.

## Tecnologías

- Kotlin 2.0.21
- Compose Multiplatform 1.7.0 (Material 3)
- Navigation Compose 2.8.0-alpha10
- Koin 4.0.0 (inyección de dependencias, `di/AppModule.kt`)
- Kotlin Coroutines
- Android Gradle Plugin 8.5.2

## Estructura de carpetas

```text
BiblioAndes/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml     # Catálogo de versiones
└── composeApp/
    └── src/
        ├── commonMain/kotlin/pe/upeu/biblioandes/
        │   ├── App.kt
        │   ├── di/                       # Módulo de Koin
        │   ├── domain/                   # Modelos (Libro, Prestamo, Estudiante, EstadoPrestamo), repositorio y casos de uso
        │   ├── data/
        │   │   ├── local/DatosSimulados.kt
        │   │   └── repository/BibliotecaRepositoryFake.kt
        │   └── presentation/             # Pantallas, ViewModels y estados por módulo, navegación y tema
        └── androidMain/                  # AndroidManifest.xml y MainActivity.kt
```

## Requisitos

- JDK 11 (las opciones de compilación usan `JavaVersion.VERSION_11`)
- Android Studio con el SDK de Android 34
- Dispositivo o emulador con Android 8.0 (API 26) o superior

## Instalación

```bash
git clone https://github.com/Pardave03/BiblioAndes.git
cd BiblioAndes
```

Abre la carpeta en Android Studio y espera a que termine la sincronización de Gradle. El archivo `local.properties` con la ruta del SDK es específico de cada equipo y no debe usarse en otro.

## Variables de entorno

No requiere variables de entorno ni credenciales.

## Cómo ejecutarlo

Desde Android Studio: selecciona la app `composeApp` con un emulador o dispositivo y pulsa **Run**.

Desde la terminal:

```bash
./gradlew :composeApp:assembleDebug
```

El APK se genera en `composeApp/build/outputs/apk/debug/`.

## Endpoints

No aplica: la aplicación no consume API REST ni base de datos.

## Autor

**Pardave03**
