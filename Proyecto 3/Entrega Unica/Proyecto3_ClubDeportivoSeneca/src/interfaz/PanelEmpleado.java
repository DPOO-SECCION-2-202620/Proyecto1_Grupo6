package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.comun.Alergeno;
import modelo.tienda.SugerenciaProducto;
import modelo.torneos.Torneo;
import modelo.usuarios.Empleado;

public class PanelEmpleado extends JPanel {

    private VentanaPrincipal principal;
    private Empleado empleadoActual;
    private JLabel lblBienvenida;
    private JTabbedPane pestanas;

    private DefaultTableModel modeloSugerencias;
    private JTextField txtCodSug, txtNomSug, txtDescSug, txtPrecioSug;
    private JCheckBox chkEsSnack;
    private JList<Alergeno> listaAlergenos;

    private DefaultTableModel modeloTorneos;
    private JTable tablaTorneos;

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
        pestanas.addTab("Sugerencias de Productos", crearPanelSugerencias());
        pestanas.addTab("Torneos", crearPanelTorneos());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel crearPanelSugerencias() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Código", "Nombre", "Descripción", "Precio", "Estado"};
        modeloSugerencias = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        panel.add(new JScrollPane(new JTable(modeloSugerencias)), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        txtCodSug = new JTextField("SUG-01");
        txtNomSug = new JTextField();
        txtDescSug = new JTextField();
        txtPrecioSug = new JTextField("5000");
        chkEsSnack = new JCheckBox("Es Snack");
        listaAlergenos = new JList<>(Alergeno.values());
        JButton btnEnviar = new JButton("Enviar Sugerencia");
        btnEnviar.addActionListener(e -> enviarSugerencia());

        form.add(new JLabel("Código:")); form.add(txtCodSug);
        form.add(new JLabel("Nombre:")); form.add(txtNomSug);
        form.add(new JLabel("Descripción:")); form.add(txtDescSug);
        form.add(new JLabel("Precio:")); form.add(txtPrecioSug);
        form.add(chkEsSnack); form.add(new JLabel("Alérgenos (Ctrl+clic):"));
        form.add(new JScrollPane(listaAlergenos)); form.add(btnEnviar);

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelTorneos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Nombre", "Tipo", "Modalidad", "Estado"};
        modeloTorneos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaTorneos = new JTable(modeloTorneos);
        panel.add(new JScrollPane(tablaTorneos), BorderLayout.CENTER);

        JButton btnInscribir = new JButton("Inscribirme en Torneo");
        btnInscribir.addActionListener(e -> inscribirTorneo());
        panel.add(btnInscribir, BorderLayout.SOUTH);
        return panel;
    }

    public void cargarDatos(Empleado empleado) {
        this.empleadoActual = empleado;
        lblBienvenida.setText("Empleado: " + empleado.getNombre());
        refrescar();
    }

    private void refrescar() {
        modeloSugerencias.setRowCount(0);
        for (SugerenciaProducto s : principal.getClub().sugerenciasDe(empleadoActual)) {
            modeloSugerencias.addRow(new Object[]{
                s.getCodigo(), s.getNombre(), s.getDescripcion(), s.getPrecio(), s.getEstado()
            });
        }

        modeloTorneos.setRowCount(0);
        for (Torneo t : principal.getClub().getTorneos()) {
            modeloTorneos.addRow(new Object[]{
                t.getIdTorneo(), t.getNombre(), t.getTipo(), t.getModalidad(), t.getEstado()
            });
        }
    }

    private void enviarSugerencia() {
        try {
            String cod = txtCodSug.getText().trim();
            String nom = txtNomSug.getText().trim();
            String desc = txtDescSug.getText().trim();
            double precio = Double.parseDouble(txtPrecioSug.getText().trim());
            boolean esSnack = chkEsSnack.isSelected();

            if (cod.isEmpty() || nom.isEmpty() || desc.isEmpty()) {
                principal.mostrarError("Completa código, nombre y descripción.");
                return;
            }

            SugerenciaProducto s = new SugerenciaProducto(
                LocalDate.now(), desc, empleadoActual, cod, nom, precio, esSnack
            );
            if (esSnack) {
                List<Alergeno> seleccionados = new ArrayList<>(listaAlergenos.getSelectedValuesList());
                s.declararAlergenos(seleccionados);
            }

            principal.getClub().agregarSugerenciaProducto(s);
            principal.mostrarInfo("Sugerencia enviada correctamente.");
            refrescar();
        } catch (Exception ex) {
            principal.mostrarError("Error al enviar sugerencia: " + ex.getMessage());
        }
    }

    private void inscribirTorneo() {
        int fila = tablaTorneos.getSelectedRow();
        if (fila == -1) {
            principal.mostrarError("Selecciona un torneo de la tabla.");
            return;
        }
        String idTorneo = modeloTorneos.getValueAt(fila, 0).toString();
        try {
            principal.getClub().inscribirEmpleadoEnTorneo(idTorneo, empleadoActual);
            principal.mostrarInfo("Inscripción de empleado exitosa.");
            refrescar();
        } catch (Exception ex) {
            principal.mostrarError(ex.getMessage());
        }
    }
}