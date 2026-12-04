package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.torneos.BonoDeDescuento;
import modelo.usuarios.Socio;

public class PanelSocioSaldo extends JPanel {

    private VentanaPrincipal principal;
    private Socio socioActual;
    private JLabel lblSaldo;
    private JLabel lblPuntos;
    private JLabel lblBono;

    public PanelSocioSaldo(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel centro = new JPanel(new GridLayout(3, 1, 10, 10));
        lblSaldo = new JLabel("Saldo disponible: $0.0");
        lblPuntos = new JLabel("Puntos acumulados: 0");
        lblBono = new JLabel("Bono activo: Ninguno");

        Font fuente = new Font("SansSerif", Font.BOLD, 16);
        lblSaldo.setFont(fuente);
        lblPuntos.setFont(fuente);
        lblBono.setFont(fuente);

        centro.add(lblSaldo);
        centro.add(lblPuntos);
        centro.add(lblBono);
        add(centro, BorderLayout.CENTER);

        JButton btnActualizar = new JButton("Actualizar información");
        btnActualizar.addActionListener(e -> {
            if (socioActual != null) {
                actualizar(socioActual);
            }
        });
        add(btnActualizar, BorderLayout.SOUTH);
    }

    public void actualizar(Socio socio) {
        this.socioActual = socio;
        lblSaldo.setText("Saldo disponible: $" + socio.getSaldo());
        lblPuntos.setText("Puntos acumulados: " + socio.getPuntos());

        BonoDeDescuento bono = socio.getBonoDeDescuento();
        if (bono != null) {
            double porcentaje = bono.getPorcentaje() * 100;
            lblBono.setText("Bono activo: " + porcentaje + "% de descuento");
        } else {
            lblBono.setText("Bono activo: Sin bonos disponibles");
        }
    }
}