package interfaz;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import modelo.usuarios.Empleado;

public class PanelEmpleado extends JPanel {

    private VentanaPrincipal principal;
    private Empleado empleadoActual;
    private JLabel lblBienvenida;
    private JTabbedPane pestanas;

    public PanelEmpleado(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        lblBienvenida = new JLabel("Panel Empleado");
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> principal.cerrarSesion());
        top.add(lblBienvenida, BorderLayout.WEST);
        top.add(btnSalir, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        pestanas = new JTabbedPane();
        add(pestanas, BorderLayout.CENTER);
    }

    public void cargarDatos(Empleado empleado) {
        this.empleadoActual = empleado;
        lblBienvenida.setText("Empleado: " + empleado.getNombre());
    }
}