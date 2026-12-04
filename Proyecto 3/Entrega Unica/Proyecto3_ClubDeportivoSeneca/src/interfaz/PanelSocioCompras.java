package interfaz;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.tienda.ArticuloCafeteria;
import modelo.tienda.Producto;
import modelo.tienda.Venta;
import modelo.usuarios.Socio;

public class PanelSocioCompras extends JPanel {

    private VentanaPrincipal principal;
    private PanelSocio panelSocio;
    private Socio socioActual;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JTextField txtCantidad;
    private JCheckBox chkUsarBono;

    public PanelSocioCompras(VentanaPrincipal principal, PanelSocio panelSocio) {
        this.principal = principal;
        this.panelSocio = panelSocio;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Código", "Nombre", "Precio", "Categoría"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel sur = new JPanel();
        sur.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField("1", 5);
        sur.add(txtCantidad);

        chkUsarBono = new JCheckBox("Aplicar bono de descuento");
        sur.add(chkUsarBono);

        JButton btnComprar = new JButton("Comprar");
        btnComprar.addActionListener(e -> realizarCompra());
        sur.add(btnComprar);

        add(sur, BorderLayout.SOUTH);
    }

    public void actualizar(Socio socio) {
        this.socioActual = socio;
        modeloTabla.setRowCount(0);
        for (Producto p : principal.getClub().getProductos()) {
            String tipo = (p instanceof ArticuloCafeteria) ? "Cafetería" : "Tienda";
            modeloTabla.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getPrecio(), tipo});
        }
    }

    private void realizarCompra() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            principal.mostrarError("Selecciona un producto de la tabla.");
            return;
        }
        String codigo = modeloTabla.getValueAt(fila, 0).toString();
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            boolean usarBono = chkUsarBono.isSelected();
            Venta v = principal.getClub().comprar(socioActual, codigo, cantidad, usarBono);
            principal.mostrarInfo("Compra exitosa. Total pagado: $" + v.calcularTotalConDescuento());
            panelSocio.cargarDatos(socioActual);
        } catch (Exception ex) {
            principal.mostrarError("Error en la compra: " + ex.getMessage());
        }
    }
}