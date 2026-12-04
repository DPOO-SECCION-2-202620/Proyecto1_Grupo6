package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.comun.Modalidad;
import modelo.comun.TipoDisciplina;
import modelo.individual.DisciplinaIndividual;
import modelo.individual.Reserva;
import modelo.usuarios.Socio;

public class PanelSocioReservas extends JPanel {

    private VentanaPrincipal principal;
    private Socio socioActual;
    private JComboBox<TipoDisciplina> cbDisciplina;
    private JComboBox<Modalidad> cbModalidad;
    private JTextField txtCodigoInstalacion, txtFecha, txtHora, txtDuracion, txtJugadores;
    private DefaultTableModel modeloTabla;

    public PanelSocioReservas(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        cbDisciplina = new JComboBox<>(TipoDisciplina.values());
        cbModalidad = new JComboBox<>(Modalidad.values());
        txtCodigoInstalacion = new JTextField("CANCHA-01");
        txtFecha = new JTextField(LocalDate.now().plusDays(1).toString());
        txtHora = new JTextField("10:00");
        txtDuracion = new JTextField("60");
        txtJugadores = new JTextField("2");
        JButton btnReservar = new JButton("Crear Reserva");
        btnReservar.addActionListener(e -> crearReserva());

        form.add(new JLabel("Disciplina:")); form.add(cbDisciplina);
        form.add(new JLabel("Modalidad:")); form.add(cbModalidad);
        form.add(new JLabel("Cód. Instalación:")); form.add(txtCodigoInstalacion);
        form.add(new JLabel("Fecha (AAAA-MM-DD):")); form.add(txtFecha);
        form.add(new JLabel("Hora (HH:MM):")); form.add(txtHora);
        form.add(new JLabel("Duración (min):")); form.add(txtDuracion);
        form.add(new JLabel("Jugadores:")); form.add(txtJugadores);
        form.add(new JLabel("")); form.add(btnReservar);
        add(form, BorderLayout.NORTH);

        String[] cols = {"Instalación", "Disciplina", "Fecha", "Hora", "Duración", "Modalidad"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        add(new JScrollPane(new JTable(modeloTabla)), BorderLayout.CENTER);
    }

    public void actualizar(Socio socio) {
        this.socioActual = socio;
        modeloTabla.setRowCount(0);
        for (DisciplinaIndividual d : principal.getClub().getDisciplinas()) {
            for (Reserva r : d.getReservas()) {
                if (r.getSocio() == socio) {
                    modeloTabla.addRow(new Object[]{
                        r.getCodigoInstalacion(), d.getTipo(), r.getFecha(),
                        r.getHoraInicio(), r.getDuracionMinutos(), r.getModalidad()
                    });
                }
            }
        }
    }

    private void crearReserva() {
        try {
            TipoDisciplina tipo = (TipoDisciplina) cbDisciplina.getSelectedItem();
            Modalidad mod = (Modalidad) cbModalidad.getSelectedItem();
            String codInstalacion = txtCodigoInstalacion.getText().trim();
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            LocalTime hora = LocalTime.parse(txtHora.getText().trim());
            int dur = Integer.parseInt(txtDuracion.getText().trim());
            int jug = Integer.parseInt(txtJugadores.getText().trim());

            principal.getClub().reservar(socioActual, tipo, codInstalacion, fecha, hora, dur, jug, mod);
            principal.mostrarInfo("Reserva creada exitosamente.");
            actualizar(socioActual);
        } catch (Exception ex) {
            principal.mostrarError("Error al reservar: " + ex.getMessage());
        }
    }
}