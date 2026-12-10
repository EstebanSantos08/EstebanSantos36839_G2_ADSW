package presentacion;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import modelo.ResultadoPago;
import servicio.PagoNotificacionServicio;

public class VentanaAdapter extends JFrame {
    private static final Color NAVY = new Color(15, 41, 66);
    private static final Color PURPLE = new Color(124, 58, 237);
    private static final Color BG = new Color(244, 247, 250);

    private final PagoNotificacionServicio servicio;
    private final JTextField txtCita = new JTextField("CIT-001");
    private final JTextField txtMonto = new JTextField("35.00");
    private final JTextField txtToken = new JTextField("tok_visa_983412");
    private final JTextField txtCorreo = new JTextField("ana.torres@espe.edu.ec");
    private final JTextField txtCelular = new JTextField("0987654321");
    private final JTextField txtAuthReembolso = new JTextField("");
    private final JTextArea logArea = new JTextArea();
    private final JLabel lblEstado = new JLabel("Listo. Validaciones activas: No doble cobro, No doble reembolso, Token PCI, 09XXXXXXXX -> +593.");

    public VentanaAdapter(PagoNotificacionServicio servicio) {
        this.servicio = servicio;
        setTitle("AgendaMed Renacer — Patron Adapter (RF-PAG-01, RF-PAG-04, RF-CIT-08)");
        setSize(980, 590);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel t = new JLabel("AGENDAMED RENACER · PATRON ADAPTER (Pasarela PCI DSS + Correo/SMS)");
        t.setForeground(Color.WHITE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel s = new JLabel("Desacopla 3 APIs externas incompatibles (centavos, HTTP 202, E.164 +593) sin modificar el dominio");
        s.setForeground(new Color(196, 181, 253));
        header.add(t, BorderLayout.NORTH);
        header.add(s, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Pago en Linea PCI DSS y Notificaciones (sin WhatsApp)"));
        form.add(new JLabel("ID Cita:")); form.add(txtCita);
        form.add(new JLabel("Monto (USD):")); form.add(txtMonto);
        form.add(new JLabel("Token PCI (tok_...):")); form.add(txtToken);
        form.add(new JLabel("Correo:")); form.add(txtCorreo);
        form.add(new JLabel("Celular (09XXXXXXXX):")); form.add(txtCelular);
        form.add(new JLabel("Auth para Reembolso:")); form.add(txtAuthReembolso);

        JButton btnCobrar = crearBoton("Cobrar y Notificar (Adapter)", PURPLE);
        JButton btnReembolsar = crearBoton("Reembolsar 100% (RF-PAG-04)", new Color(13, 148, 136));
        form.add(btnCobrar);
        form.add(btnReembolsar);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBackground(BG);
        centro.setBorder(new EmptyBorder(0, 12, 0, 12));
        centro.add(form, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setBackground(new Color(15, 23, 42));
        logArea.setForeground(new Color(226, 232, 240));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        centro.add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(8, 14, 8, 14));
        lblEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        footer.add(lblEstado, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);

        btnCobrar.addActionListener(e -> ejecutarCobro());
        btnReembolsar.addActionListener(e -> ejecutarReembolso());
    }

    private void ejecutarCobro() {
        try {
            double monto = Double.parseDouble(txtMonto.getText().trim().replace(",", "."));
            ResultadoPago res = servicio.cobrarYNotificar(
                txtCita.getText().trim(), monto, txtToken.getText().trim(),
                txtCorreo.getText().trim(), txtCelular.getText().trim()
            );
            logArea.append("[COBRO PCI DSS] " + res + "\n");
            if (res.isAprobado()) {
                txtAuthReembolso.setText(res.getCodigoAutorizacion());
                logArea.append("   -> PasarelaPagoAdapter tradujo USD " + monto + " a " + Math.round(monto * 100) + " centavos.\n");
                logArea.append("   -> EmailAdapter envio SMTP a " + txtCorreo.getText().trim() + "\n");
                logArea.append("   -> SmsAdapter adapto " + txtCelular.getText().trim() + " a +593" + txtCelular.getText().trim().substring(1) + "\n\n");
                lblEstado.setForeground(new Color(5, 150, 105));
                lblEstado.setText("[OK] Pago aprobado (" + res.getCodigoAutorizacion() + ") y notificaciones enviadas.");
            } else {
                lblEstado.setForeground(new Color(185, 28, 28));
                lblEstado.setText("[RECHAZADO] " + res.getMensaje());
            }
        } catch (Exception ex) {
            lblEstado.setForeground(new Color(185, 28, 28));
            lblEstado.setText("[VALIDACION RECHAZADA] " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion SRS — Adapter", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ejecutarReembolso() {
        try {
            double monto = Double.parseDouble(txtMonto.getText().trim().replace(",", "."));
            boolean ok = servicio.procesarReembolso(txtAuthReembolso.getText().trim(), monto, txtCorreo.getText().trim());
            logArea.append("[REEMBOLSO 100% RF-PAG-04] Auth=" + txtAuthReembolso.getText().trim() + " | Procesado=" + ok + "\n\n");
            lblEstado.setForeground(ok ? new Color(5, 150, 105) : new Color(185, 28, 28));
            lblEstado.setText(ok ? "[OK] Reembolso del 100% procesado y notificado por correo." : "[ERROR] Reembolso rechazado por pasarela.");
        } catch (Exception ex) {
            lblEstado.setForeground(new Color(185, 28, 28));
            lblEstado.setText("[VALIDACION RECHAZADA] " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion SRS — Reembolso", JOptionPane.WARNING_MESSAGE);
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
}
