package interfaz;

import java.awt.*;
import java.time.*;
import javax.swing.*;
import modelo.Club;
import modelo.comun.TipoDisciplina;
import modelo.tienda.*;
import modelo.torneos.Torneo;
import modelo.usuarios.*;

public class PanelAdmin extends JPanel {
    private final VentanaPrincipal principal;
    private Administrador adminActual;
    private final JLabel lblBienvenida = new JLabel("Panel Administrador");
    private final JTabbedPane pestanas = new JTabbedPane();
    private final DefaultListModel<String> torneos = new DefaultListModel<>();
    private final DefaultListModel<String> sugerencias = new DefaultListModel<>();
    private final JList<String> listaTorneos = new JList<>(torneos);
    private final JList<String> listaSugerencias = new JList<>(sugerencias);
    private final PanelGraficasAdmin graficas;

    public PanelAdmin(VentanaPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        top.add(lblBienvenida, BorderLayout.WEST);
        JButton salir = new JButton("Cerrar sesión");
        salir.addActionListener(e -> principal.cerrarSesion());
        top.add(salir, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        pestanas.addTab("Torneos", panelTorneos());
        pestanas.addTab("Sugerencias", panelSugerencias());
        pestanas.addTab("Traslado", panelTraslado());
        pestanas.addTab("Partidos y Mensualidades", panelRegistros());
        graficas = new PanelGraficasAdmin(principal.getClub());
        pestanas.addTab("Gráficas", graficas);
        pestanas.addChangeListener(e -> { refrescar(); if (pestanas.getSelectedComponent() == graficas) graficas.actualizar(); });
        add(pestanas, BorderLayout.CENTER);
    }
    private Club club() { return principal.getClub(); }
    public void cargarDatos(Administrador admin) {
        adminActual = admin;
        lblBienvenida.setText("Administrador: " + admin.getNombre());
        refrescar();
        graficas.actualizar();
    }
    public VentanaPrincipal getPrincipal() { return principal; }
    public Administrador getAdminActual() { return adminActual; }
    public JTabbedPane getPestanas() { return pestanas; }
    private void refrescar() {
        torneos.clear();
        for (Torneo t : club().getTorneos()) torneos.addElement(t.getIdTorneo()+" | "+t.getNombre()+" | "+t.getEstado());
        sugerencias.clear();
        for (SugerenciaProducto s : club().getSugerencias()) sugerencias.addElement(s.getCodigo()+" | "+s.getNombre()+" | "+s.getEstado()+" | "+s.getDescripcion());
    }
    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> { try { accion.run(); } catch (RuntimeException ex) { principal.mostrarError(ex.getMessage()); } });
        return b;
    }
    private JPanel listado(JList<String> lista, JButton... botones) {
        JPanel p = new JPanel(new BorderLayout());
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(lista), BorderLayout.CENTER);
        JPanel pie = new JPanel(); for (JButton b : botones) pie.add(b);
        p.add(pie, BorderLayout.SOUTH); return p;
    }
    private Torneo torneo() {
        int i = listaTorneos.getSelectedIndex();
        if (i < 0) throw new IllegalArgumentException("Selecciona un torneo.");
        return club().getTorneos().get(i);
    }
    private SugerenciaProducto sugerencia() {
        int i = listaSugerencias.getSelectedIndex();
        if (i < 0) throw new IllegalArgumentException("Selecciona una sugerencia.");
        return club().getSugerencias().get(i);
    }
    private JPanel panelTorneos() {
        return listado(listaTorneos, boton("Crear", this::crearTorneo), boton("Iniciar", () -> { torneo().iniciar(); refrescar(); }), boton("Finalizar", () -> {
            Torneo t = torneo();
            JComboBox<String> ganador = new JComboBox<>();
            for (Socio s : t.getInscripcionesSocios()) ganador.addItem(s.getLogin());
            if (formulario("Finalizar torneo", "Ganador", ganador)) {
                principal.mostrarInfo(club().finalizarTorneoYEntregarPremio(t.getIdTorneo(), seleccionado(ganador))); refrescar();
            }
        }), boton("Actualizar", this::refrescar));
    }
    private void crearTorneo() {
        JTextField id = new JTextField(), nombre = new JTextField(), cupo = new JTextField("10"), tarifa = new JTextField("0"), fecha = new JTextField(LocalDate.now().toString()), inicio = new JTextField("09:00"), fin = new JTextField("11:00");
        JComboBox<Torneo.Tipo> tipo = new JComboBox<>(Torneo.Tipo.values());
        if (!formulario("Crear torneo individual", "ID",id,"Nombre",nombre,"Tipo",tipo,"Cupo",cupo,"Tarifa",tarifa,"Fecha (AAAA-MM-DD)",fecha,"Inicio (HH:mm)",inicio,"Fin (HH:mm)",fin)) return;
        if (club().buscarTorneo(texto(id)) != null) throw new IllegalArgumentException("El ID ya existe.");
        Torneo.Tipo t = (Torneo.Tipo) tipo.getSelectedItem();
        Torneo nuevo = new Torneo(texto(id),texto(nombre),t,Torneo.Modalidad.INDIVIDUAL,positivo(cupo),t==Torneo.Tipo.RECREATIVO?0:Double.parseDouble(texto(tarifa)));
        nuevo.programar(LocalDate.parse(texto(fecha)),LocalTime.parse(texto(inicio)),LocalTime.parse(texto(fin)));
        club().agregarTorneo(nuevo); refrescar(); principal.mostrarInfo("Torneo creado.");
    }
    private JPanel panelSugerencias() {
        return listado(listaSugerencias, boton("Aprobar", () -> {club().aprobarSugerencia(sugerencia()); refrescar();}), boton("Rechazar", () -> {club().rechazarSugerencia(sugerencia()); refrescar();}), boton("Actualizar",this::refrescar));
    }
    private JPanel panelTraslado() {
        JPanel p = new JPanel(new FlowLayout());
        p.add(boton("Trasladar producto", () -> {
            JComboBox<String> origen = new JComboBox<>(), destino = new JComboBox<>(), producto = new JComboBox<>();
            for (Ubicacion u : club().getUbicaciones()) {origen.addItem(u.getNombre()); destino.addItem(u.getNombre());}
            for (Producto pr : club().getProductos()) producto.addItem(pr.getCodigo());
            JTextField cantidad = new JTextField("1");
            if (formulario("Traslado", "Origen",origen,"Destino",destino,"Código de producto",producto,"Cantidad",cantidad)) {
                club().trasladarProducto(seleccionado(origen),seleccionado(destino),seleccionado(producto),positivo(cantidad)); principal.mostrarInfo("Traslado exitoso.");
            }
        })); return p;
    }
    private JPanel panelRegistros() {
        JPanel p = new JPanel(new FlowLayout());
        p.add(boton("Registrar partido de práctica", this::registrarPartido));
        p.add(boton("Registrar mensualidad", () -> {
            JComboBox<String> socio = socios(); JTextField fecha = new JTextField(LocalDate.now().toString());
            if (formulario("Mensualidad","Socio",socio,"Fecha (AAAA-MM-DD)",fecha)) {
                club().registrarMensualidad(seleccionado(socio),LocalDate.parse(texto(fecha))); principal.mostrarInfo("Mensualidad registrada.");
            }
        })); return p;
    }
    private void registrarPartido() {
        JComboBox<TipoDisciplina> disciplina = new JComboBox<>(new TipoDisciplina[]{TipoDisciplina.TENIS,TipoDisciplina.TENIS_DE_MESA});
        JComboBox<String> uno = socios(), dos = socios();
        JTextField fecha = new JTextField(LocalDate.now().toString()), sets1 = new JTextField("2"), sets2 = new JTextField("0");
        if (formulario("Partido individual de práctica", "Disciplina",disciplina,"Fecha (AAAA-MM-DD)",fecha,"Jugador 1",uno,"Sets jugador 1",sets1,"Jugador 2",dos,"Sets jugador 2",sets2)) {
            String a = seleccionado(uno), b = seleccionado(dos);
            if (a.equals(b)) throw new IllegalArgumentException("Selecciona dos jugadores distintos.");
            int x = Integer.parseInt(texto(sets1)), y = Integer.parseInt(texto(sets2));
            if (x < 0 || y < 0 || x == y) throw new IllegalArgumentException("Sets no negativos y un ganador obligatorio.");
            club().registrarPartidoPractica((TipoDisciplina)disciplina.getSelectedItem(),LocalDate.parse(texto(fecha)),a,x,b,y); principal.mostrarInfo("Partido registrado.");
        }
    }
    private JComboBox<String> socios() {
        JComboBox<String> c = new JComboBox<>(); for (Usuario u : club().getUsuarios()) if (u instanceof Socio) c.addItem(u.getLogin()); return c;
    }
    private boolean formulario(String titulo, Object... campos) {
        JPanel p = new JPanel(new GridLayout(0,2,8,8));
        for (int i=0;i<campos.length;i+=2) {p.add(new JLabel((String)campos[i]));p.add((Component)campos[i+1]);}
        return JOptionPane.showConfirmDialog(this,p,titulo,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION;
    }
    private String texto(JTextField c) {String s=c.getText().trim(); if(s.isEmpty()) throw new IllegalArgumentException("Completa todos los campos."); return s;}
    private String seleccionado(JComboBox<String> c) {String s=(String)c.getSelectedItem(); if(s==null) throw new IllegalArgumentException("No hay opciones disponibles."); return s;}
    private int positivo(JTextField c) {int n=Integer.parseInt(texto(c)); if(n<=0) throw new IllegalArgumentException("La cantidad debe ser positiva."); return n;}
}
