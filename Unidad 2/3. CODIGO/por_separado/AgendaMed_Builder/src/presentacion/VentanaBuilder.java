package presentacion;

import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.Cita;
import servicio.CitaServicio;

public class VentanaBuilder extends JFrame {
    private static final Color NAVY = new Color(15, 41, 66);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color BG = new Color(244, 247, 250);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final CitaServicio servicio;
    private final JComboBox<String> cbCanal = new JComboBox<>(new String[]{
        "Portal Web (RF-CIT-02)", "Recepcion (RF-CIT-03)", "Walk-in (RF-CIT-04)"
    });
    private final JTextField txtId = new JTextField("CIT-001");
    private final JTextField txtCedula = new JTextField("1710034065");
    private final JTextField txtPaciente = new JTextField("Ana Torres");
    private final JComboBox<String> cbSucursal = new JComboBox<>(new String[]{"Matriz Sur", "La Arcadia", "Sangolqui"});
    private final JComboBox<String> cbEspecialidad = new JComboBox<>(new String[]{"Cardiologia", "Medicina General", "Pediatria"});
    private final JComboBox<String> cbMedico = new JComboBox<>(new String[]{"Dr. Carlos Perez", "Dra. Maria Gomez", "Dr. Jorge Vela"});
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Primera consulta", "Control"});
    private final JTextField txtFechaHora = new JTextField();
    private final JTextField txtTarifa = new JTextField("35.00");
    private final JTextField txtRecepcionista = new JTextField("Andrea Ruiz");
    private final JLabel lblEstado = new JLabel("Listo. Validaciones activas: Cedula Modulo 10, Horario RF-CFG-05, RNF-04.");
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
        new Object[]{"ID", "Paciente", "Cedula", "Sucursal", "Especialidad", "Medico", "Fecha/Hora", "USD", "Estado", "Detalle"}, 0
    );
    private int contador = 1;

    public VentanaBuilder(CitaServicio servicio) {
        this.servicio = servicio;
        setTitle("AgendaMed Renacer — Patron Builder (RF-CIT-02, RF-CIT-03, RF-CIT-04)");
        setSize(1080, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        txtFechaHora.setText(siguienteDiaHabil(1, 10, 0).format(FMT));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel titulo = new JLabel("AGENDAMED RENACER · PATRON BUILDER (Creacion Validada de Citas)");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel sub = new JLabel("3 canales reales del SRS con validacion centralizada en Cita.Builder.construir()");
        sub.setForeground(new Color(148, 226, 213));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        header.add(titulo, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Form panel
        JPanel form = new JPanel(new GridLayout(6, 4, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(10, 12, 10, 12),
            BorderFactory.createTitledBorder("Datos de la Cita (DirectorCita + Cita.Builder)")
        ));
        form.add(new JLabel("Canal / Receta:")); form.add(cbCanal);
        form.add(new JLabel("ID Cita:")); form.add(txtId);
        form.add(new JLabel("Cedula (Mod 10):")); form.add(txtCedula);
        form.add(new JLabel("Paciente:")); form.add(txtPaciente);
        form.add(new JLabel("Sucursal:")); form.add(cbSucursal);
        form.add(new JLabel("Especialidad:")); form.add(cbEspecialidad);
        form.add(new JLabel("Medico:")); form.add(cbMedico);
        form.add(new JLabel("Tipo Visita:")); form.add(cbTipo);
        form.add(new JLabel("Fecha (dd/MM/yyyy HH:mm):")); form.add(txtFechaHora);
        form.add(new JLabel("Tarifa (USD):")); form.add(txtTarifa);
        form.add(new JLabel("Recepcionista:")); form.add(txtRecepcionista);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setBackground(Color.WHITE);
        JButton btnCrear = crearBoton("Construir y Guardar Cita", TEAL);
        JButton btnDemoError = crearBoton("Probar Error Walk-in", new Color(217, 119, 6));
        botones.add(btnCrear);
        botones.add(btnDemoError);
        form.add(new JLabel("Acciones:"));
        form.add(botones);

        // Center split: form + table
        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(BG);
        centro.setBorder(new EmptyBorder(0, 12, 0, 12));
        centro.add(form, BorderLayout.NORTH);

        JTable tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setBackground(NAVY);
        tabla.getTableHeader().setForeground(Color.WHITE);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        // Footer status
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        footer.add(lblEstado, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);

        btnCrear.addActionListener(e -> crearCita());
        btnDemoError.addActionListener(e -> {
            cbCanal.setSelectedIndex(2);
            cbSucursal.setSelectedItem("Matriz Sur");
            txtFechaHora.setText(LocalDateTime.now().withHour(10).withMinute(0).format(FMT));
            crearCita();
        });
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton b = new JButton(texto);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private LocalDateTime siguienteDiaHabil(int dias, int hora, int min) {
        LocalDate d = LocalDate.now().plusDays(dias);
        if (d.getDayOfWeek() == DayOfWeek.SUNDAY) d = d.plusDays(1);
        return d.atTime(hora, min);
    }

    private void crearCita() {
        try {
            LocalDateTime fh = LocalDateTime.parse(txtFechaHora.getText().trim(), FMT);
            double tarifa = Double.parseDouble(txtTarifa.getText().trim().replace(",", "."));
            String suc = (String) cbSucursal.getSelectedItem();
            boolean walkInOk = "Sangolqui".equalsIgnoreCase(suc);
            Cita cita;
            int idx = cbCanal.getSelectedIndex();
            if (idx == 0) {
                cita = servicio.crearPreReservaWeb(txtId.getText().trim(), txtCedula.getText().trim(),
                    txtPaciente.getText().trim(), suc, (String) cbEspecialidad.getSelectedItem(),
                    (String) cbMedico.getSelectedItem(), (String) cbTipo.getSelectedItem(), fh, tarifa);
            } else if (idx == 1) {
                cita = servicio.crearCitaRecepcion(txtId.getText().trim(), txtCedula.getText().trim(),
                    txtPaciente.getText().trim(), suc, (String) cbEspecialidad.getSelectedItem(),
                    (String) cbMedico.getSelectedItem(), (String) cbTipo.getSelectedItem(), fh, tarifa,
                    txtRecepcionista.getText().trim());
            } else {
                cita = servicio.crearCitaWalkIn(txtId.getText().trim(), txtCedula.getText().trim(),
                    txtPaciente.getText().trim(), suc, walkInOk, (String) cbEspecialidad.getSelectedItem(),
                    (String) cbMedico.getSelectedItem(), fh, tarifa, txtRecepcionista.getText().trim());
            }
            modeloTabla.addRow(new Object[]{
                cita.getId(), cita.getNombrePaciente(), cita.getCedulaPaciente(), cita.getSucursal(),
                cita.getEspecialidad(), cita.getMedico(), cita.getFechaHoraFormateada(),
                String.format("%.2f", cita.getTarifa()), cita.getEstado(),
                cita.getAnotacionOrigen() != null ? cita.getAnotacionOrigen() : "Pre-reserva 10 min"
            });
            contador++;
            txtId.setText(String.format("CIT-%03d", contador));
            lblEstado.setForeground(new Color(5, 150, 105));
            lblEstado.setText("[OK] Cita creada y validada: " + cita.getId() + " (" + cita.getEstado() + ")");
        } catch (Exception ex) {
            lblEstado.setForeground(new Color(185, 28, 28));
            lblEstado.setText("[VALIDACION RECHAZADA] " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion SRS — Builder", JOptionPane.WARNING_MESSAGE);
        }
    }
}
