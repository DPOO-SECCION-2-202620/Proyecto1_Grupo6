package consola;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;

import modelo.Club;
import modelo.comun.CategoriaArticulo;
import modelo.comun.Modalidad;
import modelo.comun.Nivel;
import modelo.comun.TipoDisciplina;
import modelo.comun.TipoIngreso;
import modelo.comun.TipoInstalacion;
import modelo.entrenamiento.Instalacion;
import modelo.individual.DisciplinaIndividual;
import modelo.persistencia.PersistenciaClub;
import modelo.tienda.ArticuloTienda;
import modelo.tienda.ExistenciaArticulo;
import modelo.tienda.RegistroIngreso;
import modelo.tienda.Snack;
import modelo.tienda.Ubicacion;
import modelo.torneos.BonoDeDescuento;
import modelo.torneos.Torneo;
import modelo.usuarios.Administrador;
import modelo.usuarios.Empleado;
import modelo.usuarios.Socio;

/**
 * Genera datos de prueba en data/ con varias semanas de actividad
 * (partidos, reservas e ingresos) para que las graficas muestren informacion.
 * Las fechas son fijas (hasta el 3 de diciembre de 2026) para que los datos sean reproducibles.
 * Solo se ejecuta si data/ no tiene usuarios.
 */
public class GenerarDatosIniciales {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 3);

    public static void main(String[] args) throws Exception {
        Path carpeta = Path.of("data");
        Path usuarios = carpeta.resolve("usuarios.txt");
        if (Files.exists(usuarios) && Files.size(usuarios) > 0) {
            System.out.println("data/ ya tiene usuarios. No se sobrescribio nada.");
            return;
        }
        Random azar = new Random(6); 
        Club club = new Club();

       
        Socio socio = new Socio("socio1", "1234", "Socio de prueba", LocalDate.of(2004, 2, 15));
        socio.sumarPuntos(120);
        club.agregarUsuario(socio);
        Socio ana = nuevoSocio(club, "ana", "Ana Gomez", LocalDate.of(2003, 5, 10));
        Socio beto = nuevoSocio(club, "beto", "Beto Ruiz", LocalDate.of(2002, 8, 22));
        Socio carla = nuevoSocio(club, "carla", "Carla Diaz", LocalDate.of(2004, 1, 3));
        Socio diego = nuevoSocio(club, "diego", "Diego Rojas", LocalDate.of(2001, 11, 30));
        Socio elena = nuevoSocio(club, "elena", "Elena Prieto", LocalDate.of(2003, 3, 18));
        club.agregarUsuario(new Empleado("empleado1", "1234", "Empleado de prueba", LocalDate.of(1998, 7, 10)));
        club.agregarUsuario(new Administrador("admin1", "1234", "Admin de prueba", LocalDate.of(1986, 3, 20)));
        socio.recibirBono(new BonoDeDescuento(0.20));

        
        Ubicacion almacen = new Ubicacion("TiendaPrincipal");
        club.agregarUbicacion(almacen);
        club.agregarUbicacion(new Ubicacion("TiendaNorte"));
        ArticuloTienda pelota = new ArticuloTienda("PELOTA-01", "Pelota de tenis", 30000, CategoriaArticulo.PELOTAS);
        club.agregarProducto(pelota);
        club.agregarExistenciaArticulo(new ExistenciaArticulo(pelota, almacen, 10));
        club.agregarProducto(new Snack("SNACK-01", "Galletas Oreo", 3000));

      
        DisciplinaIndividual tenis = new DisciplinaIndividual(TipoDisciplina.TENIS, 2);
        DisciplinaIndividual mesa = new DisciplinaIndividual(TipoDisciplina.TENIS_DE_MESA, 2);
        club.agregarDisciplinaIndividual(tenis);
        club.agregarDisciplinaIndividual(new DisciplinaIndividual(TipoDisciplina.PADEL, 1));
        club.agregarDisciplinaIndividual(mesa);
        club.agregarInstalacion(new Instalacion("TENIS-1", TipoInstalacion.CANCHA_TENIS, 4, false));
        club.agregarInstalacion(new Instalacion("TENIS-2", TipoInstalacion.CANCHA_TENIS, 4, false));
        club.agregarInstalacion(new Instalacion("PADEL-1", TipoInstalacion.CANCHA_PADEL, 4, false));
        club.agregarInstalacion(new Instalacion("MESA-1", TipoInstalacion.MESA_TENIS_MESA, 4, true));
        List<Socio> jugadoresTenis = List.of(socio, ana, beto, carla);
        List<Socio> jugadoresMesa = List.of(socio, diego, elena);
        for (Socio s : jugadoresTenis) tenis.inscribirSocio(s, Nivel.INTERMEDIO);
        for (Socio s : jugadoresMesa) mesa.inscribirSocio(s, Nivel.INTERMEDIO);

       
        for (LocalDate semana = LocalDate.of(2026, 10, 5); !semana.isAfter(HOY); semana = semana.plusWeeks(1)) {
            for (int k = 0; k < 3; k++) jugarPartido(club, azar, TipoDisciplina.TENIS, jugadoresTenis, semana.plusDays(k * 2));
            for (int k = 0; k < 2; k++) jugarPartido(club, azar, TipoDisciplina.TENIS_DE_MESA, jugadoresMesa, semana.plusDays(1 + k * 2));
        }

       
        int[] horasTenis = {7, 8, 10, 16, 17, 18, 19};
        int[] horasMesa = {12, 15, 18, 20};
        for (LocalDate dia = HOY.minusDays(27); !dia.isAfter(HOY); dia = dia.plusDays(1)) {
            int reservasTenis = 1 + azar.nextInt(3);
            for (int k = 0; k < reservasTenis; k++) {
                int hora = horasTenis[k * 2 + azar.nextInt(2)]; // cada reserva del dia en una franja distinta
                Socio s = jugadoresTenis.get(azar.nextInt(jugadoresTenis.size()));
                club.reservar(s, TipoDisciplina.TENIS, "TENIS-" + (1 + k % 2), dia, LocalTime.of(hora, 0), 60, 2, Modalidad.SENCILLOS);
            }
            if (azar.nextBoolean()) {
                int hora = horasMesa[azar.nextInt(horasMesa.length)];
                Socio s = jugadoresMesa.get(azar.nextInt(jugadoresMesa.size()));
                club.reservar(s, TipoDisciplina.TENIS_DE_MESA, "MESA-1", dia, LocalTime.of(hora, 0), 60, 2, Modalidad.SENCILLOS);
            }
        }

        
        for (LocalDate dia = HOY.minusDays(29); !dia.isAfter(HOY); dia = dia.plusDays(1)) {
            int ventasTienda = azar.nextInt(4);
            for (int k = 0; k < ventasTienda; k++) {
                club.agregarIngreso(new RegistroIngreso(dia, TipoIngreso.TIENDA, 30000.0 * (1 + azar.nextInt(3))));
            }
            int ventasCafeteria = 2 + azar.nextInt(6);
            for (int k = 0; k < ventasCafeteria; k++) {
                club.agregarIngreso(new RegistroIngreso(dia, TipoIngreso.CAFETERIA, 3000.0 * (1 + azar.nextInt(4))));
            }
        }
      
        List<Socio> socios = List.of(socio, ana, beto, carla, diego, elena);
        for (LocalDate mes = LocalDate.of(2026, 11, 1); !mes.isAfter(HOY); mes = mes.plusMonths(1)) {
            for (int k = 0; k < socios.size(); k++) {
                LocalDate pago = mes.plusDays(k % 3);
                if (!pago.isAfter(HOY)) club.registrarMensualidad(socios.get(k).getLogin(), pago);
            }
        }

     
        Torneo torneo = new Torneo("TOR-01", "Torneo recreativo de tenis", Torneo.Tipo.RECREATIVO,
                Torneo.Modalidad.INDIVIDUAL, 10, 0);
        torneo.programar(LocalDate.of(2026, 12, 12), LocalTime.of(14, 0), LocalTime.of(16, 0));
        club.agregarTorneo(torneo);

        new PersistenciaClub(carpeta).guardar(club);
        System.out.println("Datos iniciales generados en " + carpeta.toAbsolutePath());
        System.out.println("Usuarios: socio1, ana, beto, carla, diego, elena, empleado1, admin1 (clave 1234)");
    }

    private static Socio nuevoSocio(Club club, String login, String nombre, LocalDate nacimiento) {
        Socio s = new Socio(login, "1234", nombre, nacimiento);
        club.agregarUsuario(s);
        return s;
    }

    
    private static void jugarPartido(Club club, Random azar, TipoDisciplina tipo, List<Socio> jugadores, LocalDate fecha) {
        int a = azar.nextInt(jugadores.size());
        int b = (a + 1 + azar.nextInt(jugadores.size() - 1)) % jugadores.size();
        boolean ganaPrimero = azar.nextBoolean();
        int setsPerdedor = azar.nextInt(2);
        club.registrarPartidoPractica(tipo, fecha,
                jugadores.get(a).getLogin(), ganaPrimero ? 2 : setsPerdedor,
                jugadores.get(b).getLogin(), ganaPrimero ? setsPerdedor : 2);
    }
}