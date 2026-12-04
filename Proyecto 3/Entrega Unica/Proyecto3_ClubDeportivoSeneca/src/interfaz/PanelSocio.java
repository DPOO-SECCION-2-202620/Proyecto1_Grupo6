package interfaz;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import modelo.usuarios.Socio;

public class PanelSocio extends JPanel {

    private VentanaPrincipal principal;
    private Socio socioActual;
    private JLabel lblBienvenida;
    private JTabbedPane pestanas;

    public PanelSocio(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        lblBienvenida = new JLabel("Panel Socio");
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> principal.cerrarSesion());
        top.add(lblBienvenida, BorderLayout.WEST);
        top.add(btnSalir, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        pestanas = new JTabbedPane();
        add(pestanas, BorderLayout.CENTER);
    }

    public void cargarDatos(Socio socio) {
        this.socioActual = socio;
        lblBienvenida.setText("Socio: " + socio.getNombre());
    }
}