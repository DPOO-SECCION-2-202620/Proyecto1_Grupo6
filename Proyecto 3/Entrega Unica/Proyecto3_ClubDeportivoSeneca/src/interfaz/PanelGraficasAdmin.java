package interfaz;

import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import modelo.Club;
import modelo.comun.TipoDisciplina;
import modelo.estadisticas.EstadisticasClub;
import modelo.usuarios.*;

public class PanelGraficasAdmin extends JPanel {
    private final Club club;
    private final EstadisticasClub estadisticas;
    private final JComboBox<String> jugador = new JComboBox<>();
    private final JComboBox<TipoDisciplina> disciplina = new JComboBox<>(TipoDisciplina.values());
    private final JTextField desde = new JTextField(LocalDate.now().minusMonths(12).toString(),10);
    private final JTextField hasta = new JTextField(LocalDate.now().toString(),10);
    private final JTextField inicioIngresos = new JTextField(LocalDate.now().minusDays(4).toString(),10);
    private final JTabbedPane tabs = new JTabbedPane();
    private final Grafica pastel = new Grafica("Resultados del jugador", "pastel");
    private final Grafica ranking = new Grafica("Evolución del ranking", "linea");
    private final Grafica ingresos = new Grafica("Ingresos netos en cinco días (COP)", "barras");
    private final Grafica reservas = new Grafica("Reservas por hora de inicio", "barras");

    public PanelGraficasAdmin(Club club) {
        this.club = club;
        estadisticas = new EstadisticasClub(club);
        setLayout(new BorderLayout());
        JPanel filtros = new JPanel(new GridLayout(2,1));
        JPanel fila = new JPanel();
        fila.add(new JLabel("Jugador:")); fila.add(jugador);
        fila.add(new JLabel("Disciplina:")); fila.add(disciplina);
        fila.add(new JLabel("Desde:")); fila.add(desde);
        fila.add(new JLabel("Hasta:")); fila.add(hasta);
        filtros.add(fila);
        JPanel fila2 = new JPanel(); fila2.add(new JLabel("Inicio ingresos (5 días):")); fila2.add(inicioIngresos);
        JButton aplicar = new JButton("Aplicar filtros"); aplicar.addActionListener(e -> actualizar()); fila2.add(aplicar); filtros.add(fila2);
        add(filtros,BorderLayout.NORTH);
        tabs.addTab("Resultados",pastel); tabs.addTab("Ranking",ranking); tabs.addTab("Ingresos",ingresos); tabs.addTab("Reservas",reservas);
        add(tabs,BorderLayout.CENTER);
    }
    public void actualizar() {
        try {
            String anterior = (String) jugador.getSelectedItem();
            jugador.removeAllItems();
            for (Usuario u : club.getUsuarios()) if (u instanceof Socio) jugador.addItem(u.getLogin());
            if (anterior != null) jugador.setSelectedItem(anterior);
            String login = (String) jugador.getSelectedItem();
            TipoDisciplina tipo = (TipoDisciplina) disciplina.getSelectedItem();
            LocalDate d = LocalDate.parse(desde.getText().trim()), h = LocalDate.parse(hasta.getText().trim()), i = LocalDate.parse(inicioIngresos.getText().trim());
            if (d.isAfter(h)) throw new IllegalArgumentException("Desde no puede ser posterior a Hasta.");
            pastel.datos(login == null ? Map.of() : estadisticas.resultadosJugador(login,tipo,d,h));
            ranking.datos(login == null ? Map.of() : estadisticas.historialRanking(login,tipo,d,h));
            ingresos.datos(estadisticas.ingresosSinImpuestos(i));
            reservas.datos(estadisticas.reservasPorHora(tipo,d,h));
        } catch (RuntimeException ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Filtros inválidos",JOptionPane.ERROR_MESSAGE); }
    }

    private static class Grafica extends JPanel {
        private final String titulo, tipo;
        private final Map<String,Double> valores = new LinkedHashMap<>();
        private final Color[] colores = {new Color(46,139,87),new Color(195,70,70),new Color(219,164,44)};
        Grafica(String titulo,String tipo) {this.titulo=titulo;this.tipo=tipo;setBackground(Color.WHITE);}
        void datos(Map<?,? extends Number> datos) {
            valores.clear(); datos.forEach((k,v)->valores.put(k.toString(),v.doubleValue())); repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D p=(Graphics2D)g.create();
            try {
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                p.setColor(Color.DARK_GRAY); p.setFont(getFont().deriveFont(Font.BOLD,18f)); p.drawString(titulo,25,30);
                p.setFont(getFont().deriveFont(12f));
                double total=valores.values().stream().mapToDouble(Double::doubleValue).sum();
                if(valores.isEmpty() || (total==0 && tipo.equals("pastel"))) {p.drawString("Sin datos para los filtros seleccionados.",25,65);return;}
                if(tipo.equals("pastel")) dibujarPastel(p,total); else dibujarEjes(p);
            } finally {p.dispose();}
        }
        private void dibujarPastel(Graphics2D p,double total) {
            int tam=Math.max(20,Math.min(getHeight()-100,getWidth()/2-40));
            int x=35,y=60,angulo=0,j=0;
            for(var e:valores.entrySet()) {
                int fin=(int)Math.round(angulo+360*e.getValue()/total);
                if(j==valores.size()-1) fin=360;
                p.setColor(colores[j%colores.length]); p.fillArc(x,y,tam,tam,angulo,fin-angulo);
                int lx=x+tam+30,ly=y+25+j*35; p.fillRect(lx,ly-12,15,15); p.setColor(Color.DARK_GRAY);
                p.drawString(e.getKey()+": "+formato(e.getValue())+String.format(" (%.1f%%)",100*e.getValue()/total),lx+23,ly);
                angulo=fin;j++;
            }
        }
        private void dibujarEjes(Graphics2D p) {
            int izq=95, der=getWidth()-30, arriba=65, abajo=getHeight()-90;
            if(der<=izq || abajo<=arriba)return;
            double max=Math.max(1,valores.values().stream().mapToDouble(Double::doubleValue).max().orElse(1));
            for(int j=0;j<=4;j++) {int y=abajo-(abajo-arriba)*j/4;p.setColor(new Color(225,225,225));p.drawLine(izq,y,der,y);p.setColor(Color.DARK_GRAY);p.drawString(formato(max*j/4),5,y+4);}
            p.drawLine(izq,arriba,izq,abajo);p.drawLine(izq,abajo,der,abajo);
            int n=valores.size(), j=0, anteriorX=0,anteriorY=0; double paso=(der-izq)/(double)n;
            LocalDate primera=null,ultima=null;
            if(tipo.equals("linea")){primera=LocalDate.parse(valores.keySet().iterator().next());for(String k:valores.keySet())ultima=LocalDate.parse(k);}
            int salto=Math.max(1,(int)Math.ceil(n/8.0));
            for(var e:valores.entrySet()) {
                int x=(int)(izq+paso*(j+.5));
                if(tipo.equals("linea") && n>1) {long dias=java.time.temporal.ChronoUnit.DAYS.between(primera,ultima); x=izq+(int)((der-izq)*java.time.temporal.ChronoUnit.DAYS.between(primera,LocalDate.parse(e.getKey()))/(double)Math.max(1,dias));}
                int y=abajo-(int)((abajo-arriba)*e.getValue()/max);p.setColor(new Color(49,110,170));
                if(tipo.equals("linea")){p.setStroke(new BasicStroke(2f));if(j>0)p.drawLine(anteriorX,anteriorY,x,y);p.fillOval(x-4,y-4,8,8);}else{int ancho=Math.max(1,(int)(paso*.65));p.fillRect(x-ancho/2,y,ancho,abajo-y);}
                p.setColor(Color.DARK_GRAY); if(n<=12)p.drawString(formato(e.getValue()),x-12,y-7);
                if(j%salto==0 || j==n-1){Graphics2D etiqueta=(Graphics2D)p.create();etiqueta.translate(x,abajo+12);etiqueta.rotate(Math.PI/4);etiqueta.drawString(e.getKey(),0,0);etiqueta.dispose();}
                anteriorX=x;anteriorY=y;j++;
            }
        }
        private String formato(double v){return String.format(java.util.Locale.US,"%,.2f",v).replaceAll("\\.00$","");}
    }
}
