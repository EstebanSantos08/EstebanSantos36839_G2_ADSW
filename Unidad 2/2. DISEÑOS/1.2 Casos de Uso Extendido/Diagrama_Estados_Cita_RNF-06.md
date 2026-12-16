# Diagrama de estados de la cita (RNF-06)

Proyecto: AgendaMed Renacer · Grupo 2 · Fuente: SRS v4.0, RNF-06 y tabla 10.1 "Transiciones de estado de la cita".

Diagrama: `puml/estados_cita_RNF-06.puml`

## Estados

| Estado | Tipo | Significado |
|---|---|---|
| PRE_RESERVADA | Intermedio | Slot bloqueado 10 minutos mientras el paciente elige cómo pagar |
| PENDIENTE_PAGO | Intermedio | Cita agendada que se paga en caja o en línea antes de la atención |
| CONFIRMADA | Intermedio | Cita pagada; lista para ser atendida |
| EXPIRADA | Final | La pre-reserva venció sin acción |
| CANCELADA | Final | Cancelada por el paciente (más de 4 h) o automáticamente (sin confirmación a 2 h) |
| CANCELADA_CENTRO | Final | Cancelada por la clínica |
| ATENDIDA | Final | El médico registró la atención |
| AUSENTE | Final | El paciente no se presentó o la cita quedó sin registro al cierre de la jornada |

## Transiciones permitidas (tabla 10.1 del SRS)

| Estado origen | Evento | Estado destino | Requisito |
|---|---|---|---|
| (nueva) | Selección de slot en el portal | PRE_RESERVADA | RF-CIT-02 |
| PRE_RESERVADA | Pago en línea aprobado | CONFIRMADA | RF-PAG-01 |
| PRE_RESERVADA | Paciente elige pagar en caja | PENDIENTE_PAGO | RF-CIT-02 |
| PRE_RESERVADA | Vencen los 10 minutos | EXPIRADA | RF-CIT-02 |
| (nueva) | Agendamiento por Recepción | PENDIENTE_PAGO | RF-CIT-03 |
| (nueva) | Walk-in con pago en caja | CONFIRMADA | RF-CIT-04 |
| PENDIENTE_PAGO | Pago en línea o en caja | CONFIRMADA | RF-PAG-01, RF-PAG-02 |
| PENDIENTE_PAGO | Sin confirmación a 2 horas del inicio | CANCELADA | RF-CIT-08 |
| PENDIENTE_PAGO, CONFIRMADA | Cancelación con más de 4 horas | CANCELADA | RF-CIT-05 |
| PENDIENTE_PAGO, CONFIRMADA | Cancelación por el centro | CANCELADA_CENTRO | RF-CIT-07 |
| CONFIRMADA | Atención registrada | ATENDIDA | RF-DIS-04 |
| CONFIRMADA, PENDIENTE_PAGO | Ausencia registrada o cierre de jornada | AUSENTE | RF-DIS-04 |

## Reglas de diseño

- El estado no se edita directamente: la clase `Cita` solo cambia de estado por `transicionar(evento)`, que consulta la tabla anterior y rechaza cualquier transición no definida (RNF-06, CA-02).
- Cada transición se guarda en `HistorialEstadoCita` y en la auditoría con usuario o proceso, fecha y hora (RNF-13, CA-03).
- Reprogramar (RF-CIT-06) no es una transición: se clona la cita con el patrón Prototype y se conserva el estado.
- Corrección de un registro de atención hasta 24 h después (RF-DIS-04): según la errata del SRS (`1. ELICITACION/1.0 Especificación RS/Errata_SRS_v4.0_G2.md`, E-01), ATENDIDA y AUSENTE siguen siendo finales para cualquier evento del ciclo de vida; la única excepción es la corrección ATENDIDA ↔ AUSENTE que hace el médico tratante dentro de las 24 h siguientes al inicio de la cita, con motivo obligatorio y registro en la auditoría.
