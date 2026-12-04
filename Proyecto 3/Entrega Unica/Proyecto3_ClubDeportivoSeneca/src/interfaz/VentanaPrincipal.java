package interfaz;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import modelo.Club;
import modelo.persistencia.PersistenciaClub;
import modelo.usuarios.Administrador;
import modelo.usuarios.Empleado;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

public class VentanaPrincipal extends JFrame {

    private Club club;
    private PersistenciaClub persistencia;
    private boolean cargaExitosa;
    private CardLayout cardLayout;
    private JPanel panelContenedor;

    private PanelLogin panelLogin;
    private PanelSocio panelSocio;
    private PanelEmpleado panelEmpleado;
    private PanelAdmin panelAdmin;

    public VentanaPrincipal() {
        this.persistencia = new PersistenciaClub(Path.of("data"));
        try {
            this.club = persistencia.cargar();
            this.cargaExitosa = true;
        } catch (IOException e) {
            this.club = new Club();
            this.cargaExitosa = false;
            mostrarError("No se pudieron cargar los datos de data/: " + e.getMessage());
        }

        setTitle("Club Deportivo Séneca");
        setSize(950, 650);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        panelLogin = new PanelLogin(this);
        panelSocio = new PanelSocio(this);
        panelEmpleado = new PanelEmpleado(this);
        panelAdmin = new PanelAdmin(this);

        panelContenedor.add(panelLogin, "LOGIN");
        panelContenedor.add(panelSocio, "SOCIO");
        panelContenedor.add(panelEmpleado, "EMPLEADO");
        panelContenedor.add(panelAdmin, "ADMIN");

        add(panelContenedor);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarYGuardar();
            }
        });
    }

    public Club getClub() {
        return club;
    }

    public void iniciarSesion(Usuario usuario) {
        if (usuario instanceof Socio) {
            panelSocio.cargarDatos((Socio) usuario);
            cardLayout.show(panelContenedor, "SOCIO");
        } else if (usuario instanceof Empleado) {
            panelEmpleado.cargarDatos((Empleado) usuario);
            cardLayout.show(panelContenedor, "EMPLEADO");
        } else if (usuario instanceof Administrador) {
            panelAdmin.cargarDatos((Administrador) usuario);
            cardLayout.show(panelContenedor, "ADMIN");
        } else {
            mostrarError("Rol de usuario no soportado en la interfaz.");
        }
    }

    public void cerrarSesion() {
        guardarDatosSeguro();
        cardLayout.show(panelContenedor, "LOGIN");
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void guardarDatosSeguro() {
        if (!cargaExitosa) {
            return;
        }
        try {
            persistencia.guardar(club);
        } catch (IOException ex) {
            mostrarError("Error al guardar datos: " + ex.getMessage());
        }
    }

    private void cerrarYGuardar() {
        guardarDatosSeguro();
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}
