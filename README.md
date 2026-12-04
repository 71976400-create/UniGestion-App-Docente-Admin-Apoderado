# UniGestión Perú — App Docente & Administrativo (`:app_docente_admin`)

Aplicación Android (Kotlin + Jetpack Compose Material 3) para docentes y personal administrativo.

## Arquitectura
- **MVVM + Offline-First**: `ui/screens/` → `viewmodel/` → `repository/` → `local/` (Room) + `remote/` (Retrofit + Cloud Firestore) + `worker/` (`SyncWorker`).

## Funcionalidades Clave
- **QR Rotativo de Asistencia (RF-D01 / RF-D02)**: proyección de QR firmado cada 30 s, conteo en vivo y cierre de sesión con asignación automática de `FALTA`.
- **Calificaciones (RF-D08)**: registro de 4 evaluaciones (`C1` 20 %, `EP` 25 %, `C2` 20 %, `EF` 35 %) con cálculo automático del Promedio Final.
- **Justificaciones (RF-D03)**: revisión de evidencias adjuntas y aprobación/rechazo con impacto inmediato en el alumno.
- **Alerta Temprana ML-01 (RF-D04 / RF-D05)**: lista ordenada por riesgo de desaprobación, simulador logístico en vivo y registro de acciones de apoyo (tutoría/bienestar, RN-07).
- **Gestión Administrativa y Tablero BI (RF-D06 / RF-D07)**: CRUD de secciones/salones/docentes, KPIs institucionales y control de morosidad.

## Cómo ejecutar
1. Colocar `google-services.json` en `app_docente_admin/`.
2. Ejecutar `:app_docente_admin` (`docente@uni.pe` / `docente123` o `admin@uni.pe` / `admin123`).

---

# UniGestión Perú — App Apoderado (`:app_apoderado`)

Aplicación Android (Kotlin + Jetpack Compose Material 3) para padres de familia y tutores.

## Arquitectura
- **MVVM + Offline-First**: `ui/screens/` → `viewmodel/` → `repository/` → `local/` (Room + `@Relation` `ApoderadoConAlumnos`) + `remote/` (Retrofit + Cloud Firestore) + `worker/`.

## Funcionalidades Clave
- **Privacidad por Vínculo (RN-06 / RF-P02)**: acceso estricto únicamente a los alumnos vinculados y autorizados (`alumnos_vinculados`).
- **Avance Académico e Inasistencias (RF-P01)**: visualización de notas (`C1, EP, C2, EF`), promedios y porcentaje de faltas por curso.
- **Alertas Tempranas (RF-P03)**: notificaciones al 10 % / 15 % de inasistencias y alertas de riesgo alto con recomendaciones de apoyo.
- **Pagos QR con Banco Andino (RF-P04 / RN-04 / RN-08)**: pago de pensiones con confirmación bancaria y constancia inmediata (desbloquea matrícula en App Alumno).

## Cómo ejecutar
1. Colocar `google-services.json` en `app_apoderado/`.
2. Ejecutar `:app_apoderado` (`apoderado@uni.pe` / `apoderado123`).
