# Patrón de Diseño 3: Adapter — Proyecto AgendaMed Renacer

- **Proyecto:** AgendaMed Renacer v4.0 (Centro Médico Renacer — 3 sucursales, 15 médicos)
- **Grupo:** NRC 36839 · Grupo 2 (Esteban Santos, Brayan Criollo, Maycol Celi)
- **Sprint asignado:** Sprint 4 (`G2-62` — Documento de patrones de diseño) · Trazabilidad en Sprint 6 (`G2-65`)
- **Tipo de patrón:** Estructural
- **Módulos del SRS impactados:** Módulo PAG (Pagos y Reembolsos), Módulo CIT (Recordatorios) y Módulo DIS (Notificaciones al médico)

---

## 1. Trazabilidad con el SRS (`SRS_PROPUESTA_1`)

| ID SRS | Requisito | Problema / Riesgo | Regla aplicada por el Adapter |
| :--- | :--- | :--- | :--- |
| **RF-PAG-01** | Pagar Cita en Línea | `R-002` Caída/cambio de pasarela | Conecta el servicio interno de pagos con una **pasarela certificada PCI DSS** traduciendo montos (USD ↔ centavos), tokens de tarjeta y códigos de respuesta sin guardar el número completo de tarjeta. |
| **RF-PAG-04** | Registrar Reembolso | `P-001` Cancelaciones | Traduce la solicitud de reembolso del 100% del pago en línea a la llamada de reverso (`executeRefundCents`) de la pasarela externa. |
| **RF-CIT-08** | Recibir Recordatorio y Confirmar Asistencia | `P-002` Ausentismo · `P-006` WhatsApp bloqueado | Unifica los proveedores externos de **Correo Electrónico** y **SMS** (reemplazando WhatsApp bloqueado por Meta) detrás de una única interfaz `Notificador`. |
| **RF-DIS-05** | Recibir Notificación de Cita | `P-004` Cambios de agenda | Reutiliza el mismo `EmailAdapter` para avisar al médico en menos de 1 minuto ante citas nuevas, walk-in, cancelaciones o reprogramaciones. |

---

## 2. Cómo funciona en AgendaMed Renacer

Según la **Sección 1.5 del SRS**, AgendaMed Renacer depende de **3 servicios externos** cuyas APIs no controla la clínica (Pasarela PCI DSS, Proveedor SMTP/Email y Proveedor SMS).

Con **Adapter**:
1. **`PasarelaPago` y `Notificador` (`Target`)** definen contratos limpios del dominio de AgendaMed.
2. **`ApiPasarelaPCI`, `ProveedorEmailExterno` y `ProveedorSmsExterno` (`Adaptee`)** representan las librerías/APIs externas con firmas incompatibles (centavos enteros, códigos de estado HTTP/numéricos, formato telefónico internacional `+593...`).
3. **`PasarelaPagoAdapter`, `EmailAdapter` y `SmsAdapter` (`Adapter`)** traducen datos, validan formatos propios del proveedor (por ejemplo convertir celular ecuatoriano `09XXXXXXXX` a `+5939XXXXXXXX`) y convierten códigos externos en resultados del dominio.
4. Si la clínica cambia de pasarela de pagos o de proveedor SMS en Ecuador, **solo se crea un nuevo adaptador** sin modificar `PagoNotificacionServicio` ni las pantallas.

---

## 3. Código PlantUML (`adapter_agendamed.puml`)

```plantuml
@startuml adapter_agendamed
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam class {
  BorderColor #2B4C7E
  BackgroundColor<<Target>> #DCEBFA
  BackgroundColor<<Adapter>> #DCEBFA
  BackgroundColor<<Adaptee>> #DCEBFA
}
package servicio {
  class PagoNotificacionServicio <<Client>> {
    - pasarela : PasarelaPago
    - notificadores : List<Notificador>
    + cobrarCitaEnLinea(...) : ResultadoPago
    + procesarReembolsoEnLinea(...) : boolean
  }
}
package objetivo {
  interface PasarelaPago <<Target>> {
    + cobrar(idCita, montoUsd, tokenTarjeta) : ResultadoPago
    + reversar(codigoAutorizacion, montoUsd) : boolean
  }
  interface Notificador <<Target>> {
    + enviar(destino, asunto, mensaje) : boolean
  }
}
package adaptador {
  class PasarelaPagoAdapter <<Adapter>> { - apiExterna : ApiPasarelaPCI }
  class EmailAdapter <<Adapter>> { - proveedorEmail : ProveedorEmailExterno }
  class SmsAdapter <<Adapter>> { - proveedorSms : ProveedorSmsExterno }
}
package externo {
  class ApiPasarelaPCI <<Adaptee>>
  class ProveedorEmailExterno <<Adaptee>>
  class ProveedorSmsExterno <<Adaptee>>
}
PagoNotificacionServicio --> PasarelaPago
PagoNotificacionServicio --> Notificador
PasarelaPagoAdapter ..|> PasarelaPago
PasarelaPagoAdapter --> ApiPasarelaPCI : delega
EmailAdapter ..|> Notificador
EmailAdapter --> ProveedorEmailExterno : delega
SmsAdapter ..|> Notificador
SmsAdapter --> ProveedorSmsExterno : delega
@enduml
```

---

## 4. Diagrama de Clases UML

![Diagrama Adapter AgendaMed](adapter_agendamed.png)
