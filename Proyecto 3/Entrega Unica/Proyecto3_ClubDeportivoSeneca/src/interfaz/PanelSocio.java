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
    private PanelSocioSaldo panelSaldo;
  
    private PanelSocioTorneos panelTorneos;
    private PanelSocioReservas panelReservas;
    private PanelSocioCompras panelCompras;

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
        panelSaldo = new PanelSocioSaldo(principal);
        panelTorneos = new PanelSocioTorneos(principal);
        panelReservas = new PanelSocioReservas(principal);
        panelCompras = new PanelSocioCompras(principal, this);

        pestanas.addTab("Bonos y Saldo", panelSaldo);
        pestanas.addTab("Torneos", panelTorneos);
        
        pestanas.addTab("Reservas", panelReservas);
        pestanas.addTab("Compras", panelCompras);
        add(pestanas, BorderLayout.CENTER);
    }

    public void cargarDatos(Socio socio) {
        this.socioActual = socio;
        lblBienvenida.setText("Socio: " + socio.getNombre());
        panelSaldo.actualizar(socio);
        panelTorneos.actualizar(socio);
        panelReservas.actualizar(socio);
        
        panelCompras.actualizar(socio);
    }
}