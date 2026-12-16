# Patrón de Diseño 3: Adapter — Proyecto AgendaMed Renacer

- **Proyecto:** AgendaMed Renacer v4.0 (Centro Médico Renacer — 3 sucursales, 15 médicos)
- **Grupo:** NRC 36839 · Grupo 2 (Esteban Santos, Brayan Criollo, Maycol Celi)
- **Sprint asignado:** Sprint 4 · Epic Diseño (`G2-9`), trabajo "Documento de patrones de diseño" (Brayan Criollo)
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
4. Si la clínica cambia de pasarela de pagos o de proveedor SMS en Ecuador, **solo se crea un nuevo adaptador** sin modificar `PagoNotificacionServicio`.

---

## 3. Código PlantUML (`adapter_agendamed.puml`)

```plantuml
@startuml adapter_agendamed
skinparam classAttributeIconSize 0
skinparam shadowing false
skinparam class {
  BorderColor #2B4C7E
  BackgroundColor #DCEBFA
}

class PagoNotificacionServicio <<Client>> {
  - pasarela : PasarelaPago
  - email : Notificador
  - sms : Notificador
  + cobrarYNotificar(idCita : String, montoUsd : double, tokenTarjeta : String, correoPaciente : String, celularPaciente : String) : ResultadoPago
  + procesarReembolso(codigoAutorizacion : String, montoUsd : double, correoPaciente : String) : boolean
}

interface PasarelaPago <<Target>> {
  + cobrar(idCita : String, montoUsd : double, tokenTarjeta : String) : ResultadoPago
  + reversar(codigoAutorizacion : String, montoUsd : double) : boolean
}

interface Notificador <<Target>> {
  + getCanal() : String
  + enviar(destino : String, asunto : String, mensaje : String) : boolean
}

class ResultadoPago {
  - aprobado : boolean
  - codigoAutorizacion : String
  - marcaTarjeta : String
  - ultimos4Digitos : String
  - mensaje : String
  + isAprobado() : boolean
  + getCodigoAutorizacion() : String
  + getMensaje() : String
}

class PasarelaPagoAdapter <<Adapter>> {
  - apiExterna : ApiPasarelaPCI
  + cobrar(idCita : String, montoUsd : double, tokenTarjeta : String) : ResultadoPago
  + reversar(codigoAutorizacion : String, montoUsd : double) : boolean
}

class EmailAdapter <<Adapter>> {
  - proveedor : ProveedorEmailExterno
  + getCanal() : String
  + enviar(destino : String, asunto : String, mensaje : String) : boolean
}

class SmsAdapter <<Adapter>> {
  - proveedor : ProveedorSmsExterno
  + getCanal() : String
  + enviar(destino : String, asunto : String, mensaje : String) : boolean
}

class ApiPasarelaPCI <<Adaptee>> {
  + executeChargeCents(reference : String, amountCents : int, pciToken : String) : String
  + executeRefundCents(authCode : String, amountCents : int) : int
}

class ProveedorEmailExterno <<Adaptee>> {
  + sendSmtpMessage(to : String, subject : String, htmlBody : String) : int
}

class ProveedorSmsExterno <<Adaptee>> {
  + dispatchSms(phoneE164 : String, shortText : String) : String
}

PagoNotificacionServicio --> PasarelaPago
PagoNotificacionServicio --> Notificador
PasarelaPago ..> ResultadoPago : devuelve
PasarelaPagoAdapter ..|> PasarelaPago
PasarelaPagoAdapter --> ApiPasarelaPCI : USD a centavos
EmailAdapter ..|> Notificador
EmailAdapter --> ProveedorEmailExterno : delega
SmsAdapter ..|> Notificador
SmsAdapter --> ProveedorSmsExterno : 09... a +593...
@enduml
```

---

## 4. Diagrama de Clases UML

![Diagrama Adapter AgendaMed](adapter_agendamed.png)
