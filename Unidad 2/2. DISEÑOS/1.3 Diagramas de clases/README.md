# 1.3 Diagramas de clases

Diagrama de clases de diseño del núcleo de AgendaMed Renacer.

| Archivo | Contenido |
|---|---|
| `Diagrama_Clases_Nucleo_AgendaMed.puml` | Clases de dominio de los 7 módulos (SIS, CFG, PAC, CIT, PAG, DIS, REP vía consultas) con los 3 patrones aplicados |

## Decisiones de diseño (por qué)

- **Cita con estado controlado (RNF-06):** el atributo `estado` es privado y solo cambia con `transicionar()`, que valida la tabla de transiciones del SRS y guarda un `HistorialEstadoCita`. Así ninguna capa puede saltarse una transición.
- **Builder (RF-CIT-01 a RF-CIT-04):** una cita tiene muchas partes opcionales (pago, expiración, anotación de recepción, asistencia confirmada). `CitaBuilder` + `DirectorCita` arman las tres variantes (web, recepción, walk-in) sin constructores con 12 parámetros. Trade-off: una clase más por variante.
- **Prototype (RF-DIS-01, RF-DIS-02, RF-CIT-06):** `BloqueDisponibilidad`, `Slot` y `Cita` implementan `clonar()`. El médico replica un bloque semanal desde `RegistroPlantillas` (copia profunda de slots) y la reprogramación se aplica sobre un clon de la cita: si el nuevo slot ya no está libre, se descarta la copia y la original no cambia (CA-02).
- **Adapter (RF-PAG-01, RF-PAG-04, RF-CIT-08, RF-DIS-05):** `PasarelaPago` y `Notificador` son interfaces propias; los adaptadores traducen a la API externa. Cambiar de pasarela o de proveedor de SMS no toca el dominio. El dominio solo guarda los últimos 4 dígitos de la tarjeta (CA-05 de RF-PAG-01, PCI DSS).
- **Reportes (REP):** no tienen clases de dominio propias; son consultas de solo lectura sobre `Cita`, `Pago` y `Reembolso` (ver arquitectura, módulo de reportes).

Trazabilidad: RF de los 7 módulos, RNF-04, RNF-06, RNF-11, RNF-12, RNF-13. Código de los patrones: `3. CODIGO/`.
