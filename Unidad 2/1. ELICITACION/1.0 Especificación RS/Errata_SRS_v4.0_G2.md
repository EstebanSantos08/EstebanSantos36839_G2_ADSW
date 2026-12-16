# Errata del SRS AgendaMed Renacer v4.0 (Propuesta 1)

| Campo | Detalle |
|---|---|
| Documento corregido | SRS AgendaMed Renacer v4.0 – Propuesta 1 (`SRS_PROPUESTA_1.pdf`) |
| Versión resultante | v4.1 (errata) |
| Elaborado por | Grupo 2 – Esteban Santos (responsable), Brayan Criollo, Maycol Celi |
| Asignatura | Análisis y Diseño de Software, NRC 36839 – Docente: MSc. Jenny Alexandra Ruiz Robalino |
| Jira | Epic Elicitación y cierre U1 ([G2-8](https://maycolgomez02.atlassian.net/browse/G2-8)) · RF afectados: G2-27, G2-28, G2-43, G2-44, G2-45 |
| Aprobación | Acta 02 (`1. ELICITACION/1.4 Actas de Reunion/Acta_02_Aprobacion_Errata_SRS.md`) |

## Por qué una errata y no una nueva versión completa

El SRS v4.0 ya fue revisado con la Matriz IREB (Unidad 1). Rehacerlo completo rompería la trazabilidad que ya existe con los casos de uso de nivel 0 y las historias de usuario. La errata deja cada corrección como un cambio controlado (qué decía, qué dice ahora y por qué), que es lo que pide el criterio "Nivel de acuerdo" de IREB: cambios acordados y conflictos resueltos.

## Control de cambios

| ID | Requisito | Sección del SRS | Problema encontrado | Corrección aplicada | Impacto |
|---|---|---|---|---|---|
| E-01 | RF-DIS-04 / RNF-06 | §8 y §10.1 | RF-DIS-04 permite corregir un registro hasta 24 h después, pero RNF-06 define ATENDIDA y AUSENTE como estados finales. Las dos reglas se contradicen. | ATENDIDA y AUSENTE siguen siendo finales. Se agrega a RNF-06 una única excepción: el médico tratante puede corregir ATENDIDA ↔ AUSENTE dentro de las 24 h siguientes al inicio de la cita, con motivo obligatorio y registro en la auditoría (RNF-13). Nuevo **CA-05** de RF-DIS-04: "Dado una cita ATENDIDA o AUSENTE registrada hace menos de 24 horas, cuando el médico tratante corrige el registro indicando el motivo, entonces el sistema cambia el estado y deja la corrección en la auditoría; pasadas 24 horas el sistema rechaza la corrección." | Diagrama de estados, clase `Cita`, plan de pruebas (CP-DIS-04-05) |
| E-02 | RF-PAC-05 | §5 | El texto dice "más de 4 horas" y el CA-02 "menos de 4 horas"; no hay regla para exactamente 4 horas. | Se unifica con RF-CIT-05: Cancelar y Reprogramar se habilitan solo si la cita inicia **en más de 4 horas**. CA-02 queda: "Dado una cita próxima que inicia en 4 horas o menos, cuando el paciente la visualiza, entonces el sistema no habilita las opciones Cancelar ni Reprogramar." | Prototipo (Mis citas), plan de pruebas |
| E-03 | RF-PAC-05 | §5 | No hay CA de filtros ni de descarga de recibos, y no se dice qué estados son "próximas", "pasadas" y "canceladas". | Se define la agrupación: **Próximas** = PRE_RESERVADA, PENDIENTE_PAGO y CONFIRMADA con fecha futura; **Pasadas** = ATENDIDA y AUSENTE; **Canceladas** = CANCELADA y CANCELADA_CENTRO (EXPIRADA no se muestra al paciente). Nuevos **CA-04**: "Dado el filtro Próximas, Pasadas o Canceladas, cuando se aplica, entonces el sistema muestra solo las citas de los estados de ese grupo." y **CA-05**: "Dado una cita con pago, cuando el paciente pulsa 'Descargar recibo', entonces el sistema descarga el recibo REC-AAAA-NNNNNN de RF-PAG-03." | Prototipo, plan de pruebas |
| E-04 | RF-PAC-04 | §5 | El texto menciona búsqueda por correo o celular, pero ningún CA dice si es exacta o parcial; "100 resultados por página" no tiene CA. | La búsqueda por **correo o celular es exacta**; por nombre es parcial (mínimo 3 caracteres, como ya dice CA-02). Nuevos **CA-05**: "Dado un correo o un celular registrado, cuando se busca, entonces el sistema muestra solo el paciente con ese dato exacto." y **CA-06**: "Dado más de 100 resultados, cuando se muestran, entonces el sistema los pagina de 100 en 100." | Prototipo (Recepción), plan de pruebas |
| E-05 | RF-DIS-05 / §1.5 | §1.5 y §8 | El §1.5 dice que RF-DIS-05 usa SMS, pero el requisito solo define notificación interna y correo. | Se corrige el §1.5: el médico recibe **notificación interna y correo**; el SMS se usa solo para pacientes (RF-CIT-03, RF-CIT-07 y RF-CIT-08). RF-DIS-05 no cambia. | Patrón Adapter (el Notificador del médico usa solo `EmailAdapter`) |
| E-06 | RF-DIS-03 / RF-DIS-04 | §8 | RF-DIS-04 (Imprescindible) extiende a RF-DIS-03 (Debería tener): un caso de uso imprescindible depende de uno de menor prioridad. | Se mantiene la prioridad MoSCoW del SRS, pero RF-DIS-03 se planifica en el **mismo sprint** que RF-DIS-04 (Sprint 5) como precondición, y la relación «extend» se documenta en los casos de uso. | Backlog (sin cambios de sprint: ambos ya estaban en el Sprint 5) |
| E-07 | RF-019 (versión anterior) | §11 (trazabilidad) | El requisito anterior RF-019 "Máquina de estados" no aparece como RF en la v4.0. | Se aclara en la tabla de trazabilidad que RF-019 pasó a **RNF-06** (integridad transaccional y estados de la cita). No hay pérdida de alcance. | Trazabilidad RF-CU |

## Requisitos que no cambian

Los demás 34 RF y los 14 RNF quedan tal como están en el SRS v4.0. Las historias de usuario y el backlog ya usan las correcciones E-01 a E-07.

## Dónde se aplicó cada corrección

| Artefacto | Carpeta del repo |
|---|---|
| Diagrama de estados (E-01) | `2. DISEÑOS/1.2 Casos de Uso Extendido/` |
| Casos de uso extendidos (E-05, E-06) | `2. DISEÑOS/1.2 Casos de Uso Extendido/` |
| Plan y casos de prueba (E-01 a E-04) | `1. ELICITACION/1.6 Pruebas Unitarias/` |
| Prototipo (E-02 a E-04) | `DT/Prototipo/` |
