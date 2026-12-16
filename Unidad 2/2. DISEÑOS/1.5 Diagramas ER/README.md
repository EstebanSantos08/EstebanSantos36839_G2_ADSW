# 1.5 Diagramas ER

| Archivo | Contenido |
|---|---|
| `ER_AgendaMed.puml` | Modelo entidad-relación lógico para PostgreSQL 16 (19 tablas) |

## Reglas de integridad que el modelo garantiza

- **Cero dobles reservas (RNF-04):** índice único parcial `UNIQUE (id_slot) WHERE estado IN ('PRE_RESERVADA','PENDIENTE_PAGO','CONFIRMADA')` en `cita`, más bloqueo por fila del slot en la transacción.
- **Un solo pago por cita y un solo reembolso por pago (RF-PAG-01 CA-04, RF-PAG-04 CA-02):** `UNIQUE (id_cita)` en `pago` y `UNIQUE (id_pago)` en `reembolso`.
- **Sin datos de tarjeta (RF-PAG-01 CA-05):** `pago` guarda solo `ultimos4` y la referencia de la pasarela.
- **Estados válidos (RNF-06):** `CHECK (estado IN (...8 estados...))` en `cita` y cada cambio queda en `historial_estado_cita`.
- **Recibo único REC-AAAA-NNNNNN (RF-PAG-03):** `UNIQUE (numero)` en `recibo`, con secuencia por año.
- **Consultorio único por sucursal (RF-CFG-02):** `UNIQUE (id_sucursal, codigo)`.
- **Auditoría inmutable (RF-SIS-06 CA-03):** el usuario de la aplicación solo tiene permiso `INSERT` y `SELECT` sobre `auditoria`.
