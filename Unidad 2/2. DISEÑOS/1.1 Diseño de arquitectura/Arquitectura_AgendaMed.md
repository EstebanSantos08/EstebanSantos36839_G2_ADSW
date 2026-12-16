# Diseño de arquitectura — AgendaMed Renacer

Proyecto: AgendaMed Renacer · ADSW NRC 36839 · Grupo 2 · Responsable: Esteban Santos · Jira: Epic Diseño ([G2-9](https://maycolgomez02.atlassian.net/browse/G2-9)), Sprint 5.

## 1. Estilo arquitectónico

**Monolito modular en capas** (presentación, API, aplicación, dominio, infraestructura), con un módulo por cada módulo del SRS: SIS, CFG, PAC, CIT, PAG, DIS y REP.

Por qué: el equipo es de 3 personas, el sistema es de una sola clínica (3 sucursales, 15 médicos) y la carga objetivo es de 50 usuarios concurrentes (RNF-02). Un monolito modular se despliega como un solo artefacto y mantiene las transacciones ACID entre citas y pagos sin coordinación distribuida (RNF-06). Trade-off: si algún módulo necesitara escalar solo, habría que separarlo; los límites de módulo ya quedan marcados para hacerlo.

## 2. Stack tecnológico

| Capa | Tecnología | Justificación |
|---|---|---|
| Frontend | HTML5 + Tailwind CSS + JavaScript (SPA por rol, evolución del prototipo en `DT/Prototipo/`) | Diseño responsive desde 375 px y WCAG 2.1 AA (RNF-01, RNF-08) |
| Backend | Java 17 + Spring Boot 3 (Spring Web, Spring Security, Spring Data JPA) | Continuidad con el código Java de los patrones (`3. CODIGO/`); validación y seguridad maduras |
| Sesión | JWT sin estado en el servidor, expiración por inactividad de 15 min (RF-SIS-02) | Permite agregar instancias (RNF-05) |
| Base de datos | PostgreSQL 16 con bloqueo por fila (`SELECT … FOR UPDATE`) y réplica de lectura | Cero dobles reservas (RNF-04) y reportes sin cargar la base primaria (RNF-02) |
| Integraciones | Pasarela de pagos PCI DSS, SMTP y proveedor de SMS, cada uno detrás de un **Adapter** | Cambiar de proveedor sin tocar el dominio |
| Tareas programadas | Spring Scheduler: expiración de pre-reservas (10 min), recordatorios 24 h / 4 h, cancelación a 2 h, cierre de jornada | RF-CIT-02, RF-CIT-08, RF-DIS-04 |
| Reportes | Consultas de solo lectura + exportación PDF (OpenPDF) y Excel (Apache POI) | RF-REP-01 a RF-REP-06 |

## 3. Vistas

- **Capas:** `Arquitectura_Capas_AgendaMed.puml`
- **Despliegue:** `Despliegue_AgendaMed.puml`
- **Componentes:** `../1.4 Diagramas de Componentes/Componentes_AgendaMed.puml`
- **Datos:** `../1.5 Diagramas ER/ER_AgendaMed.puml`
- **Clases:** `../1.3 Diagramas de clases/Diagrama_Clases_Nucleo_AgendaMed.puml`

## 4. Cómo responde a los RNF

| RNF | Decisión de arquitectura |
|---|---|
| RNF-02 Tiempo de respuesta | Índices por (médico, fecha) y (estado, fecha); reportes sobre la réplica |
| RNF-03 Disponibilidad | 2 instancias detrás del balanceador; réplica de base de datos; RTO 30 min, RPO 15 min |
| RNF-04 Concurrencia | Bloqueo por fila del slot dentro de la transacción de pre-reserva/agendamiento; restricción única (slot, estado activo) |
| RNF-05 Escalabilidad | Servidor sin estado (JWT) |
| RNF-06 Integridad y estados | Transacciones ACID; la máquina de estados vive en la entidad `Cita` |
| RNF-10 Control de acceso | Spring Security por rol; cada endpoint declara el rol permitido (RF-SIS-05) |
| RNF-11 Seguridad | HTTPS/TLS 1.3, contraseñas con hash (BCrypt), no se guarda el número completo de tarjeta |
| RNF-12 Protección de datos (LOPDP) | Consentimiento versionado y supresión de datos al revocar (RF-PAC-02) |
| RNF-13 Auditoría | Registro de auditoría en la misma transacción (Acta 01, decisión 6) |
| RNF-14 Monitoreo | Logs centralizados y alertas en máximo 5 minutos |

## 5. Patrones de diseño en la arquitectura

| Patrón | Dónde | Requisitos |
|---|---|---|
| Builder | Capa de dominio: `CitaBuilder` y `DirectorCita` | RF-CIT-01 a RF-CIT-04 |
| Prototype | Capa de dominio: `BloqueDisponibilidad`, `Slot`, `Cita.clonar()` y `RegistroPlantillas` | RF-DIS-01, RF-DIS-02, RF-CIT-06 |
| Adapter | Capa de infraestructura: `PasarelaPagoAdapter`, `EmailAdapter`, `SmsAdapter` | RF-PAG-01, RF-PAG-04, RF-CIT-08, RF-DIS-05 |

Documentación de cada patrón: `../1.0 Patron de diseño/`. Implementación de práctica (Java 17 + Swing): `../../3. CODIGO/`.
