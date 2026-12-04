package interfaz;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import modelo.usuarios.Administrador;

public class PanelAdmin extends JPanel {

    private VentanaPrincipal principal;
    private Administrador adminActual;
    private JLabel lblBienvenida;
    private JTabbedPane pestanas;

    public PanelAdmin(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        lblBienvenida = new JLabel("Panel Administrador");
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> principal.cerrarSesion());
        top.add(lblBienvenida, BorderLayout.WEST);
        top.add(btnSalir, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        pestanas = new JTabbedPane();
        pestanas.addTab("Torneos", new JPanel());
        pestanas.addTab("Sugerencias", new JPanel());
        pestanas.addTab("Traslado", new JPanel());
        pestanas.addTab("Partidos y Mensualidades", new JPanel());
        pestanas.addTab("Gráficas", new JPanel());
        add(pestanas, BorderLayout.CENTER);
    }

    public void cargarDatos(Administrador admin) {
        this.adminActual = admin;
        lblBienvenida.setText("Administrador: " + admin.getNombre());
    }

    public VentanaPrincipal getPrincipal() {
        return principal;
    }

    public Administrador getAdminActual() {
        return adminActual;
    }

    public JTabbedPane getPestanas() {
        return pestanas;
    }
}