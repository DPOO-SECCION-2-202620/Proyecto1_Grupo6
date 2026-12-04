package interfaz;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.torneos.Torneo;
import modelo.usuarios.Socio;

public class PanelSocioTorneos extends JPanel {
    private VentanaPrincipal principal;
    private Socio socioActual;
    private DefaultTableModel modeloTabla;
    private JTable tabla;

    public PanelSocioTorneos(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout(10, 10));

        String[] columnas = {"ID", "Nombre", "Tipo", "Modalidad", "Estado", "Cupos Disp."};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        JButton btnInscribirse = new JButton("Inscribirme");
        JButton btnRetirarse = new JButton("Retirarme");

        btnInscribirse.addActionListener(e -> inscribir());
        btnRetirarse.addActionListener(e -> retirarse());

        sur.add(btnInscribirse);
        sur.add(btnRetirarse);
        add(sur, BorderLayout.SOUTH);
    }

    public void actualizar(Socio socio) {
        this.socioActual = socio;
        modeloTabla.setRowCount(0); 
        for (Torneo t : principal.getClub().getTorneos()) {
   
        		int cupos;
        		if (socio.getPuntos() >= 100) {
        		    cupos = t.getCuposPreferencialesDisponibles();
        		} else {
        		    cupos = t.getCuposEstandarDisponibles();
        		}
        		modeloTabla.addRow(new Object[]{ t.getIdTorneo(), t.getNombre(), t.getTipo(), t.getModalidad(), t.getEstado(), cupos });
        	 
        }
    }

    private void inscribir() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            principal.mostrarError("Selecciona un torneo de la tabla.");
            return;
        }
        String idTorneo = modeloTabla.getValueAt(fila, 0).toString();
        
        try {principal.getClub().inscribirTorneo(idTorneo, socioActual);
        principal.mostrarInfo("Inscripción exitosa");
        actualizar(socioActual);
        }
        catch (Exception e) {
        	principal.mostrarError(e.getMessage());
        }
 
    }

    private void retirarse() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            principal.mostrarError("Selecciona un torneo de la tabla.");
            return;
        }
        String idTorneo = modeloTabla.getValueAt(fila, 0).toString();
       
        try {principal.getClub().retirarSocioDeTorneo(idTorneo, socioActual.getLogin());
        principal.mostrarInfo("Retiro exitosa");
        actualizar(socioActual);
        }
        catch (Exception et) {
        	principal.mostrarError(et.getMessage());
        }
 
        
    }
}