# Acta de reunión N.º 01 — Decisiones abiertas del proyecto

| Campo | Detalle |
|---|---|
| Asignatura | Análisis y Diseño de Software – NRC 36839 |
| Proyecto | AgendaMed Renacer |
| Fecha | 16/12/2026 |
| Medio | Reunión virtual del equipo |
| Tipo | Equipo |
| Sprint | Cierre de decisiones registradas en el Sprint 2 (Jira 36839-G2, Epic G2-8) |
| Redacta | Brayan Criollo |

## Asistentes

| Nombre | Rol | Asistió |
|---|---|---|
| Esteban Santos | Líder | Sí |
| Brayan Sebastian Criollo Vega | Integrante | Sí |
| Maycol Celi | Integrante | Sí |

## Orden del día

1. Revisar las decisiones abiertas de la tabla "Dudas, acuerdos y decisiones" del P.A.R.A. en Notion.
2. Confirmar los patrones de diseño de la Unidad 2.
3. Definir el stack tecnológico y la ubicación de los entregables en el repositorio.

## Acuerdos y decisiones

| N.º | Tema | Decisión | Justificación / trade-off | Responsable |
|---|---|---|---|---|
| 1 | Patrones de diseño | Se aplican **Builder** (creación de citas: RF-CIT-01 a RF-CIT-04), **Prototype** (disponibilidad y reprogramación: RF-DIS-01, RF-DIS-02, RF-CIT-06) y **Adapter** (pasarela de pagos, correo y SMS: RF-PAG-01, RF-PAG-04, RF-CIT-08, RF-DIS-05). State, Observer y Strategy quedan para la siguiente fase. | Son los patrones asignados en la Unidad 2 y ya están documentados (PDF, PlantUML) e implementados en Java en `Unidad 2/3. CODIGO/`. La máquina de estados de RNF-06 se resuelve por ahora con una tabla de transiciones dentro de `Cita`; State la reemplazaría en la siguiente fase. | Brayan Criollo |
| 2 | Corrección del SRS | Errata con control de cambios (E-01 a E-07) en lugar de una nueva versión completa; se presenta a la docente para su aprobación (Acta 02). | Conserva la trazabilidad con los CU de nivel 0 y las historias; el costo es mantener la errata junto al PDF original. | Esteban Santos |
| 3 | Códigos RF-N0 y "nivel 0" | RF-N0-01 a RF-N0-04 son IDs de trazabilidad del grupo para los 4 CU de nivel 0; los RF derivados de un CRUD se numeran RF-CFG-01.x. | El SRS no define esos códigos; documentarlos evita confundirlos con requisitos del cliente. | Esteban Santos |
| 4 | Alcance del prototipo | El prototipo cubre los 39 RF con pantallas por rol (Paciente, Recepción, Médico, Director General y Administrador) y aplica las correcciones de la errata. | Cubrir todo el backlog permite validar los CA antes de construir; cuesta más tiempo que un flujo crítico. | Brayan Criollo |
| 5 | Arquitectura y stack | Monolito modular en capas (presentación, aplicación, dominio, infraestructura) con sesión sin estado (JWT): **Java 17 + Spring Boot 3** en el backend, **PostgreSQL 16** como base de datos y frontend web **HTML + Tailwind CSS** a partir del prototipo. | Java da continuidad al código de los patrones; el monolito modular es más simple de desplegar que microservicios y la sesión sin estado cumple RNF-05 (escalado horizontal). | Esteban Santos |
| 6 | Auditoría | La auditoría se registra dentro de la misma transacción de la operación. | Garantiza RNF-06 y RNF-13 (si falla la operación no queda auditoría huérfana); el costo es una escritura más por transacción. | Maycol Celi |
| 7 | Vocabulario de estados | Notion usa **Sin empezar / En curso / Listo**, equivalentes a **Por hacer / En curso / Listo** de Jira. | Un solo vocabulario evita diferencias entre las dos herramientas. | Brayan Criollo |
| 8 | Ubicación de documentos en el repo | Documento Base y SRS en `1. ELICITACION/1.0 Especificación RS/`; prototipo en `DT/Prototipo/`; presentación de patrones en `2. DISEÑOS/1.0 Patron de diseño/`. | Respeta la estructura de carpetas pedida por la docente. | Maycol Celi |
| 9 | Reparto de responsables | El reparto es el de Jira: 13 RF por integrante; el detalle está en cada toggle de "Sprints Jira" del P.A.R.A. | Carga equilibrada (132, 134 y 132 h). | Maycol Celi |
| 10 | Duración de los sprints | Sprints de 1 semana, de lunes a viernes; trabajo hasta el 11/12 y del 14/12 al 16/12 para ajustes y entrega (límite 17/12). | Coincide con el calendario de la materia. | Maycol Celi |

## Pendientes

| N.º | Tarea | Responsable | Jira |
|---|---|---|---|
| 1 | Presentar la errata del SRS a la docente para su aprobación | Esteban Santos | G2-8 |
| 2 | Revisión final del repositorio y entrega | Esteban Santos | G2-8 |

## Firmas

| Nombre | Firma |
|---|---|
| Esteban Santos | |
| Brayan Sebastian Criollo Vega | |
| Maycol Celi | |
