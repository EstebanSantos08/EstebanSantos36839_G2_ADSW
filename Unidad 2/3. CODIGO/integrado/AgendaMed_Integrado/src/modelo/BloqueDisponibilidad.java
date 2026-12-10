package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import patron.prototype.Prototipo;

public class BloqueDisponibilidad implements Prototipo<BloqueDisponibilidad> {
    public static class Slot implements Prototipo<Slot> {
        private final LocalTime inicio;
        private final LocalTime fin;
        private boolean libre;

        public Slot(LocalTime inicio, LocalTime fin, boolean libre) {
            this.inicio = inicio;
            this.fin = fin;
            this.libre = libre;
        }

        @Override
        public Slot clonar() { return new Slot(inicio, fin, libre); }
        public LocalTime getInicio() { return inicio; }
        public boolean isLibre() { return libre; }
        public void setLibre(boolean libre) { this.libre = libre; }
        @Override
        public String toString() { return inicio + "-" + fin + (libre ? "[LIBRE]" : "[OCUPADO]"); }
    }

    private String id;
    private final String sucursal;
    private final String consultorio;
    private final String especialidad;
    private String medico;
    private LocalDate fecha;
    private final List<Slot> slots;

    public BloqueDisponibilidad(String id, String sucursal, String consultorio, String especialidad,
                                String medico, LocalDate fecha, LocalTime inicio, LocalTime fin, int min) {
        this.id = id;
        this.sucursal = sucursal;
        this.consultorio = consultorio;
        this.especialidad = especialidad;
        this.medico = medico;
        this.fecha = fecha;
        this.slots = new ArrayList<>();
        LocalTime c = inicio;
        while (!c.plusMinutes(min).isAfter(fin)) {
            slots.add(new Slot(c, c.plusMinutes(min), true));
            c = c.plusMinutes(min);
        }
    }

    private BloqueDisponibilidad(BloqueDisponibilidad o) {
        this.id = o.id;
        this.sucursal = o.sucursal;
        this.consultorio = o.consultorio;
        this.especialidad = o.especialidad;
        this.medico = o.medico;
        this.fecha = o.fecha;
        this.slots = new ArrayList<>();
        for (Slot s : o.slots) this.slots.add(s.clonar());
    }

    @Override
    public BloqueDisponibilidad clonar() { return new BloqueDisponibilidad(this); }

    public void asignar(String nuevoId, String nuevoMedico, LocalDate nuevaFecha) {
        this.id = nuevoId;
        this.medico = nuevoMedico;
        this.fecha = nuevaFecha;
    }

    public String getSucursal() { return sucursal; }
    public String getEspecialidad() { return especialidad; }
    public String getMedico() { return medico; }
    public LocalDate getFecha() { return fecha; }
    public List<Slot> getSlots() { return slots; }

    @Override
    public String toString() {
        return id + " | " + sucursal + " (" + consultorio + ") | " + especialidad + " | " + medico + " | " + fecha + " | " + slots;
    }
}
