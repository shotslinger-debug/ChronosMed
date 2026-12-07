# ChronosMed

Aplicación móvil nativa para Android (*Compose-First*, MVVM, Clean Architecture e inyección de dependencias con **Hilt**) orientada al expediente clínico y seguimiento de pacientes crónicos.

## Integrantes del Equipo (Modalidad Parejas — 50% / 50%)

* **Tovilla González Angel Gabriel** (Matrícula: `253460`)
* **Salazar Gumeta Emmanuel Alejandro** (Matrícula: `253448`)

## Reparto de Responsabilidades

| Módulo / Capa del Proyecto | Tovilla González Angel Gabriel (`253460`) | Salazar Gumeta Emmanuel Alejandro (`253448`) |
| :--- | :---: | :---: |
| **Backend API REST (HTTPS, JWT, BD, FCM Admin, Swagger)** | **Responsable** (`auth`, `devices`, FCM Admin SDK, `patients/records`) | **Responsable** (`medications/logs`, `measurements`, `contact`, autorización `403`, Swagger) |
| **Hilt Core, Retrofit 3 (`kotlinx.serialization`) y Room SSOT** | **Responsable** | Colaborador |
| **Módulo Auth, Roles (`DOCTOR` / `PACIENTE`), DataStore y Tema** | **Responsable** | Colaborador |
| **Navegación por Rol (`AppNavHost`) y Recepción Push FCM** | Colaborador | **Responsable** |
| **Hardware Familia 1 (Continuo): Sensor de Luz (`TYPE_LIGHT`)** | **Responsable** | - |
| **Hardware Familia 2 (Respuesta Única): `CameraX` (`takePicture`)** | - | **Responsable** |
| **Hardware Familia 3 (Actuador): Vibración Háptica (`VibratorManager`)** | **Responsable** | - |
| **Proceso 1: Expedientes y Control Médico (`DOCTOR`)** | **Responsable** (API/Room/UI/VM) | Colaborador (Push FCM al paciente) |
| **Proceso 2: Bitácora Paciente Offline (`Room` + `@HiltWorker` + Foto + Fecha Auto)** | Colaborador (Room/Worker) | **Responsable** (UI/VM + CameraX + Registro) |
| **Proceso 3: Gráfica de Líneas, Media/Comparativa, Contáctame y Estados UI** | **Responsable** (Gráfica + `CalculateClinicalTrendUseCase`) | **Responsable** (Contáctame + Intents + Estados UI) |
| **Pruebas Unitarias en JVM (`UseCases` y `ViewModels` con Fakes)** | **Responsable** (`UseCases`: Auth, Tendencia/Media, Hardware) | **Responsable** (`ViewModels`: Bitácora, Evolución, Login) |

## Configuración de Entorno (Sin Secretos)

- **URL base de API (Producción HTTPS)**: `https://chronosmed-api.onrender.com/` (Swagger UI: `https://chronosmed-api.onrender.com/api/docs`), definida en `app/build.gradle.kts` mediante `buildConfigField("String", "API_BASE_URL", ...)` y consumida por `NetworkModule`. No almacenar tokens ni contraseñas en el código fuente; el JWT se guarda en tiempo de ejecución vía `DataStoreSessionManagerImpl`.
- **Firebase / FCM**: `app/google-services.json` se mantiene únicamente en local (excluido en `.gitignore`) junto con el plugin `com.google.gms.google-services`; la cuenta de servicio de Firebase Admin vive únicamente en las variables de entorno del backend (`FIREBASE_SERVICE_ACCOUNT_JSON`).

## Comandos de Verificación

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

## Endpoints Consumidos por Bitácora y Contacto

| Método y Ruta | Uso en la App | Capa / Archivo |
| :--- | :--- | :--- |
| `GET /api/patients/my-record` | Consulta y cachea en Room (`patient_plan`) el plan médico del paciente. | `PatientPlanApiService` |
| `POST /api/measurements` | Sube mediciones pendientes de glucosa y presión arterial desde `PendingSyncWorker`. | `TrackingRemoteApiService` |
| `POST /api/medications/logs` | Sube tomas pendientes con evidencia fotográfica (`multipart/form-data`) y timestamp original. | `TrackingRemoteApiService` |
| `POST /api/contact` | Envía mensajes del módulo Contáctame. | `ContactApiService` |

## Demostración del Modo Offline y Sincronización

1. Con conexión activa, abrir la bitácora del paciente para sincronizar y cachear el plan médico en Room (`patient_plan`).
2. Activar **Modo Avión** en el dispositivo.
3. Verificar que el último plan médico sigue visible desde Room.
4. Capturar una fotografía de medicación con CameraX y registrar la toma (`LogMedicationWithPhotoUseCase`); comprobar el aviso de luz baja si `ambientLux < 15 lx` y la confirmación háptica.
5. Registrar una medición de glucosa o presión arterial (`SaveMeasurementUseCase`); ambos registros quedan en Room con estado `PENDING_UPLOAD` y timestamp automático.
6. Desactivar **Modo Avión**: WorkManager (`PendingSyncWorker`, con `NetworkType.CONNECTED` y `BackoffPolicy.EXPONENTIAL`) ejecuta `PendingSyncProcessor` y marca como `SYNCED` únicamente los registros confirmados con respuesta exitosa.

## Pruebas Unitarias Realizadas

- `OfflineFirstPatientPlanRepositoryTest`: refresco exitoso con `MockWebServer` y conservación de caché en modo offline.
- `SaveMeasurementUseCaseTest`: validaciones de glucosa/presión, timestamp automático y estado `PENDING_UPLOAD`.
- `LogMedicationWithPhotoUseCaseTest`: persistencia offline de toma con foto y mapeo al contrato remoto.
- `PendingSyncProcessorTest`: reintentos parciales con `MockWebServer` e idempotencia tras marcar `SYNCED`.
- `SendContactMessageUseCaseTest`: validación de asunto/mensaje y envío a `POST /api/contact`.
- `PatientTrackingViewModelTest`: carga de plan, plan vacío, error/reintento, validaciones, guardado offline, háptica y sensor de luz con fakes.
- `DoctorViewModelTest`: evolución actual/anterior, tendencia `IMPROVED`, estado vacío `NO_DATA` y guardado con háptica.
