# UniGestión Perú · App Docente/Admin & App Apoderado — Caso 08 (Huancayo)

Ecosistema móvil compuesto por las aplicaciones **`App Docente y Administrativo` (`:app_docente_admin`)** y **`App Apoderado` (`:app_apoderado`)**, desarrolladas en **Kotlin + Jetpack Compose + Material 3 + Room + Retrofit + Cloud Firestore** bajo arquitectura **MVVM + Offline-First**.

---

## Funcionalidades Completas

### 1. App Docente y Administrativo (`:app_docente_admin`)
- **Proyección QR Rotativo 30 s (`QrAsistenciaScreen.kt`)**: Generación de código QR firmado por sesión, conteo en vivo de estudiantes y cierre de toma con registro automático de `FALTA` (`RF-D01`, `RF-D02`).
- **Gestión de Calificaciones (`NotasScreen.kt`)**: Registro de 4 evaluaciones (`C1` 20 %, `EP` 25 %, `C2` 20 %, `EF` 35 %) en escala `0–20` con cálculo automático del Promedio Final (`RF-D08`).
- **Aprobación de Justificaciones (`JustificacionesScreen.kt`)**: Revisión de evidencias adjuntas y descuento automático en el porcentaje de inasistencias al aprobar (`RF-D03`, `RN-02`).
- **Alerta Temprana ML-01 (`AlumnosRiesgoScreen.kt` + `ModeloRiesgoML01.kt`)**: Ranking de estudiantes por probabilidad de desaprobar, simulador logístico interactivo en vivo y registro de acciones de apoyo (`TUTORIA`, `BIENESTAR`), nunca sanciones automáticas (`RN-07`).
- **Gestión Administrativa y Tablero BI (`CuposScreen.kt`, `TableroScreen.kt`, `MorosidadScreen.kt`)**: CRUD de secciones/salones/docentes, 6 KPIs institucionales y control de morosidad (`RF-D06`, `RF-D07`).

### 2. App Apoderado (`:app_apoderado`)
- **Privacidad por Vínculo (`MisAlumnosScreen.kt` + `ApoderadoConAlumnos`)**: Acceso estricto únicamente a hijos vinculados y autorizados (`RN-06`, `RF-P02`).
- **Seguimiento en Tiempo Real (`AvanceCursoScreen.kt`, `InasistenciasScreen.kt`, `AlertasScreen.kt`)**: Notas parciales/finales y alertas al **15 %** de faltas o riesgo alto (`RF-P01`, `RF-P03`).
- **Pagos QR con Banco Andino (`PagarQrScreen.kt`, `PensionesScreen.kt`)**: Pago directo sin recibir notas ni asistencias en el banco (`RN-04`, `RN-08`), desbloqueando la matrícula del alumno al instante.

---

## Arquitectura MVVM + Tiempo Real

```mermaid
flowchart LR
    DOC["App Docente/Admin\n(:app_docente_admin)"] -->|Notas, QR, Justif., ML-01| SYNC["FirestoreSync + Retrofit"]
    APO["App Apoderado\n(:app_apoderado)"] -->|Pagos QR, Lectura RN-06| SYNC
    SYNC -->|Offline-First| ROOM[("Room SQLite Local\n@Relation POJOs")]
    SYNC -->|Tiempo Real| FS[("Cloud Firestore\nunigestion-peru-a2c3c")]
    SYNC -->|API REST UUID| NEON["API Node (Render)\n-> Neon PostgreSQL"]
```

---

## Capturas

![Apps Docente y Apoderado Preview](docs/capturas/app_docente_apoderado_preview.svg)

---

## Cómo ejecutarlo (sin claves en el repositorio)

1. Clonar el repositorio y abrir la carpeta raíz en **Android Studio**.
2. Colocar `google-services.json` en `app_docente_admin/` y `app_apoderado/` *(excluidos de Git por `.gitignore` y `.aiexclude`)*.
3. Iniciar sesión con `docente@uni.pe` / `docente123`, `admin@uni.pe` / `admin123` o `apoderado@uni.pe` / `apoderado123`.
4. Ejecutar pruebas unitarias y compilar ambos módulos:

```bash
./gradlew :app_docente_admin:testDebugUnitTest :app_apoderado:testDebugUnitTest :app_docente_admin:assembleDebug :app_apoderado:assembleDebug
```
