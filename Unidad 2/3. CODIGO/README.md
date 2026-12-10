# 3. Código — Unidad 2 (AgendaMed Renacer)

Implementación funcional en **Java (JDK 17+)** de los 3 patrones de diseño trabajados (**Builder**, **Prototype** y **Adapter**) aplicados directamente a los requisitos del SRS de **AgendaMed Renacer v4.0**.

Se ofrecen **dos modalidades** para facilitar tanto el estudio individual como la demostración en vivo:

## Opción A: Proyectos por separado (`por_separado/`)
1. **`AgendaMed_Builder`** — Creación validada de citas en los 3 flujos del SRS (`RF-CIT-02` Pre-reserva web, `RF-CIT-03` Recepción, `RF-CIT-04` Walk-in Sangolquí, `RNF-06`).
2. **`AgendaMed_Prototype`** — Clonación profunda de bloques recurrentes de disponibilidad médica (`RF-DIS-01`, `RF-DIS-02`) y reprogramación segura de citas (`RF-CIT-06`).
3. **`AgendaMed_Adapter`** — Integración desacoplada con Pasarela PCI DSS (`RF-PAG-01`, `RF-PAG-04`) y proveedores de Correo/SMS (`RF-CIT-08`, `RF-DIS-05`, reemplazando WhatsApp bloqueado `P-006`).

## Opción B: Proyecto integrado (`integrado/AgendaMed_Integrado/`)
Demuestra cómo **Prototype + Builder + Adapter** colaboran en un flujo real completo:
1. Clonar disponibilidad semanal del médico (`Prototype`).
2. Construir y validar la cita (`Builder`).
3. Cobrar vía pasarela PCI DSS y notificar por Correo y SMS (`Adapter`).
4. Reprogramar de forma atómica conservando estado y recibo (`Prototype`).

## Cómo compilar y ejecutar (ejemplo en PowerShell)
```powershell
cd "integrado\AgendaMed_Integrado"
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
java -cp bin Main
```
