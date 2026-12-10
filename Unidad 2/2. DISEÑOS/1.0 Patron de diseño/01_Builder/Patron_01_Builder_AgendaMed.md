# Patrón de Diseño 1: Builder — Proyecto AgendaMed Renacer

- **Proyecto:** AgendaMed Renacer v4.0 (Centro Médico Renacer — 3 sucursales, 15 médicos)
- **Grupo:** NRC 36839 · Grupo 2 (Esteban Santos, Brayan Criollo, Maycol Celi)
- **Sprint asignado:** Sprint 4 (`G2-62` — Documento de patrones de diseño) · Trazabilidad en Sprint 6 (`G2-65`)
- **Tipo de patrón:** Creacional
- **Módulos del SRS impactados:** Módulo CIT (Gestionar Citas) y RNF-06 (Integridad y estados de la cita)

---

## 1. Trazabilidad con el SRS (`SRS_PROPUESTA_1`)

| ID SRS | Requisito | Problema de negocio | Regla aplicada por el Builder |
| :--- | :--- | :--- | :--- |
| **RF-CIT-02** | Pre-reservar Cita | `P-003` Sobrecarga recepcionista | Bloquea el slot 10 min (`PRE_RESERVADA`), exige que falten > 2 h para el inicio. |
| **RF-CIT-03** | Agendar Cita por Recepción | `P-003`, `P-010` | Crea la cita directo en `PENDIENTE_PAGO`, sin bloqueo de 10 min y con anotación `"Agendada por: Recepcionista [nombre]"`. |
| **RF-CIT-04** | Agendar Walk-in | `P-005` Atención sin cita en Sangolquí | Solo permite sucursal con indicador `atiendeWalkIn = true` (Sangolquí), únicamente para el día en curso, estado `CONFIRMADA` y asistencia confirmada. |
| **RNF-06** | Integridad y máquina de estados | `P-010` Errores manuales | Ninguna `Cita` se crea en estado inválido ni con campos obligatorios vacíos; el objeto nace inmutable y validado. |

---

## 2. Cómo funciona en AgendaMed Renacer

En AgendaMed Renacer, una `Cita` tiene más de 10 atributos (paciente, cédula, sucursal, especialidad, médico, tipo de visita, fecha/hora, tarifa, estado inicial, tiempo de expiración, anotación de recepción y bandera de asistencia). Además, **se crea mediante 3 flujos funcionales distintos** (Portal web, Recepción y Walk-in).

Con un constructor tradicional sería fácil mezclar parámetros o crear una cita Walk-in en una sucursal que no lo admite. Con **Builder**:
1. **`Cita` (`Product`)** es inmutable (constructor privado `private Cita(Builder b)`).
2. **`CitaBuilder` (`Builder`)** declara pasos explícitos (`conPaciente`, `conUbicacion`, `conDetalleClinico`, `conFechaHora`, `conTarifa`, `conEstadoInicial`, `construir`).
3. **`Cita.Builder` (`ConcreteBuilder`)** centraliza todas las validaciones del SRS en `construir()` (cédula de 10 dígitos, tarifa > 0, regla Walk-in solo en Sangolquí y día actual, ventana > 2h para portal).
4. **`DirectorCita` (`Director`)** encapsula las 3 recetas del negocio:
   - `construirPreReservaWeb(...)` → `RF-CIT-02`
   - `construirCitaRecepcion(...)` → `RF-CIT-03`
   - `construirWalkIn(...)` → `RF-CIT-04`

---

## 3. Código PlantUML (`builder_agendamed.puml`)

```plantuml
@startuml builder_agendamed
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam class {
  BorderColor #2B4C7E
  BackgroundColor<<Director>> #DCEBFA
  BackgroundColor<<Builder>> #DCEBFA
  BackgroundColor<<ConcreteBuilder>> #DCEBFA
  BackgroundColor<<Product>> #DCEBFA
}
package presentacion {
  class AgendaMedUI { - servicio : CitaServicio; + mostrarMenu() : void }
}
package servicio {
  class CitaServicio <<Cliente>> {
    - repositorio : CitaRepositorio
    - director : DirectorCita
    + crearPreReservaWeb(...) : Cita
    + crearCitaRecepcion(...) : Cita
    + crearCitaWalkIn(...) : Cita
  }
}
package builder {
  class DirectorCita <<Director>> {
    - builder : CitaBuilder
    + construirPreReservaWeb(...) : Cita
    + construirCitaRecepcion(...) : Cita
    + construirWalkIn(...) : Cita
  }
  interface CitaBuilder <<Builder>> {
    + reiniciar() : CitaBuilder
    + conPaciente(...) : CitaBuilder
    + conUbicacion(...) : CitaBuilder
    + conDetalleClinico(...) : CitaBuilder
    + conFechaHora(...) : CitaBuilder
    + conTarifa(...) : CitaBuilder
    + conEstadoInicial(...) : CitaBuilder
    + construir() : Cita
  }
}
package modelo {
  class Cita <<Product>> { - Cita(b : Builder) }
  class "Cita.Builder" as CitaBuilderConcreto <<ConcreteBuilder>> { + construir() : Cita }
}
AgendaMedUI --> CitaServicio
CitaServicio --> DirectorCita
DirectorCita --> CitaBuilder
CitaBuilderConcreto ..|> CitaBuilder
CitaBuilderConcreto ..> Cita : <<create>>
Cita +-- CitaBuilderConcreto
@enduml
```

---

## 4. Diagrama de Clases UML

![Diagrama Builder AgendaMed](builder_agendamed.png)
