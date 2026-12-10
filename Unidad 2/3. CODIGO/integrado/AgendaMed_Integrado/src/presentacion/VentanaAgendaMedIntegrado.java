package presentacion;

import externo.ServiciosExternosSimulados;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.BloqueDisponibilidad;
import modelo.Cita;
import patron.adapter.AdaptadoresExternos;
import patron.adapter.Notificador;
import patron.adapter.PasarelaPago;
import patron.prototype.RegistroPlantillas;
import validacion.ValidadorSRS;

/**
 * Interfaz Grafica Integrada de AgendaMed Renacer (Swing).
 * Reune Prototype + Builder + Adapter en un flujo real con validaciones del SRS v4.0.
 */
public class VentanaAgendaMedIntegrado extends JFrame {
    private static final Color NAVY = new Color(15, 41, 66);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color GREEN = new Color(5, 150, 105);
    private static final Color PURPLE = new Color(124, 58, 237);
    private static final Color BG = new Color(244, 247, 250);
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final RegistroPlantillas<BloqueDisponibilidad> plantillas = new RegistroPlantillas<>();
    private final List<BloqueDisponibilidad> bloques = new ArrayList<>();
    private final List<Cita> citas = new ArrayList<>();
    private final ServiciosExternosSimulados externos = new ServiciosExternosSimulados();
    private final PasarelaPago pasarela = AdaptadoresExternos.crearPasarela(externos);
    private final Notificador email = AdaptadoresExternos.crearEmail(externos);
    private final Notificador sms = AdaptadoresExternos.crearSms(externos);

    private final DefaultTableModel modBloques = new DefaultTableModel(new Object[]{"ID", "Sucursal", "Medico", "Fecha", "Slots"}, 0);
    private final DefaultTableModel modCitas = new DefaultTableModel(new Object[]{"ID", "Paciente", "Cedula", "Sucursal", "Medico", "Fecha/Hora", "USD", "Estado", "Recibo", "Reprogs"}, 0);
    private final JComboBox<String> cbCitasPago = new JComboBox<>();
    private final JComboBox<String> cbCitasReprog = new JComboBox<>();
    private final JTextArea logConsola = new JTextArea(6, 80);
    private final JLabel lblStatus = new JLabel("Sistema listo. Validaciones SRS activas: Cedula Mod 10, Horario RF-CFG-05, RNF-04, PCI DSS, +593.");
    private int seqCita = 1;
    private int seqRecibo = 150;

    public VentanaAgendaMedIntegrado() {
        plantillas.registrar("MATRIZ_CARDIO_AM", new BloqueDisponibilidad(
            "PLANTILLA", "Matriz Sur", "CON-03", "Cardiologia", "Plantilla",
            LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(10, 0), 30
        ));
        plantillas.registrar("ARCADIA_MEDGEN_PM", new BloqueDisponibilidad(
            "PLANTILLA", "La Arcadia", "CON-01", "Medicina General", "Plantilla",
            LocalDate.now(), LocalTime.of(14, 0), LocalTime.of(15, 20), 20
        ));

        setTitle("AgendaMed Renacer v4.0 — Suite Integrada (Prototype + Builder + Adapter)");
        setSize(1160, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel t = new JLabel("AGENDAMED RENACER · PATRONES DE DISENO INTEGRADOS (SRS v4.0)");
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel s = new JLabel("NRC 36839 · Grupo 2 | Flujo completo con validacion de Cedula Modulo 10, Horario Global, Concurrencia y PCI DSS");
        s.setForeground(new Color(148, 226, 213));
        header.add(t, BorderLayout.NORTH);
        header.add(s, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("1. Disponibilidad (Prototype)", crearTabPrototype());
        tabs.addTab("2. Agendar Cita (Builder)", crearTabBuilder());
        tabs.addTab("3. Pago y Notificacion (Adapter)", crearTabAdapter());
        tabs.addTab("4. Reprogramacion (Prototype)", crearTabReprogramacion());
        add(tabs, BorderLayout.CENTER);

        // Bottom console + status
        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setBackground(BG);
        bottom.setBorder(new EmptyBorder(0, 12, 8, 12));
        logConsola.setEditable(false);
        logConsola.setBackground(new Color(15, 23, 42));
        logConsola.setForeground(new Color(226, 232, 240));
        logConsola.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane spLog = new JScrollPane(logConsola);
        spLog.setBorder(BorderFactory.createTitledBorder("Bitacora en vivo de ejecucion de patrones"));
        bottom.add(spLog, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(new EmptyBorder(6, 10, 6, 10));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusPanel.add(lblStatus, BorderLayout.WEST);
        bottom.add(statusPanel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel crearTabPrototype() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(10, 12, 10, 12));

        JComboBox<String> cbPl = new JComboBox<>(new String[]{"MATRIZ_CARDIO_AM", "ARCADIA_MEDGEN_PM"});
        JTextField txtMed = new JTextField("Dr. Carlos Perez");
        JTextField txtFec = new JTextField(siguienteDiaHabil(1).format(FMT_DATE));
        JSpinner spSem = new JSpinner(new SpinnerNumberModel(3, 1, 15, 1));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("RF-DIS-01: Clonar jornada medica recurrente (1..12 semanas)"));
        form.add(new JLabel("Plantilla:")); form.add(cbPl);
        form.add(new JLabel("Medico:")); form.add(txtMed);
        form.add(new JLabel("Inicio (dd/MM/yyyy):")); form.add(txtFec);
        form.add(new JLabel("Semanas:")); form.add(spSem);

        JPanel acc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acc.setBackground(BG);
        JButton btnClonar = crearBoton("Clonar Bloques (Prototype)", GREEN);
        JButton btnOcupar = crearBoton("Ocupar 1er Slot del Bloque", NAVY);
        JButton btnBorrar = crearBoton("Eliminar Bloque (RF-DIS-02)", new Color(185, 28, 28));
        acc.add(btnClonar); acc.add(btnOcupar); acc.add(btnBorrar);

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.setBackground(BG);
        top.add(form, BorderLayout.NORTH);
        top.add(acc, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        JTable tbl = new JTable(modBloques);
        tbl.setRowHeight(23);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);

        btnClonar.addActionListener(e -> {
            try {
                LocalDate ini = LocalDate.parse(txtFec.getText().trim(), FMT_DATE);
                if (ini.isBefore(LocalDate.now())) throw new IllegalArgumentException("La fecha no puede ser pasada (RF-DIS-01).");
                if (ini.getDayOfWeek() == DayOfWeek.SUNDAY) throw new IllegalArgumentException("Clinica cerrada los domingos (RF-CFG-05).");
                int sem = (Integer) spSem.getValue();
                if (sem < 1 || sem > 12) throw new IllegalArgumentException("Recurrencia permitida: 1 a 12 semanas (RF-DIS-01).");
                bloques.clear();
                for (int i = 0; i < sem; i++) {
                    BloqueDisponibilidad cl = plantillas.obtenerClon((String) cbPl.getSelectedItem());
                    cl.asignar("BLQ-S" + (i + 1), txtMed.getText().trim(), ini.plusWeeks(i));
                    bloques.add(cl);
                }
                refrescarBloques();
                ok("[PROTOTYPE RF-DIS-01] Clonados " + sem + " bloques independientes con copia profunda de slots.");
            } catch (Exception ex) { err(ex.getMessage()); }
        });

        btnOcupar.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r < 0) { err("Seleccione un bloque en la tabla."); return; }
            bloques.get(r).getSlots().get(0).setLibre(false);
            refrescarBloques();
            ok("[PROTOTYPE] Slot 0 ocupado solo en " + modBloques.getValueAt(r, 0) + "; las demas semanas siguen LIBRES.");
        });

        btnBorrar.addActionListener(e -> {
            int r = tbl.getSelectedRow();
            if (r < 0) { err("Seleccione un bloque en la tabla."); return; }
            boolean tieneReserva = bloques.get(r).getSlots().stream().anyMatch(s -> !s.isLibre());
            if (tieneReserva) {
                err("El bloque tiene slots reservados; solicite reasignacion a Recepcion (RF-DIS-02).");
                return;
            }
            bloques.remove(r);
            refrescarBloques();
            ok("[RF-DIS-02] Bloque libre eliminado correctamente.");
        });
        return p;
    }

    private JPanel crearTabBuilder() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(10, 12, 10, 12));

        JComboBox<String> cbCanal = new JComboBox<>(new String[]{"Portal Web (RF-CIT-02)", "Recepcion (RF-CIT-03)", "Walk-in (RF-CIT-04)"});
        JTextField txtCed = new JTextField("1710034065");
        JTextField txtPac = new JTextField("Ana Torres");
        JComboBox<String> cbSuc = new JComboBox<>(new String[]{"Matriz Sur", "La Arcadia", "Sangolqui"});
        JComboBox<String> cbEsp = new JComboBox<>(new String[]{"Cardiologia", "Medicina General", "Pediatria"});
        JComboBox<String> cbMed = new JComboBox<>(new String[]{"Dr. Carlos Perez", "Dra. Maria Gomez", "Dr. Jorge Vela"});
        JTextField txtFh = new JTextField(siguienteDiaHabil(1).atTime(10, 0).format(FMT_DT));
        JTextField txtTar = new JTextField("35.00");

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Cita.Builder: Validacion de Cedula Mod 10, Horario Global y RNF-04"));
        form.add(new JLabel("Canal:")); form.add(cbCanal);
        form.add(new JLabel("Cedula (Mod 10):")); form.add(txtCed);
        form.add(new JLabel("Paciente:")); form.add(txtPac);
        form.add(new JLabel("Sucursal:")); form.add(cbSuc);
        form.add(new JLabel("Especialidad:")); form.add(cbEsp);
        form.add(new JLabel("Medico:")); form.add(cbMed);
        form.add(new JLabel("Fecha (dd/MM/yyyy HH:mm):")); form.add(txtFh);
        form.add(new JLabel("Tarifa (USD):")); form.add(txtTar);

        JButton btnCrear = crearBoton("Construir y Registrar Cita (Builder)", BLUE);
        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setBackground(BG);
        top.add(form, BorderLayout.CENTER);
        top.add(btnCrear, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        JTable tbl = new JTable(modCitas);
        tbl.setRowHeight(23);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);

        btnCrear.addActionListener(e -> {
            try {
                LocalDateTime fh = LocalDateTime.parse(txtFh.getText().trim(), FMT_DT);
                double tarifa = Double.parseDouble(txtTar.getText().trim().replace(",", "."));
                String suc = (String) cbSuc.getSelectedItem();
                String med = (String) cbMed.getSelectedItem();
                String ced = txtCed.getText().trim();

                int canal = cbCanal.getSelectedIndex();
                String estado = (canal == 0) ? "PRE_RESERVADA" : (canal == 1 ? "PENDIENTE_PAGO" : "CONFIRMADA");
                String tipo = (canal == 2) ? "Walk-in" : "Primera consulta";

                Cita c = new Cita.Builder()
                    .id(String.format("CIT-2026-%03d", seqCita))
                    .paciente(ced, txtPac.getText().trim())
                    .ubicacion(suc, "Sangolqui".equalsIgnoreCase(suc))
                    .clinica((String) cbEsp.getSelectedItem(), med, tipo)
                    .fechaHora(fh)
                    .tarifa(tarifa)
                    .estado(estado)
                    .construir();

                // RNF-04: evitar doble reserva del mismo medico y hora
                boolean colision = citas.stream().anyMatch(x -> x.getMedico().equals(med) && x.getFechaHora().equals(fh) && !"CANCELADA".equals(x.getEstado()));
                if (colision) throw new IllegalStateException("El horario seleccionado ya no esta disponible (RNF-04).");

                // RF-CIT-02/03: max 2 citas PENDIENTE_PAGO por paciente
                if ("PENDIENTE_PAGO".equals(estado)) {
                    long pend = citas.stream().filter(x -> x.getCedulaPaciente().equals(ced) && "PENDIENTE_PAGO".equals(x.getEstado())).count();
                    if (pend >= 2) throw new IllegalStateException("Limite de 2 citas futuras en PENDIENTE_PAGO alcanzado (RF-CIT-02/03).");
                }

                citas.add(c);
                seqCita++;
                refrescarCitas();
                ok("[BUILDER] Cita creada: " + c.getId() + " (" + c.getEstado() + ") — lista para Pago o Reprogramacion.");
            } catch (Exception ex) { err(ex.getMessage()); }
        });
        return p;
    }

    private JPanel crearTabAdapter() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        JTextField txtToken = new JTextField("tok_visa_4242");
        JTextField txtCorreo = new JTextField("ana.torres@espe.edu.ec");
        JTextField txtCel = new JTextField("0987654321");

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("RF-PAG-01/04 + RF-CIT-08: Pasarela PCI DSS + Correo + SMS (+593)"));
        form.add(new JLabel("Seleccionar Cita:")); form.add(cbCitasPago);
        form.add(new JLabel("Token PCI (tok_...):")); form.add(txtToken);
        form.add(new JLabel("Correo Paciente:")); form.add(txtCorreo);
        form.add(new JLabel("Celular (09XXXXXXXX):")); form.add(txtCel);

        JPanel acc = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        acc.setBackground(BG);
        JButton btnPagar = crearBoton("Cobrar via Pasarela PCI + Notificar (Adapter)", PURPLE);
        JButton btnReemb = crearBoton("Procesar Reembolso 100% (RF-PAG-04)", TEAL);
        acc.add(btnPagar); acc.add(btnReemb);

        p.add(form, BorderLayout.NORTH);
        p.add(acc, BorderLayout.CENTER);

        btnPagar.addActionListener(e -> {
            try {
                Cita c = obtenerCitaSeleccionada(cbCitasPago);
                ValidadorSRS.validarCorreo(txtCorreo.getText().trim());
                ValidadorSRS.validarCelular(txtCel.getText().trim());
                String auth = pasarela.cobrar(c.getId(), c.getTarifa(), txtToken.getText().trim());
                String recibo = String.format("REC-2026-%06d", seqRecibo++);
                c.confirmarPago(recibo, auth);
                email.enviar(txtCorreo.getText().trim(), "Confirmacion AgendaMed", c.getId() + " Recibo " + recibo);
                sms.enviar(txtCel.getText().trim(), "AgendaMed", "Cita " + c.getId() + " CONFIRMADA");
                refrescarCitas();
                ok("[ADAPTER RF-PAG-01/CIT-08] Pago aprobado (" + auth + "), Recibo " + recibo + ", Correo y SMS (+593) enviados.");
            } catch (Exception ex) { err(ex.getMessage()); }
        });

        btnReemb.addActionListener(e -> {
            try {
                Cita c = obtenerCitaSeleccionada(cbCitasPago);
                c.marcarReembolsada();
                email.enviar(txtCorreo.getText().trim(), "Reembolso 100% AgendaMed", "Reembolso procesado para " + c.getId());
                refrescarCitas();
                ok("[ADAPTER RF-PAG-04] Reembolso 100% procesado para " + c.getId() + " (estado CANCELADA).");
            } catch (Exception ex) { err(ex.getMessage()); }
        });
        return p;
    }

    private JPanel crearTabReprogramacion() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));

        JTextField txtNuevaFh = new JTextField(siguienteDiaHabil(4).atTime(11, 30).format(FMT_DT));
        JComboBox<String> cbMed = new JComboBox<>(new String[]{"Dra. Elena Mora", "Dr. Carlos Perez", "Dr. Jorge Vela"});
        JComboBox<String> cbSuc = new JComboBox<>(new String[]{"La Arcadia", "Matriz Sur", "Sangolqui"});

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("RF-CIT-06: Clonar cita, validar reglas (>=4h, max 2) y conservar recibo"));
        form.add(new JLabel("Seleccionar Cita:")); form.add(cbCitasReprog);
        form.add(new JLabel("Nueva Fecha/Hora (dd/MM/yyyy HH:mm):")); form.add(txtNuevaFh);
        form.add(new JLabel("Nuevo Medico:")); form.add(cbMed);
        form.add(new JLabel("Nueva Sucursal:")); form.add(cbSuc);

        JButton btnReprog = crearBoton("Clonar y Reprogramar Cita (Prototype)", TEAL);
        p.add(form, BorderLayout.NORTH);
        p.add(btnReprog, BorderLayout.SOUTH);

        btnReprog.addActionListener(e -> {
            try {
                int idx = cbCitasReprog.getSelectedIndex();
                if (idx < 0 || idx >= citas.size()) throw new IllegalStateException("Primero cree una cita en la pestana 2.");
                Cita original = citas.get(idx);
                LocalDateTime nfh = LocalDateTime.parse(txtNuevaFh.getText().trim(), FMT_DT);
                Cita clon = original.clonar();
                clon.reprogramar(nfh, (String) cbMed.getSelectedItem(), (String) cbSuc.getSelectedItem());
                citas.set(idx, clon);
                refrescarCitas();
                ok("[PROTOTYPE RF-CIT-06] Cita " + clon.getId() + " reprogramada (" + clon.getReprogramaciones() + "/2) conservando estado y recibo.");
            } catch (Exception ex) { err(ex.getMessage()); }
        });
        return p;
    }

    private Cita obtenerCitaSeleccionada(JComboBox<String> combo) {
        int idx = combo.getSelectedIndex();
        if (idx < 0 || idx >= citas.size()) throw new IllegalStateException("Primero cree una cita en la pestana 2 (Builder).");
        return citas.get(idx);
    }

    private void refrescarBloques() {
        modBloques.setRowCount(0);
        for (BloqueDisponibilidad b : bloques) {
            modBloques.addRow(new Object[]{b.toString().split("\\|")[0].trim(), b.getSucursal(), b.getMedico(), b.getFecha().format(FMT_DATE), b.getSlots().toString()});
        }
    }

    private void refrescarCitas() {
        modCitas.setRowCount(0);
        cbCitasPago.removeAllItems();
        cbCitasReprog.removeAllItems();
        for (Cita c : citas) {
            modCitas.addRow(new Object[]{
                c.getId(), c.getNombrePaciente(), c.getCedulaPaciente(), c.getSucursal(),
                c.getMedico(), c.getFechaHoraStr(), String.format("%.2f", c.getTarifa()),
                c.getEstado(), c.getNumeroRecibo() == null ? "-" : c.getNumeroRecibo(),
                c.getReprogramaciones() + "/2"
            });
            String item = c.getId() + " - " + c.getNombrePaciente() + " (" + c.getEstado() + ")";
            cbCitasPago.addItem(item);
            cbCitasReprog.addItem(item);
        }
    }

    private LocalDate siguienteDiaHabil(int dias) {
        LocalDate d = LocalDate.now().plusDays(dias);
        if (d.getDayOfWeek() == DayOfWeek.SUNDAY) d = d.plusDays(1);
        return d;
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton b = new JButton(texto);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private void ok(String msg) {
        lblStatus.setForeground(GREEN);
        lblStatus.setText(msg);
        logConsola.append(msg + "\n");
    }

    private void err(String msg) {
        lblStatus.setForeground(new Color(185, 28, 28));
        lblStatus.setText("[VALIDACION RECHAZADA] " + msg);
        logConsola.append("[VALIDACION RECHAZADA] " + msg + "\n");
        JOptionPane.showMessageDialog(this, msg, "Validacion SRS — AgendaMed", JOptionPane.WARNING_MESSAGE);
    }
}
