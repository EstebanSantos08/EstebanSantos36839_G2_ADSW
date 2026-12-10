package presentacion;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.BloqueDisponibilidad;
import modelo.CitaReprogramable;
import servicio.DisponibilidadServicio;

public class VentanaPrototype extends JFrame {
    private static final Color NAVY = new Color(15, 41, 66);
    private static final Color GREEN = new Color(5, 150, 105);
    private static final Color BG = new Color(244, 247, 250);
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final DisponibilidadServicio servicio;
    private final List<BloqueDisponibilidad> bloques = new ArrayList<>();
    private CitaReprogramable citaActual;

    private final DefaultTableModel modeloBloques = new DefaultTableModel(
        new Object[]{"ID Bloque", "Fecha", "Medico", "Slots (Copia Profunda)"}, 0
    );
    private final JLabel lblEstado = new JLabel("Listo. Pruebe clonar bloques (RF-DIS-01), reservar un slot y comprobar copia profunda.");

    public VentanaPrototype(DisponibilidadServicio servicio) {
        this.servicio = servicio;
        LocalDate base = LocalDate.now().plusDays(2);
        if (base.getDayOfWeek() == DayOfWeek.SUNDAY) base = base.plusDays(1);
        this.citaActual = new CitaReprogramable(
            "CIT-010", "Cardiologia", "Matriz Sur", "Dr. Carlos Perez",
            base.atTime(9, 0), "CONFIRMADA", "REC-2026-000142", 0
        );

        setTitle("AgendaMed Renacer — Patron Prototype (RF-DIS-01, RF-DIS-02, RF-CIT-06)");
        setSize(1060, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel t = new JLabel("AGENDAMED RENACER · PATRON PROTOTYPE (Copia Profunda y Reprogramacion Segura)");
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel s = new JLabel("Clonacion de jornadas semanales sin compartir slots + Reprogramacion atomica conservando recibo");
        s.setForeground(new Color(148, 226, 213));
        header.add(t, BorderLayout.NORTH);
        header.add(s, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("1. Bloques Recurrentes (RF-DIS-01 / 02)", crearPanelBloques());
        tabs.addTab("2. Reprogramacion Segura (RF-CIT-06)", crearPanelReprogramacion());
        add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        footer.add(lblEstado, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel crearPanelBloques() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(10, 12, 10, 12));

        LocalDate inicioDef = LocalDate.now().plusDays(1);
        if (inicioDef.getDayOfWeek() == DayOfWeek.SUNDAY) inicioDef = inicioDef.plusDays(1);

        JComboBox<String> cbPlantilla = new JComboBox<>(new String[]{"MATRIZ_MANANA_30M", "ARCADIA_TARDE_20M"});
        JTextField txtMedico = new JTextField("Dr. Carlos Perez");
        JTextField txtFecha = new JTextField(inicioDef.format(FMT_DATE));
        JSpinner spSemanas = new JSpinner(new SpinnerNumberModel(3, 1, 15, 1));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Clonar desde RegistroPlantillas<BloqueDisponibilidad>"));
        form.add(new JLabel("Plantilla:")); form.add(cbPlantilla);
        form.add(new JLabel("Medico:")); form.add(txtMedico);
        form.add(new JLabel("Fecha inicio (dd/MM/yyyy):")); form.add(txtFecha);
        form.add(new JLabel("Semanas (1..12):")); form.add(spSemanas);

        JPanel acc = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        acc.setBackground(BG);
        JButton btnClonar = crearBoton("Clonar Bloques Semanales", GREEN);
        JButton btnReservar = crearBoton("Reservar 1er Slot del Bloque Seleccionado", NAVY);
        JButton btnEliminar = crearBoton("Eliminar Bloque Seleccionado (RF-DIS-02)", new Color(185, 28, 28));
        acc.add(btnClonar); acc.add(btnReservar); acc.add(btnEliminar);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBackground(BG);
        top.add(form, BorderLayout.NORTH);
        top.add(acc, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        JTable tabla = new JTable(modeloBloques);
        tabla.setRowHeight(24);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnClonar.addActionListener(e -> {
            try {
                LocalDate f = LocalDate.parse(txtFecha.getText().trim(), FMT_DATE);
                int sem = (Integer) spSemanas.getValue();
                List<BloqueDisponibilidad> nuevos = servicio.generarBloquesRecurrentes(
                    (String) cbPlantilla.getSelectedItem(), txtMedico.getText(), f, sem
                );
                bloques.clear();
                bloques.addAll(nuevos);
                refrescarTablaBloques();
                setOk("Se clonaron " + nuevos.size() + " bloques independientes (copia profunda de slots).");
            } catch (Exception ex) {
                setError(ex.getMessage());
            }
        });

        btnReservar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { setError("Seleccione un bloque en la tabla primero."); return; }
            bloques.get(row).reservarSlot(0);
            refrescarTablaBloques();
            setOk("Slot 0 reservado solo en " + bloques.get(row).getIdBloque() + "; los demas bloques siguen LIBRES (copia profunda).");
        });

        btnEliminar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { setError("Seleccione un bloque en la tabla primero."); return; }
            try {
                servicio.validarEliminacionBloque(bloques.get(row));
                String id = bloques.get(row).getIdBloque();
                bloques.remove(row);
                refrescarTablaBloques();
                setOk("Bloque " + id + " eliminado (no tenia slots reservados).");
            } catch (Exception ex) {
                setError(ex.getMessage());
            }
        });

        return p;
    }

    private JPanel crearPanelReprogramacion() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        JTextArea txtCita = new JTextArea(5, 60);
        txtCita.setEditable(false);
        txtCita.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtCita.setText("CITA ACTUAL:\n" + citaActual);

        LocalDate nuevaDef = LocalDate.now().plusDays(5);
        if (nuevaDef.getDayOfWeek() == DayOfWeek.SUNDAY) nuevaDef = nuevaDef.plusDays(1);

        JTextField txtNuevaFecha = new JTextField(nuevaDef.atTime(10, 30).format(FMT_DT));
        JComboBox<String> cbMedico = new JComboBox<>(new String[]{"Dra. Elena Mora", "Dr. Carlos Perez", "Dr. Jorge Vela"});
        JComboBox<String> cbSucursal = new JComboBox<>(new String[]{"La Arcadia", "Matriz Sur", "Sangolqui"});

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Reprogramar sobre Clon (RF-CIT-06 · Maximo 2 veces)"));
        form.add(new JLabel("Nueva fecha/hora (dd/MM/yyyy HH:mm):")); form.add(txtNuevaFecha);
        form.add(new JLabel("Nuevo medico:")); form.add(cbMedico);
        form.add(new JLabel("Nueva sucursal:")); form.add(cbSucursal);

        JButton btnReprog = crearBoton("Clonar, Validar y Reprogramar Cita", GREEN);
        btnReprog.addActionListener(e -> {
            try {
                LocalDateTime nf = LocalDateTime.parse(txtNuevaFecha.getText().trim(), FMT_DT);
                CitaReprogramable clonValido = servicio.reprogramarCitaSegura(
                    citaActual, nf, (String) cbMedico.getSelectedItem(), (String) cbSucursal.getSelectedItem()
                );
                String prev = citaActual.toString();
                citaActual = clonValido;
                txtCita.setText("ANTERIOR:\n" + prev + "\n\nACTUALIZADA (CLON VALIDADO):\n" + citaActual);
                setOk("Reprogramacion aplicada (" + citaActual.getReprogramacionesPaciente() + "/2) conservando estado y recibo.");
            } catch (Exception ex) {
                setError(ex.getMessage());
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(txtCita), BorderLayout.CENTER);
        p.add(btnReprog, BorderLayout.SOUTH);
        return p;
    }

    private void refrescarTablaBloques() {
        modeloBloques.setRowCount(0);
        for (BloqueDisponibilidad b : bloques) {
            modeloBloques.addRow(new Object[]{b.getIdBloque(), b.getFecha().format(FMT_DATE), b.toString().split("\\|")[3].trim(), b.getSlots().toString()});
        }
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton b = new JButton(texto);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private void setOk(String msg) {
        lblEstado.setForeground(GREEN);
        lblEstado.setText("[OK] " + msg);
    }

    private void setError(String msg) {
        lblEstado.setForeground(new Color(185, 28, 28));
        lblEstado.setText("[VALIDACION RECHAZADA] " + msg);
        JOptionPane.showMessageDialog(this, msg, "Validacion SRS — Prototype", JOptionPane.WARNING_MESSAGE);
    }
}
