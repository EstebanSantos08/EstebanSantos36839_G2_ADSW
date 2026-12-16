# Patrón de Diseño 2: Prototype — Proyecto AgendaMed Renacer

- **Proyecto:** AgendaMed Renacer v4.0 (Centro Médico Renacer — 3 sucursales, 15 médicos)
- **Grupo:** NRC 36839 · Grupo 2 (Esteban Santos, Brayan Criollo, Maycol Celi)
- **Sprint asignado:** Sprint 4 · Epic Diseño (`G2-9`), trabajo "Documento de patrones de diseño" (Brayan Criollo)
- **Tipo de patrón:** Creacional
- **Módulos del SRS impactados:** Módulo DIS (Gestionar Disponibilidad) y Módulo CIT (Reprogramar Cita)

---

## 1. Trazabilidad con el SRS (`SRS_PROPUESTA_1`)

| ID SRS | Requisito | Problema de negocio | Regla aplicada por el Prototype |
| :--- | :--- | :--- | :--- |
| **RF-DIS-01** | Registrar Disponibilidad | `P-004` Disponibilidad dinámica de médicos | Permite registrar bloques con **recurrencia semanal de hasta 3 meses** clonando una plantilla de jornada (sucursal, consultorio, especialidad, slots) sin reescribir cada día. |
| **RF-DIS-02** | Modificar Disponibilidad | `P-004` Médicos con rotativas sector público | La **copia profunda** de `slots` garantiza que modificar o eliminar slots libres en una semana futura nunca afecte ni altere los slots ya reservados de otra semana. |
| **RF-CIT-06** | Reprogramar Cita | `P-001`, `P-010` | Al reprogramar, el sistema clona la cita original conservando su estado (`PENDIENTE_PAGO`/`CONFIRMADA`), pago y número de recibo; si el nuevo slot falla o supera el límite de 2 reprogramaciones, la cita original queda intacta (`RNF-06`). |

---

## 2. Cómo funciona en AgendaMed Renacer

1. **`Prototipo<T>` (`Prototype`)** declara el método `clonar()`.
2. **`RegistroPlantillas<T>` (`Registro de prototipos`)** guarda jornadas base reutilizables de la clínica (por ejemplo: `MATRIZ_MANANA_30M`, `ARCADIA_TARDE_20M`, `SANGOLQUI_MANANA_30M`) y siempre devuelve un clon independiente.
3. **`BloqueDisponibilidad` y `Slot` (`ConcretePrototype`)** implementan copia profunda mediante constructor de copia privado: al clonar un bloque para 4 u 8 semanas, cada bloque recibe su **propia lista de objetos `Slot` clonados**.
4. **`CitaReprogramable` (`ConcretePrototype`)** permite clonar una cita existente antes de aplicar el cambio de fecha/médico/sucursal en `RF-CIT-06`, asegurando atomicidad: si la validación falla (menos de 4 horas, cambio de especialidad o 3.ª reprogramación), el registro guardado nunca se corrompe.

---

## 3. Código PlantUML (`prototype_agendamed.puml`)

```plantuml
@startuml prototype_agendamed
skinparam classAttributeIconSize 0
skinparam shadowing false
skinparam class {
  BorderColor #2B4C7E
  BackgroundColor #DCEBFA
}

class DisponibilidadServicio <<Cliente>> {
  - registro : RegistroPlantillas<BloqueDisponibilidad>
  + generarBloquesRecurrentes(clavePlantilla : String, medico : String, fechaInicio : LocalDate, semanas : int) : List<BloqueDisponibilidad>
  + reprogramarCitaSegura(original : CitaReprogramable, nuevaFecha : LocalDateTime, nuevoMedico : String, nuevaSucursal : String) : CitaReprogramable
}

class "RegistroPlantillas<T>" as RegistroPlantillas <<Registro>> {
  - plantillas : Map<String, Prototipo<T>>
  + registrar(clave : String, prototipo : Prototipo<T>) : void
  + obtenerClon(clave : String) : T
  + claves() : Set<String>
}

interface "Prototipo<T>" as Prototipo <<Prototype>> {
  + clonar() : T
}

class BloqueDisponibilidad <<ConcretePrototype>> {
  - idBloque : String
  - sucursal : String
  - consultorio : String
  - especialidad : String
  - medico : String
  - fecha : LocalDate
  - horaInicio : LocalTime
  - horaFin : LocalTime
  - duracionSlotMin : int
  - slots : List<Slot>
  - BloqueDisponibilidad(origen : BloqueDisponibilidad)
  + clonar() : BloqueDisponibilidad
  + asignarInstancia(nuevoId : String, nuevoMedico : String, nuevaFecha : LocalDate) : void
  + reservarSlot(indice : int) : void
}

class Slot <<ConcretePrototype>> {
  - horaInicio : LocalTime
  - horaFin : LocalTime
  - disponible : boolean
  - Slot(origen : Slot)
  + clonar() : Slot
  + setDisponible(disponible : boolean) : void
}

class CitaReprogramable <<ConcretePrototype>> {
  - id : String
  - especialidad : String
  - sucursal : String
  - medico : String
  - fechaHora : LocalDateTime
  - estado : String
  - numeroRecibo : String
  - reprogramacionesPaciente : int
  - CitaReprogramable(origen : CitaReprogramable)
  + clonar() : CitaReprogramable
  + aplicarCambio(nuevaFecha : LocalDateTime, nuevoMedico : String, nuevaSucursal : String) : void
}

DisponibilidadServicio --> RegistroPlantillas
DisponibilidadServicio ..> CitaReprogramable : clona antes de validar
RegistroPlantillas "1" *-- "*" Prototipo : plantillas
BloqueDisponibilidad ..|> Prototipo
Slot ..|> Prototipo
CitaReprogramable ..|> Prototipo
BloqueDisponibilidad "1" *-- "*" Slot : copia profunda
@enduml
```

---

## 4. Diagrama de Clases UML

![Diagrama Prototype AgendaMed](prototype_agendamed.png)
