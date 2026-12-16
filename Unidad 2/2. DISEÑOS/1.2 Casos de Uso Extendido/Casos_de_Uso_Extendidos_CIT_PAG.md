# Casos de uso extendidos — Módulos CIT y PAG

Proyecto: AgendaMed Renacer · ADSW NRC 36839 · Grupo 2
Fuente: SRS v4.0 (Propuesta 1), historias de usuario y backlog del equipo. Cada caso de uso corresponde a un requisito funcional y a su historia en Jira.

Formato de cada caso: identificación, actores, precondiciones, flujo básico, flujos alternativos (uno por criterio de aceptación que describe una excepción), postcondiciones, RNF y patrón de diseño aplicado. Los diagramas PlantUML están en la carpeta `puml/` (un diagrama de casos de uso por módulo y un diagrama de actividad por caso de uso).

## Índice

| CU | Requisito | Nombre | Jira | Prioridad | Diagrama de actividad |
|---|---|---|---|---|---|
| CU-CIT-01 | RF-CIT-01 | Buscar Disponibilidad | [G2-29](https://maycolgomez02.atlassian.net/browse/G2-29) | Imprescindible | `puml/act_RF_CIT_01.puml` |
| CU-CIT-02 | RF-CIT-02 | Pre-reservar Cita | [G2-30](https://maycolgomez02.atlassian.net/browse/G2-30) | Imprescindible | `puml/act_RF_CIT_02.puml` |
| CU-CIT-03 | RF-CIT-03 | Agendar Cita por Recepción | [G2-31](https://maycolgomez02.atlassian.net/browse/G2-31) | Imprescindible | `puml/act_RF_CIT_03.puml` |
| CU-CIT-04 | RF-CIT-04 | Agendar Walk-in | [G2-32](https://maycolgomez02.atlassian.net/browse/G2-32) | Debería tener | `puml/act_RF_CIT_04.puml` |
| CU-CIT-05 | RF-CIT-05 | Cancelar Cita | [G2-33](https://maycolgomez02.atlassian.net/browse/G2-33) | Imprescindible | `puml/act_RF_CIT_05.puml` |
| CU-CIT-06 | RF-CIT-06 | Reprogramar Cita | [G2-34](https://maycolgomez02.atlassian.net/browse/G2-34) | Debería tener | `puml/act_RF_CIT_06.puml` |
| CU-CIT-07 | RF-CIT-07 | Cancelar Cita por el Centro | [G2-35](https://maycolgomez02.atlassian.net/browse/G2-35) | Debería tener | `puml/act_RF_CIT_07.puml` |
| CU-CIT-08 | RF-CIT-08 | Recibir Recordatorio y Confirmar Asistencia | [G2-36](https://maycolgomez02.atlassian.net/browse/G2-36) | Imprescindible | `puml/act_RF_CIT_08.puml` |
| CU-PAG-01 | RF-PAG-01 | Pagar Cita en Línea | [G2-37](https://maycolgomez02.atlassian.net/browse/G2-37) | Imprescindible | `puml/act_RF_PAG_01.puml` |
| CU-PAG-02 | RF-PAG-02 | Procesar Pago en Caja | [G2-38](https://maycolgomez02.atlassian.net/browse/G2-38) | Imprescindible | `puml/act_RF_PAG_02.puml` |
| CU-PAG-03 | RF-PAG-03 | Generar Recibo | [G2-39](https://maycolgomez02.atlassian.net/browse/G2-39) | Imprescindible | `puml/act_RF_PAG_03.puml` |
| CU-PAG-04 | RF-PAG-04 | Registrar Reembolso | [G2-40](https://maycolgomez02.atlassian.net/browse/G2-40) | Debería tener | `puml/act_RF_PAG_04.puml` |

## Diagramas de casos de uso de los módulos

- `puml/cu_CIT_Gestionar_Citas.puml` — Gestionar Citas (8 casos de uso, con sus <<include>> y <<extend>>).
- `puml/cu_PAG_Gestionar_Pagos.puml` — Gestionar Pagos (4 casos de uso).
- `puml/estados_cita_RNF-06.puml` — Diagrama de estados de la cita (RNF-06), ver `Diagrama_Estados_Cita_RNF-06.md`.


## CU-CIT-01 Buscar Disponibilidad (RF-CIT-01)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-01 · Jira G2-29 |
| Caso de uso del SRS | Buscar Disponibilidad (N2 – Gestionar Citas) |
| Actor(es) | Paciente y Recepcionista (a través de los casos de uso que lo incluyen) |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | Caso de uso incluido por RF-CIT-02, RF-CIT-03 y RF-CIT-06. |
| Historia | Como paciente o recepcionista, necesito buscar horarios libres por sucursal, especialidad, tipo de visita, médico, fecha y hora, así podré elegir una cita sin pasar por llamadas ni listas manuales. |
| RNF asociados | RNF-02, RNF-04 |
| Patrón de diseño | Builder (los filtros arman el criterio de búsqueda paso a paso) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir buscar horarios disponibles siguiendo el flujo sucursal, especialidad, tipo de visita, médico, fecha y hora.

**Precondiciones**

- Existe al menos una sucursal activa con médicos y bloques de disponibilidad publicados (RF-CFG-01, RF-DIS-01).

**Flujo básico**

1. Seleccionar la sucursal.
2. Seleccionar especialidad y tipo de visita.
3. Filtrar por médico, fecha y hora (opcional).
4. Mostrar solo slots libres dentro del horario y los bloques del médico.
5. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-01)** — Si un paciente en la búsqueda y no ha seleccionado sucursal: el sistema no habilita la selección de especialidad.
- **A2 (CA-03)** — Si un slot con una pre-reserva vigente de otro paciente y se ejecuta la búsqueda: ese slot no aparece como disponible.
- **A3 (CA-04)** — Si la búsqueda en el portal del paciente y se muestran los resultados: no aparece ningún slot que inicie en menos de 2 horas.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado un paciente en la búsqueda, cuando no ha seleccionado sucursal, entonces el sistema no habilita la selección de especialidad.
- CA-02: Dado una sucursal, especialidad y tipo de visita seleccionados, cuando se ejecuta la búsqueda, entonces el sistema muestra en un máximo de 2 segundos solo slots libres dentro del horario global y de los bloques del médico.
- CA-03: Dado un slot con una pre-reserva vigente de otro paciente, cuando se ejecuta la búsqueda, entonces ese slot no aparece como disponible.
- CA-04: Dado la búsqueda en el portal del paciente, cuando se muestran los resultados, entonces no aparece ningún slot que inicie en menos de 2 horas.

**Postcondición:** Se muestran solo los slots libres que cumplen los filtros.

**Diagrama:** `puml/act_RF_CIT_01.puml`

---

## CU-CIT-02 Pre-reservar Cita (RF-CIT-02)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-02 · Jira G2-30 |
| Caso de uso del SRS | Pre-reservar Cita (N2 – Gestionar Citas) |
| Actor(es) | Paciente |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | Incluye (<<include>>) RF-CIT-01 Buscar Disponibilidad. |
| Historia | Como paciente, necesito reservar temporalmente un horario y elegir si pago en línea o en caja, así podré asegurar mi cupo mientras completo el pago, sin dobles reservas. |
| RNF asociados | RNF-02, RNF-04, RNF-06 |
| Patrón de diseño | Builder (CitaBuilder construye la cita PRE_RESERVADA con su expiración de 10 min) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir al paciente autenticado reservar temporalmente un slot y elegir si paga en línea o en caja.

**Precondiciones**

- El paciente inició sesión (RF-SIS-01) y aceptó el consentimiento vigente (RF-PAC-02).

**Flujo básico**

1. Buscar disponibilidad (RF-CIT-01).
2. Seleccionar un slot libre.
3. Bloquear el slot durante 10 minutos.
4. Elegir pago en línea o en caja.
5. Liberar el slot si vence el plazo (EXPIRADA).
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-02)** — Si dos pacientes que seleccionan el mismo slot simultáneamente y se procesan las solicitudes: solo uno obtiene la pre-reserva y el otro recibe 'El horario seleccionado ya no está disponible'.
- **A2 (CA-03)** — Si una pre-reserva vigente y el paciente elige 'Pagar en caja': la cita pasa a PENDIENTE_PAGO y el sistema le notifica que debe confirmar asistencia y pagar antes de la atención.
- **A3 (CA-04)** — Si una pre-reserva sin acción durante 10 minutos y vence el plazo: el sistema libera el slot y la pre-reserva pasa a EXPIRADA.
- **A4 (CA-05)** — Si un paciente con 2 citas futuras en PENDIENTE_PAGO y intenta pre-reservar otra con pago en caja: el sistema solo le permite la opción 'Pagar en línea'.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado un paciente autenticado, cuando selecciona un slot disponible, entonces el sistema lo bloquea durante exactamente 10 minutos y muestra el tiempo restante.
- CA-02: Dado dos pacientes que seleccionan el mismo slot simultáneamente, cuando se procesan las solicitudes, entonces solo uno obtiene la pre-reserva y el otro recibe 'El horario seleccionado ya no está disponible'.
- CA-03: Dado una pre-reserva vigente, cuando el paciente elige 'Pagar en caja', entonces la cita pasa a PENDIENTE_PAGO y el sistema le notifica que debe confirmar asistencia y pagar antes de la atención.
- CA-04: Dado una pre-reserva sin acción durante 10 minutos, cuando vence el plazo, entonces el sistema libera el slot y la pre-reserva pasa a EXPIRADA.
- CA-05: Dado un paciente con 2 citas futuras en PENDIENTE_PAGO, cuando intenta pre-reservar otra con pago en caja, entonces el sistema solo le permite la opción 'Pagar en línea'.

**Postcondición:** La cita queda PRE_RESERVADA (10 min), PENDIENTE_PAGO o, si vence el plazo, EXPIRADA.

**Diagrama:** `puml/act_RF_CIT_02.puml`

---

## CU-CIT-03 Agendar Cita por Recepción (RF-CIT-03)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-03 · Jira G2-31 |
| Caso de uso del SRS | Agendar Cita por Recepción (N2 – Gestionar Citas) |
| Actor(es) | Recepcionista |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | Incluye (<<include>>) RF-CIT-01 Buscar Disponibilidad. |
| Historia | Como recepcionista, necesito agendar citas para cualquier paciente registrado, en cualquier sucursal, por teléfono o en persona, así podré atender a quien no usa el portal sin ser el cuello de botella. |
| RNF asociados | RNF-02, RNF-04, RNF-06 |
| Patrón de diseño | Builder (DirectorCita arma la cita de Recepción con la anotación del agendador) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir a la Recepcionista agendar citas para cualquier paciente registrado, en cualquiera de las sucursales, a solicitud telefónica o presencial.

**Precondiciones**

- La Recepcionista inició sesión.
- El paciente está registrado (RF-PAC-01).

**Flujo básico**

1. Buscar al paciente (RF-PAC-04).
2. Buscar disponibilidad (RF-CIT-01).
3. Seleccionar el slot y agendar en PENDIENTE_PAGO.
4. Enviar correo y SMS al paciente.
5. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-03)** — Si una cita agendada que inicia en menos de 2 horas y se guarda: el sistema la registra con asistencia confirmada.
- **A2 (CA-04)** — Si el slot fue tomado por otro usuario segundos antes y la Recepcionista intenta guardar: el sistema rechaza la operación mostrando 'El horario seleccionado ya no está disponible'.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado un paciente registrado y un slot disponible, cuando la Recepcionista agenda la cita, entonces el sistema la crea en PENDIENTE_PAGO con la anotación 'Agendada por: Recepcionista \[nombre\]'.
- CA-02: Dado una cita agendada por Recepción, cuando se guarda, entonces el sistema envía al paciente un correo y un SMS con los datos de la cita.
- CA-03: Dado una cita agendada que inicia en menos de 2 horas, cuando se guarda, entonces el sistema la registra con asistencia confirmada.
- CA-04: Dado que el slot fue tomado por otro usuario segundos antes, cuando la Recepcionista intenta guardar, entonces el sistema rechaza la operación mostrando 'El horario seleccionado ya no está disponible'.

**Postcondición:** La cita queda en PENDIENTE_PAGO con la anotación «Agendada por: Recepcionista [nombre]» y el paciente notificado.

**Diagrama:** `puml/act_RF_CIT_03.puml`

---

## CU-CIT-04 Agendar Walk-in (RF-CIT-04)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-04 · Jira G2-32 |
| Caso de uso del SRS | Agendar Walk-in (N2 – Gestionar Citas) |
| Actor(es) | Recepcionista |
| Prioridad MoSCoW | Debería tener |
| Relaciones | — |
| Historia | Como recepcionista, necesito agendar de inmediato a quien llega sin cita en las sucursales habilitadas, así podré atender la demanda espontánea del sector. |
| RNF asociados | RNF-04, RNF-06 |
| Patrón de diseño | Builder (DirectorCita arma la cita walk-in CONFIRMADA) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir a la Recepcionista agendar de inmediato a un paciente que llega sin cita previa, en las sucursales habilitadas para atención walk-in.

**Precondiciones**

- La Recepcionista inició sesión en una sucursal con el indicador «Atiende walk-in» activo.
- El paciente está registrado (RF-PAC-01).

**Flujo básico**

1. Verificar que la sucursal atiende walk-in.
2. Buscar al paciente.
3. Seleccionar un slot libre del día.
4. Registrar el pago.
5. Confirmar la cita y notificar al médico.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-01)** — Si una sucursal sin el indicador 'Atiende walk-in' y la Recepcionista intenta agendar un walk-in: el sistema no habilita la opción.
- **A2 (CA-02)** — Si una fecha distinta al día en curso y se intenta agendar un walk-in: el sistema rechaza la operación.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una sucursal sin el indicador 'Atiende walk-in', cuando la Recepcionista intenta agendar un walk-in, entonces el sistema no habilita la opción.
- CA-02: Dado una fecha distinta al día en curso, cuando se intenta agendar un walk-in, entonces el sistema rechaza la operación.
- CA-03: Dado un paciente registrado y un slot libre hoy, cuando la Recepcionista registra el walk-in y el pago, entonces la cita queda CONFIRMADA y el médico recibe la notificación.

**Postcondición:** La cita walk-in queda CONFIRMADA con asistencia confirmada y el médico notificado.

**Diagrama:** `puml/act_RF_CIT_04.puml`

---

## CU-CIT-05 Cancelar Cita (RF-CIT-05)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-05 · Jira G2-33 |
| Caso de uso del SRS | Cancelar Cita (N2 – Gestionar Citas) |
| Actor(es) | Paciente, Recepcionista |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | — |
| Historia | Como paciente (o recepcionista a solicitud del paciente), necesito cancelar una cita con la anticipación mínima, así podré liberar el cupo de inmediato y reducir las cancelaciones de último minuto. |
| RNF asociados | RNF-06, RNF-13 |
| Patrón de diseño | Adapter (Notificador envía la cancelación por correo y SMS) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir al paciente, o a la Recepcionista a solicitud del paciente, cancelar una cita con la anticipación mínima establecida, liberando el cupo de inmediato.

**Precondiciones**

- Existe una cita del paciente en PENDIENTE_PAGO o CONFIRMADA.

**Flujo básico**

1. Seleccionar la cita.
2. Verificar que faltan más de 4 horas.
3. Seleccionar el motivo de cancelación.
4. Cambiar la cita a CANCELADA y liberar el cupo.
5. Generar la solicitud de reembolso si estaba pagada.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-02)** — Si una cita que inicia en 4 horas o menos y se intenta cancelar: el sistema rechaza la acción mostrando 'La cita no puede cancelarse con menos de 4 horas de anticipación'.
- **A2 (CA-03)** — Si una cancelación sin motivo seleccionado y se intenta confirmar: el sistema rechaza la acción.
- **A3 (CA-04)** — Si una cita pagada que se cancela dentro del plazo y se confirma la cancelación: el sistema genera una solicitud de reembolso del 100% del pago.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una cita CONFIRMADA que inicia en más de 4 horas, cuando el paciente la cancela indicando un motivo, entonces la cita pasa a CANCELADA y el cupo aparece disponible de inmediato.
- CA-02: Dado una cita que inicia en 4 horas o menos, cuando se intenta cancelar, entonces el sistema rechaza la acción mostrando 'La cita no puede cancelarse con menos de 4 horas de anticipación'.
- CA-03: Dado una cancelación sin motivo seleccionado, cuando se intenta confirmar, entonces el sistema rechaza la acción.
- CA-04: Dado una cita pagada que se cancela dentro del plazo, cuando se confirma la cancelación, entonces el sistema genera una solicitud de reembolso del 100% del pago.

**Postcondición:** La cita queda CANCELADA, el cupo liberado y, si estaba pagada, se genera la solicitud de reembolso.

**Diagrama:** `puml/act_RF_CIT_05.puml`

---

## CU-CIT-06 Reprogramar Cita (RF-CIT-06)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-06 · Jira G2-34 |
| Caso de uso del SRS | Reprogramar Cita (N2 – Gestionar Citas) |
| Actor(es) | Paciente, Recepcionista |
| Prioridad MoSCoW | Debería tener |
| Relaciones | Incluye (<<include>>) RF-CIT-01 Buscar Disponibilidad. |
| Historia | Como paciente o recepcionista, necesito cambiar fecha, hora, médico o sucursal de una cita conservando su estado y su pago, así podré no perder la cita ni el dinero al reagendar. |
| RNF asociados | RNF-04, RNF-06 |
| Patrón de diseño | Prototype (la cita se clona y se reprograma sobre la copia; si falla, la original no cambia) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir cambiar la fecha, hora, médico o sucursal de una cita de la misma especialidad, conservando su estado y su pago.

**Precondiciones**

- Existe una cita del paciente en PENDIENTE_PAGO o CONFIRMADA que inicia en más de 4 horas.

**Flujo básico**

1. Seleccionar la cita (más de 4 horas antes).
2. Buscar un nuevo slot de la misma especialidad.
3. Confirmar la reprogramación.
4. Liberar el slot anterior y conservar estado y pago.
5. Limitar a 2 reprogramaciones por el paciente.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-02)** — Si el nuevo slot fue tomado por otro usuario y se confirma la reprogramación: el sistema la rechaza y la cita original permanece sin cambios.
- **A2 (CA-03)** — Si una cita reprogramada 2 veces por el paciente y intenta una tercera reprogramación: el sistema rechaza la acción.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una cita que inicia en más de 4 horas y un nuevo slot libre de la misma especialidad, cuando se confirma la reprogramación, entonces el sistema asigna el nuevo slot, libera el anterior y conserva el estado y el pago.
- CA-02: Dado que el nuevo slot fue tomado por otro usuario, cuando se confirma la reprogramación, entonces el sistema la rechaza y la cita original permanece sin cambios.
- CA-03: Dado una cita reprogramada 2 veces por el paciente, cuando intenta una tercera reprogramación, entonces el sistema rechaza la acción.

**Postcondición:** La cita queda en el nuevo slot con su estado y su pago; el slot anterior queda libre.

**Diagrama:** `puml/act_RF_CIT_06.puml`

---

## CU-CIT-07 Cancelar Cita por el Centro (RF-CIT-07)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-07 · Jira G2-35 |
| Caso de uso del SRS | Cancelar Cita por el Centro (N2 – Gestionar Citas) |
| Actor(es) | Recepcionista |
| Prioridad MoSCoW | Debería tener |
| Relaciones | — |
| Historia | Como recepcionista, necesito cancelar citas por causas de la clínica, incluso todas las de un médico en una fecha en una sola operación, así podré avisar y devolver el pago sin hacerlo cita por cita. |
| RNF asociados | RNF-06, RNF-13 |
| Patrón de diseño | Adapter (Notificador avisa a cada paciente afectado) |
| Responsable | Maycol Celi |

**Descripción (SRS v4.0):** El sistema deberá permitir a la Recepcionista cancelar citas por causas atribuibles a la clínica (ausencia del médico, cierre de sucursal o excepción de horario), en cualquier momento antes de su inicio.

**Precondiciones**

- La Recepcionista inició sesión.
- Existen citas futuras en PENDIENTE_PAGO o CONFIRMADA.

**Flujo básico**

1. Seleccionar la cita o el médico y la fecha.
2. Indicar el motivo.
3. Cambiar las citas a CANCELADA_CENTRO.
4. Generar los reembolsos del 100 %.
5. Notificar a los pacientes.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-01)** — Si una cita que inicia en menos de 4 horas y la Recepcionista la cancela por el centro indicando el motivo: la cita pasa a CANCELADA_CENTRO.
- **A2 (CA-02)** — Si un médico con varias citas en una fecha y la Recepcionista las cancela en una sola operación: todas pasan a CANCELADA_CENTRO.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una cita que inicia en menos de 4 horas, cuando la Recepcionista la cancela por el centro indicando el motivo, entonces la cita pasa a CANCELADA_CENTRO.
- CA-02: Dado un médico con varias citas en una fecha, cuando la Recepcionista las cancela en una sola operación, entonces todas pasan a CANCELADA_CENTRO.
- CA-03: Dado una cita pagada cancelada por el centro, cuando se confirma la acción, entonces el sistema genera la solicitud de reembolso del 100% y notifica al paciente en un máximo de 5 minutos.

**Postcondición:** Las citas quedan CANCELADA_CENTRO, con reembolso del 100 % si estaban pagadas y los pacientes notificados.

**Diagrama:** `puml/act_RF_CIT_07.puml`

---

## CU-CIT-08 Recibir Recordatorio y Confirmar Asistencia (RF-CIT-08)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-CIT-08 · Jira G2-36 |
| Caso de uso del SRS | Recibir Recordatorio y Confirmar Asistencia (N2 – Gestionar Citas) |
| Actor(es) | Paciente |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | — |
| Historia | Como paciente, necesito recibir recordatorios 24 h y 4 h antes y confirmar mi asistencia con un enlace, así podré no olvidar la cita y que la clínica libere el cupo si no confirmo. |
| RNF asociados | RNF-03, RNF-06 |
| Patrón de diseño | Adapter (Notificador: EmailAdapter y SmsAdapter para los recordatorios) |
| Responsable | Brayan Criollo |

**Descripción (SRS v4.0):** El sistema deberá enviar automáticamente recordatorios de cita al paciente, solicitando la confirmación de su asistencia, y aplicar las consecuencias de la falta de confirmación.

**Precondiciones**

- Existe una cita en PENDIENTE_PAGO o CONFIRMADA con correo y celular válidos del paciente.

**Flujo básico**

1. Enviar el recordatorio 24 h antes por correo y SMS.
2. Enviar el segundo recordatorio 4 h antes.
3. Registrar la confirmación de asistencia.
4. Cancelar a 2 h las citas PENDIENTE_PAGO sin confirmar.
5. Alertar a Recepción y al médico por citas CONFIRMADA sin confirmar.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-04)** — Si una cita en PENDIENTE_PAGO sin confirmación y faltan 2 horas para su inicio: el sistema la cancela automáticamente, libera el cupo y notifica al paciente.
- **A2 (CA-05)** — Si una cita CONFIRMADA sin confirmación y faltan 2 horas para su inicio: el sistema la mantiene y muestra la alerta a la Recepcionista y al médico.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una cita programada, cuando faltan 24 horas (±10 minutos) para su inicio, entonces el sistema envía el recordatorio por correo y SMS con el enlace de confirmación.
- CA-02: Dado una cita programada, cuando faltan 4 horas (±10 minutos), entonces el sistema envía el segundo recordatorio.
- CA-03: Dado que el paciente usa el enlace 'Confirmar asistencia', cuando lo abre antes del inicio de la cita, entonces el sistema registra la confirmación con fecha y hora.
- CA-04: Dado una cita en PENDIENTE_PAGO sin confirmación, cuando faltan 2 horas para su inicio, entonces el sistema la cancela automáticamente, libera el cupo y notifica al paciente.
- CA-05: Dado una cita CONFIRMADA sin confirmación, cuando faltan 2 horas para su inicio, entonces el sistema la mantiene y muestra la alerta a la Recepcionista y al médico.

**Postcondición:** Recordatorios enviados; la asistencia queda confirmada o la cita PENDIENTE_PAGO sin confirmar queda CANCELADA.

**Diagrama:** `puml/act_RF_CIT_08.puml`

---

## CU-PAG-01 Pagar Cita en Línea (RF-PAG-01)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-PAG-01 · Jira G2-37 |
| Caso de uso del SRS | Pagar Cita en Línea (N2 – Gestionar Pagos) |
| Actor(es) | Paciente |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | Incluye (<<include>>) RF-PAG-03 Generar Recibo. |
| Historia | Como paciente, necesito pagar mi cita con tarjeta mediante una pasarela certificada pci dss, así podré confirmar mi cupo sin ir a caja. |
| RNF asociados | RNF-02, RNF-06, RNF-11 |
| Patrón de diseño | Adapter (PasarelaPagoAdapter sobre la API de la pasarela PCI DSS) |
| Responsable | Brayan Criollo |

**Descripción (SRS v4.0):** El sistema deberá permitir al paciente pagar con tarjeta de crédito o débito, mediante una pasarela de pagos certificada PCI DSS, una cita pre-reservada o pendiente de pago.

**Precondiciones**

- Existe una pre-reserva vigente (RF-CIT-02) o una cita en PENDIENTE_PAGO.

**Flujo básico**

1. Seleccionar 'Pagar en línea' con la pre-reserva vigente.
2. Ingresar los datos de la tarjeta en la pasarela PCI DSS.
3. Procesar la transacción.
4. Confirmar la cita y generar el recibo (RF-PAG-03).
5. Permitir reintentar si el pago es rechazado.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-02)** — Si un pago rechazado con la pre-reserva aún vigente y se recibe la respuesta: el sistema muestra el motivo y permite reintentar con otra tarjeta.
- **A2 (CA-03)** — Si un pago rechazado con la pre-reserva expirada y el paciente intenta reintentar: el sistema muestra 'La pre-reserva expiró; seleccione un nuevo horario'.
- **A3 (CA-04)** — Si una cita con un pago aprobado y se intenta un segundo pago para la misma cita: el sistema lo rechaza.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una pre-reserva vigente, cuando el paciente paga y la pasarela aprueba la transacción, entonces la cita pasa a CONFIRMADA y el sistema genera el recibo.
- CA-02: Dado un pago rechazado con la pre-reserva aún vigente, cuando se recibe la respuesta, entonces el sistema muestra el motivo y permite reintentar con otra tarjeta.
- CA-03: Dado un pago rechazado con la pre-reserva expirada, cuando el paciente intenta reintentar, entonces el sistema muestra 'La pre-reserva expiró; seleccione un nuevo horario'.
- CA-04: Dado una cita con un pago aprobado, cuando se intenta un segundo pago para la misma cita, entonces el sistema lo rechaza.
- CA-05: Dado un pago registrado, cuando se inspecciona la base de datos, entonces no existe ningún número completo de tarjeta almacenado.

**Postcondición:** La cita queda CONFIRMADA y se genera el recibo (RF-PAG-03).

**Diagrama:** `puml/act_RF_PAG_01.puml`

---

## CU-PAG-02 Procesar Pago en Caja (RF-PAG-02)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-PAG-02 · Jira G2-38 |
| Caso de uso del SRS | Procesar Pago en Caja (N2 – Gestionar Pagos) |
| Actor(es) | Recepcionista |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | Incluye (<<include>>) RF-PAG-03 Generar Recibo. |
| Historia | Como recepcionista, necesito registrar el pago presencial de una cita pendiente, así podré confirmar la cita y cerrar el cobro con comprobante. |
| RNF asociados | RNF-02, RNF-06, RNF-13 |
| Patrón de diseño | Ninguno específico (usa el recibo de RF-PAG-03) |
| Responsable | Esteban Santos |

**Descripción (SRS v4.0):** El sistema deberá permitir a la Recepcionista registrar el pago presencial de una cita pendiente de pago.

**Precondiciones**

- La Recepcionista inició sesión.
- El paciente tiene al menos una cita en PENDIENTE_PAGO.

**Flujo básico**

1. Buscar al paciente por cédula.
2. Seleccionar la cita PENDIENTE_PAGO.
3. Registrar forma de pago (efectivo, tarjeta o transferencia).
4. Validar monto, voucher o comprobante.
5. Confirmar la cita y generar el recibo.
6. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-02)** — Si un pago en efectivo con monto recibido menor al monto de la cita y se intenta registrar: el sistema lo rechaza.
- **A2 (CA-03)** — Si un pago con tarjeta sin número de voucher, o una transferencia sin número de comprobante y se intenta registrar: el sistema lo rechaza indicando el campo faltante.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado un paciente con citas en PENDIENTE_PAGO, cuando la Recepcionista busca por su cédula, entonces el sistema muestra solo esas citas.
- CA-02: Dado un pago en efectivo con monto recibido menor al monto de la cita, cuando se intenta registrar, entonces el sistema lo rechaza.
- CA-03: Dado un pago con tarjeta sin número de voucher, o una transferencia sin número de comprobante, cuando se intenta registrar, entonces el sistema lo rechaza indicando el campo faltante.
- CA-04: Dado un pago válido, cuando se registra, entonces la cita pasa a CONFIRMADA y deja de aparecer como pendiente de pago.

**Postcondición:** La cita queda CONFIRMADA y se genera el recibo (RF-PAG-03).

**Diagrama:** `puml/act_RF_PAG_02.puml`

---

## CU-PAG-03 Generar Recibo (RF-PAG-03)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-PAG-03 · Jira G2-39 |
| Caso de uso del SRS | Generar Recibo (N2 – Gestionar Pagos) |
| Actor(es) | Sistema (incluido en RF-PAG-01 y RF-PAG-02) |
| Prioridad MoSCoW | Imprescindible |
| Relaciones | Caso de uso incluido por RF-PAG-01 y RF-PAG-02. |
| Historia | Como paciente, necesito recibir por correo un recibo con número único y código qr, así podré tener un comprobante de mi pago (no reemplaza la factura electrónica del sri). |
| RNF asociados | RNF-02 |
| Patrón de diseño | Adapter (Notificador envía el recibo por correo) |
| Responsable | Esteban Santos |

**Descripción (SRS v4.0):** El sistema deberá generar automáticamente un recibo por cada pago aprobado o registrado. El recibo es un comprobante interno y no reemplaza a la factura electrónica del SRI (sección 1.7).

**Precondiciones**

- Existe un pago aprobado (RF-PAG-01) o registrado en caja (RF-PAG-02).

**Flujo básico**

1. Recibir el pago aprobado o registrado.
2. Generar el número REC-AAAA-NNNNNN.
3. Generar el código QR de verificación.
4. Enviar el recibo al correo del paciente.
5. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- No tiene excepciones definidas en el SRS.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado un pago aprobado o registrado, cuando se confirma, entonces el sistema genera un recibo con un número REC-AAAA-NNNNNN que no se repite.
- CA-02: Dado un recibo generado, cuando se envía, entonces llega al correo del paciente en un máximo de 5 segundos.
- CA-03: Dado el código QR de un recibo, cuando se escanea, entonces abre la página de verificación con los datos del recibo.

**Postcondición:** El recibo REC-AAAA-NNNNNN con QR queda registrado y enviado al correo del paciente.

**Diagrama:** `puml/act_RF_PAG_03.puml`

---

## CU-PAG-04 Registrar Reembolso (RF-PAG-04)

| Campo | Detalle |
|---|---|
| Requisito / historia | RF-PAG-04 · Jira G2-40 |
| Caso de uso del SRS | Registrar Reembolso (N2 – Gestionar Pagos) |
| Actor(es) | Administrador |
| Prioridad MoSCoW | Debería tener |
| Relaciones | — |
| Historia | Como administrador, necesito procesar las solicitudes de reembolso que generan las cancelaciones, así podré devolver el 100 % del pago sin duplicados ni errores manuales. |
| RNF asociados | RNF-06, RNF-13 |
| Patrón de diseño | Adapter (PasarelaPagoAdapter procesa la devolución) |
| Responsable | Esteban Santos |

**Descripción (SRS v4.0):** El sistema deberá permitir al Administrador procesar las solicitudes de reembolso generadas automáticamente por RF-CIT-05 y RF-CIT-07.

**Precondiciones**

- El Administrador inició sesión.
- Existe una solicitud de reembolso en estado PENDIENTE.

**Flujo básico**

1. Listar las solicitudes de reembolso PENDIENTE.
2. Seleccionar la solicitud.
3. Registrar el reembolso del 100 %.
4. Marcarla como REEMBOLSADO.
5. El sistema registra la operación en la auditoría (RNF-13) y termina el caso de uso.

**Flujos alternativos y excepciones**

- **A1 (CA-02)** — Si un pago ya reembolsado y se intenta reembolsar de nuevo: el sistema rechaza la acción.
- **A2 (CA-03)** — Si una cita en estado AUSENTE o ATENDIDA y se intenta generar un reembolso: el sistema rechaza la acción.

**Criterios de aceptación que verifica el caso de uso**

- CA-01: Dado una solicitud de reembolso PENDIENTE, cuando el Administrador la procesa, entonces el sistema registra el reembolso por el 100% del pago original y la marca como REEMBOLSADO.
- CA-02: Dado un pago ya reembolsado, cuando se intenta reembolsar de nuevo, entonces el sistema rechaza la acción.
- CA-03: Dado una cita en estado AUSENTE o ATENDIDA, cuando se intenta generar un reembolso, entonces el sistema rechaza la acción.

**Postcondición:** La solicitud queda REEMBOLSADO por el 100 % del pago original.

**Diagrama:** `puml/act_RF_PAG_04.puml`

---
