# Prototipo AgendaMed Renacer v2.0

- **Abrir:** doble clic en `AgendaMed_Renacer_Prototipo_v2.html` (necesita internet para cargar Tailwind CSS y los íconos). Publicado también en Google Sites: https://sites.google.com/view/agendamed-renacer-prototipo
- **Contraseña de prueba:** `Renacer2026!` (cualquier otra simula credenciales incorrectas; 3 errores bloquean la cuenta 15 minutos).
- **Datos:** simulados en memoria (3 sucursales, 5 especialidades, 5 médicos, 3 pacientes). Se reinician al recargar.
- Jira: Epic Prototipo y UI (G2-10), Sprint 5 · Responsable: Brayan Criollo.

## Cambios frente a la versión del primer parcial (v1.0)

| Cambio | RF |
|---|---|
| Inicio de sesión con bloqueo tras 3 intentos, restablecimiento de contraseña y aviso de inactividad | RF-SIS-01, RF-SIS-02, RF-SIS-03 |
| Rol Administrador completo: usuarios, sucursales, consultorios, especialidades, médicos, horario global, reembolsos y auditoría | RF-SIS-04, RF-SIS-06, RF-CFG-01 a RF-CFG-05, RF-PAG-04 |
| Registro de paciente con módulo 10, celular 09XXXXXXXX, mayoría de edad y consentimiento sin marcar | RF-PAC-01, RF-PAC-02 |
| Búsqueda exacta por correo/celular y paginación (errata E-04) | RF-PAC-04 |
| "Mis citas" con filtros Próximas/Pasadas/Canceladas, regla de 4 horas y descarga de recibo (errata E-02, E-03) | RF-PAC-05 |
| Pre-reserva con cuenta regresiva de 10 minutos, expiración y límite de 2 citas en PENDIENTE_PAGO | RF-CIT-02 |
| Walk-in solo en Sangolquí y solo hoy; cobro en caja con validación de monto, voucher o comprobante | RF-CIT-04, RF-PAG-02 |
| Reprogramación sobre una copia de la cita (Prototype) con máximo 2 cambios | RF-CIT-06 |
| Cancelación masiva por el centro con reembolsos | RF-CIT-07 |
| Recordatorios, confirmación de asistencia y alertas a 2 horas | RF-CIT-08 |
| Recibo REC-AAAA-NNNNNN con QR | RF-PAG-03 |
| Agenda con alertas, registro de atención/ausencia a los 15 min, cierre de jornada y corrección en 24 h (errata E-01) | RF-DIS-03, RF-DIS-04 |
| Bloques de disponibilidad con validaciones y repetición semanal desde plantilla (Prototype) | RF-DIS-01, RF-DIS-02 |
| Notificaciones al médico solo internas y por correo (errata E-05) | RF-DIS-05 |
| Reportes con filtros, ausentismo, cancelaciones, ingresos y exportación | RF-REP-01 a RF-REP-06 |
| Máquina de estados de la cita: toda transición no definida se rechaza y se audita | RNF-06, RNF-13 |
