package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import prototipo.Prototipo;

/**
 * ConcretePrototype: bloque de disponibilidad medica (RF-DIS-01, RF-DIS-02).
 * Realiza COPIA PROFUNDA de sus slots para que reservar o editar una semana no altere otras.
 */
public class BloqueDisponibilidad implements Prototipo<BloqueDisponibilidad> {
    private String idBloque;
    private final String sucursal;
    private final String consultorio;
    private final String especialidad;
    private String medico;
    private LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private final int duracionSlotMin;
    private final List<Slot> slots;

    public BloqueDisponibilidad(String idBloque, String sucursal, String consultorio, String especialidad,
                                String medico, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                                int duracionSlotMin) {
        this.idBloque = idBloque;
        this.sucursal = sucursal;
        this.consultorio = consultorio;
        this.especialidad = especialidad;
        this.medico = medico;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.duracionSlotMin = duracionSlotMin;
        this.slots = generarSlots(horaInicio, horaFin, duracionSlotMin);
    }

    private BloqueDisponibilidad(BloqueDisponibilidad origen) {
        this.idBloque = origen.idBloque;
        this.sucursal = origen.sucursal;
        this.consultorio = origen.consultorio;
        this.especialidad = origen.especialidad;
        this.medico = origen.medico;
        this.fecha = origen.fecha;
        this.horaInicio = origen.horaInicio;
        this.horaFin = origen.horaFin;
        this.duracionSlotMin = origen.duracionSlotMin;
        this.slots = new ArrayList<>();
        for (Slot s : origen.slots) {
            this.slots.add(s.clonar()); // COPIA PROFUNDA de cada slot
        }
    }

    private static List<Slot> generarSlots(LocalTime inicio, LocalTime fin, int min) {
        List<Slot> lista = new ArrayList<>();
        LocalTime cursor = inicio;
        while (!cursor.plusMinutes(min).isAfter(fin)) {
            lista.add(new Slot(cursor, cursor.plusMinutes(min), true));
            cursor = cursor.plusMinutes(min);
        }
        return lista;
    }

    @Override
    public BloqueDisponibilidad clonar() {
        return new BloqueDisponibilidad(this);
    }

    public void asignarInstancia(String nuevoId, String nuevoMedico, LocalDate nuevaFecha) {
        this.idBloque = nuevoId;
        this.medico = nuevoMedico;
        this.fecha = nuevaFecha;
    }

    public void reservarSlot(int indice) {
        slots.get(indice).setDisponible(false);
    }

    public String getIdBloque() { return idBloque; }
    public LocalDate getFecha() { return fecha; }
    public List<Slot> getSlots() { return slots; }

    @Override
    public String toString() {
        return String.format("%s | %s (%s) | %s | %s | Fecha: %s | Slots: %s",
            idBloque, sucursal, consultorio, especialidad, medico, fecha, slots);
    }
}
