# 3. Código — Unidad 2 (AgendaMed Renacer · Interfaz Gráfica Java Swing)

Implementación funcional en **Java (JDK 17+ / Swing)** con **interfaz gráfica** y **validaciones completas del SRS v4.0 (`SRS_PROPUESTA_1`)** para los 3 patrones (**Builder**, **Prototype** y **Adapter**).

## Validaciones implementadas según el SRS
- **Cédula ecuatoriana (Algoritmo Módulo 10)** — `RF-PAC-01`, `RF-SIS-04`, `RF-CFG-04`
- **Horario global de la clínica** (Lun–Vie 08:00–18:00, Sáb 08:00–14:00, Dom cerrado) — `RF-CFG-05`
- **Tarifa > 0 con máximo 2 decimales** — `RF-CFG-03`
- **Antelación web (> 2 h, máx. 60 días)** y **Walk-in exclusivo de Sangolquí y día actual** — `RF-CIT-01`, `RF-CIT-04`
- **Control de doble reserva (mismo médico/hora)** y **límite de 2 citas `PENDIENTE_PAGO`** — `RNF-04`, `RF-CIT-02/03`
- **Recurrencia 1–12 semanas, copia profunda de slots y protección de bloques con reservas** — `RF-DIS-01`, `RF-DIS-02`
- **Reprogramación segura sobre clon (>= 4 h, máx. 2 veces, conservando estado y recibo)** — `RF-CIT-06`
- **Pagos PCI DSS sin doble cobro, reembolso único 100%, correo válido y celular `09XXXXXXXX` → `+593`** — `RF-PAG-01/04`, `RF-CIT-08`

## Modalidades disponibles
- **`por_separado/`**: 3 proyectos independientes con su propia ventana Swing (`VentanaBuilder`, `VentanaPrototype`, `VentanaAdapter`).
- **`integrado/AgendaMed_Integrado/`**: 1 aplicación Swing con 4 pestañas que integra los 3 patrones en un flujo real completo.

## Cómo compilar y ejecutar (interfaz gráfica)
```powershell
cd "integrado\AgendaMed_Integrado"
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
java -cp bin Main
```
*(Para ejecutar pruebas rápidas por consola sin abrir ventana: `java -cp bin Main --cli`)*

## Relación con el sistema final

Este código es la implementación de práctica de los 3 patrones (Unidad 2) en **Java 17 + Swing**, con datos en memoria y servicios externos simulados (`ServiciosExternosSimulados`). El sistema AgendaMed se construirá como aplicación web con el stack definido en `2. DISEÑOS/1.1 Diseño de arquitectura/Arquitectura_AgendaMed.md`: **Java 17 + Spring Boot 3, PostgreSQL 16 y frontend HTML + Tailwind CSS**. Las clases `CitaBuilder`, `DirectorCita`, `Prototipo`, `RegistroPlantillas`, `PasarelaPago` y `Notificador` pasan tal cual a la capa de dominio e infraestructura del backend.

Jira: Epic Construcción (G2-12) · Patrones en el Epic Diseño (G2-9).
