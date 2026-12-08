# ChronosMed

Aplicación móvil nativa para Android (**Jetpack Compose**, **MVVM**, **Clean Architecture**, **Hilt**, **Room Offline-First**, **WorkManager** y **FCM**) orientada al expediente clínico y seguimiento de pacientes crónicos con operación sin conexión, respaldo de recetas médicas, acceso biométrico y compartición de expedientes con consentimiento del paciente.

## Integrantes del Equipo (Modalidad Parejas — 50% / 50%)

- **Tovilla González Angel Gabriel** (Matrícula: `253460`)
- **Salazar Gumeta Emmanuel Alejandro** (Matrícula: `253448`)

**Universidad Politécnica de Chiapas (UP Chiapas)** · Ingeniería en Tecnologías de la Información e Innovación Digital (4to Cuatrimestre) · Desarrollo de Aplicaciones Móviles — Dr. Alí López.

## Repositorios y Servicios en Producción

- **App Android (`ChronosMed`)**: `https://github.com/shotslinger-debug/ChronosMed`
- **Backend API (`ChronosMed-API`)**: `https://github.com/253448-spec/chronosmed-api`
- **API REST en Producción (HTTPS / Render)**: `https://chronosmed-api.onrender.com/`
- **Documentación Swagger / OpenAPI**: `https://chronosmed-api.onrender.com/api/docs`

## Reparto de Responsabilidades (50% / 50%)

| Módulo / Capa del Proyecto | Tovilla González Angel Gabriel (`253460`) | Salazar Gumeta Emmanuel Alejandro (`253448`) |
| :--- | :---: | :---: |
| **Backend API REST (HTTPS, JWT, SQLite, FCM Admin, Swagger, Render)** | **Responsable** (`auth`, `devices`, FCM Admin, `patients/records`, `recipe_history`, `record_shares`) | **Responsable** (`medications/logs`, `measurements`, `contact`, `403`, Swagger, despliegue en Render) |
| **Hilt Core, Retrofit 3 (`kotlinx.serialization`) y Room SSOT** | **Responsable** | Colaborador |
| **Módulo Auth, Roles (`DOCTOR`/`PACIENTE`), DataStore, Tema y Biometría** | **Responsable** | Colaborador |
| **Navegación por Rol (`AppNavHost`) y Recepción Push FCM** | Colaborador | **Responsable** |
| **Hardware Familia 1 (Continuo): Sensor de Luz (`Sensor.TYPE_LIGHT`)** | **Responsable** | - |
| **Hardware Familia 2 (Respuesta Única): `CameraX` (`takePicture`) + `BiometricPrompt`** | Colaborador (`BiometricPrompt`) | **Responsable** (`CameraX`) |
| **Hardware Familia 3 (Actuador): Vibración Háptica (`VibratorManager`)** | **Responsable** | - |
| **Proceso 1: Expedientes, Control Médico, Recetas y Compartir con Consentimiento (`DOCTOR`)** | **Responsable** | Colaborador (Push FCM y mejoras de expediente) |
| **Proceso 2: Bitácora Paciente Offline (`Room` + `@HiltWorker` + Foto + Recordatorios)** | Colaborador (Room/Worker/Receta) | **Responsable** (UI/VM + CameraX + Mediciones) |
| **Proceso 3: Gráfica de Evolución + Media, Contáctame y Estados UI** | **Responsable** (Gráfica + `CalculateClinicalTrendUseCase`) | **Responsable** (Contáctame + Intents + Estados UI) |
| **Pruebas Unitarias en JVM (`UseCases` y `ViewModels` con Fakes / `MockWebServer`)** | **Responsable** (`UseCases`: Auth, Tendencia/Media, Hardware) | **Responsable** (`ViewModels`, `PendingSyncProcessor`, `OfflineFirstPatientPlanRepository`) |

## Arquitectura y Stack Tecnológico

- **UI**: Jetpack Compose + Material 3 + `ChronosMedTheme` (Sistema / Claro / Oscuro Nocturno en `DataStore`).
- **Arquitectura**: MVVM + Clean Architecture (`data/`, `domain/model`, `domain/repository`, `domain/usecase`, `presentation/`, `di/`) + UDF (`StateFlow` con backing property y `collectAsStateWithLifecycle()`).
- **DI**: Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@HiltWorker`, `@Binds`, `@Provides`, `@Singleton`).
- **Red y Serialización**: Retrofit 3 + `kotlinx.serialization` + OkHttp (`AuthInterceptor` JWT + `UnauthorizedInterceptor` HTTP 401).
- **Persistencia y Sincronización**: Room (`ChronosMedDatabase`) como Single Source of Truth + `WorkManager` (`PendingSyncWorker`, `AppointmentReminderWorker`).
- **Hardware (3 familias del temario + biometría)**:
  1. *Flujo continuo*: `Sensor.TYPE_LIGHT` (`callbackFlow` + `.clone()` + `awaitClose`).
  2. *Respuesta única*: `CameraX` (`takePicture` con `suspendCancellableCoroutine`) + `BiometricPrompt`.
  3. *Actuador*: `VibratorManager` (`suspend fun` con `try / finally { cancel() }`).
- **Notificaciones Push**: Firebase Cloud Messaging (`ChronosMedMessagingService`, canal `chronosmed_alerts`, Deep Links y registro/desvinculación automática en `/api/devices`).

## Endpoints Consumidos (`https://chronosmed-api.onrender.com/`)

| Método y Ruta | Rol | Descripción |
| :--- | :---: | :--- |
| `POST /api/auth/register` / `POST /api/auth/login` | Público | Registro e inicio de sesión con emisión de JWT. |
| `GET /api/users/me` | Ambos | Perfil del usuario autenticado. |
| `POST /api/devices` · `DELETE /api/devices` | Ambos | Registro y desvinculación de token FCM. |
| `GET /api/patients/records` | `DOCTOR` | Lista expedientes propios y compartidos con estado `ACCEPTED`. |
| `POST /api/patients/records` · `PUT /api/patients/records/:id` | `DOCTOR` | Crea/actualiza control médico, foto de receta (`recipePhotoData`) e historial (`recipe_history`). |
| `POST /api/patients/records/:id/share` | `DOCTOR` | Envía solicitud `PENDING` para compartir expediente con otro médico. |
| `GET /api/patients/:id/evolution` | `DOCTOR` | Serie histórica de mediciones, logs fotográficos y lista cronológica de recetas. |
| `GET /api/patients/my-record` | `PACIENTE` | Plan médico vigente y receta médica más reciente para caché Room. |
| `GET /api/patients/my-share-requests` | `PACIENTE` | Consulta solicitudes pendientes de expedientes compartidos. |
| `POST /api/patients/my-share-requests/:shareId/respond` | `PACIENTE` | Acepta o rechaza el permiso para compartir expediente. |
| `POST /api/measurements` | `PACIENTE` | Registra mediciones (glucosa, presión, FC, SpO₂, peso) con timestamp automático. |
| `POST /api/medications/logs` | `PACIENTE` | Registra toma de medicamento con fotografía (`multipart/form-data`). |
| `POST /api/contact` | Ambos | Envía mensaje del módulo Contáctame (+ Intents a correo, teléfono y WhatsApp). |

## Configuración de Entorno y Ejecución

1. Clonar el repositorio y abrirlo en **Android Studio** (JDK 17 / AGP 9.5+ / Gradle 9.6).
2. La URL base de producción está configurada en `app/build.gradle.kts` (`API_BASE_URL = "https://chronosmed-api.onrender.com/"`). No existen secretos ni tokens en el código fuente.
3. `app/google-services.json` permanece únicamente en local (excluido en `.gitignore`); la cuenta de servicio de Firebase Admin vive exclusivamente en las variables de entorno de Render (`FIREBASE_SERVICE_ACCOUNT_JSON`).
4. Ejecutar pruebas unitarias y compilar el APK:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

## Demostración del Modo Offline y Sincronización

1. Con conexión activa, iniciar sesión como **Paciente** para sincronizar y cachear el plan médico (y receta vigente) en Room (`patient_plan`).
2. Activar **Modo Avión**: el plan y receta siguen visibles desde Room.
3. Capturar una fotografía de medicación con `CameraX` (`LogMedicationWithPhotoUseCase`) — verificando el aviso de luz baja (`< 15 lx`) y la confirmación háptica — y registrar una medición (`SaveMeasurementUseCase`). Ambos quedan en Room con estado `PENDING_UPLOAD`.
4. Desactivar **Modo Avión**: `PendingSyncWorker` (`NetworkType.CONNECTED`, `BackoffPolicy.EXPONENTIAL`) sincroniza la cola pendiente y marca `SYNCED` únicamente al recibir HTTP `2xx`.

## Pruebas Unitarias en JVM (`52/52` en verde)

- `AuthViewModelTest`, `LoginUseCaseTest`, `RegisterUseCaseTest`, `LogoutUseCaseTest`
- `DoctorViewModelTest`, `CalculateClinicalTrendUseCaseTest`
- `PatientTrackingViewModelTest`, `OfflineFirstPatientPlanRepositoryTest`
- `SaveMeasurementUseCaseTest`, `LogMedicationWithPhotoUseCaseTest`, `PendingSyncProcessorTest`
- `SendContactMessageUseCaseTest`, `FcmDeviceRepositoryTest`, `FcmDeepLinkParserTest`
- `ObserveAmbientLightUseCaseTest`, `TriggerHapticPulseUseCaseTest`, `CaptureMedicationPhotoUseCaseTest`
