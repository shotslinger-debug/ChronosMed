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
