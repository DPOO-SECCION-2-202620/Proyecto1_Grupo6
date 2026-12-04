package modelo;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import modelo.comun.Modalidad;
import modelo.comun.Nivel;
import modelo.comun.TipoDisciplina;
import modelo.comun.TipoInstalacion;
import modelo.entrenamiento.Instalacion;
import modelo.individual.DisciplinaIndividual;
import modelo.individual.Reserva;
import modelo.usuarios.Socio;

class ReservaTest {

	private Club club;
	private Socio juana;
	private DisciplinaIndividual tenis;
	private LocalDate fecha;
	private LocalTime hora;
	
	@BeforeEach

	void setUp() {
		club = new Club();
		
		tenis = new DisciplinaIndividual(TipoDisciplina.TENIS,2);
		
		club.agregarDisciplinaIndividual(tenis);
		
		
		DisciplinaIndividual padel = new DisciplinaIndividual(TipoDisciplina.PADEL,2);
		
		club.agregarDisciplinaIndividual(padel);
		
		
		
		club.agregarInstalacion(new Instalacion("T1", TipoInstalacion.CANCHA_TENIS, 4, false));
		club.agregarInstalacion(new Instalacion("T2", TipoInstalacion.CANCHA_TENIS, 4, false));
		club.agregarInstalacion(new Instalacion("T3", TipoInstalacion.CANCHA_TENIS, 4, false));
		club.agregarInstalacion(new Instalacion("P1", TipoInstalacion.CANCHA_PADEL, 4, false));
		
		
		juana = new Socio("juana", "676767", "Thompson", LocalDate.of(2005, 10, 22));
		club.agregarUsuario(juana);
		
		tenis.inscribirSocio(juana, Nivel.INTERMEDIO);
		
		fecha = LocalDate.of(2026,11, 6);
		hora = LocalTime.of(15, 0);
		
		
	}
	
	

	@Test 
	void reservaCuandoHayCupos() {
		Reserva r = club.reservar(juana,TipoDisciplina.TENIS, "T1",fecha,hora,60,2,Modalidad.SENCILLOS);
		
		assertNotNull(r);
		assertTrue(tenis.getReservas().contains(r));
	}

	
	@Test
	void rechazarCuandoNoHayCupo() {
		club.reservar(juana,TipoDisciplina.TENIS, "T1",fecha,hora,60,2,Modalidad.SENCILLOS);
		club.reservar(juana,TipoDisciplina.TENIS, "T2",fecha,hora,60,2,Modalidad.SENCILLOS);
		
		assertThrows(IllegalStateException.class, () -> club.reservar(juana, TipoDisciplina.TENIS, "T3", fecha, hora, 60, 2, Modalidad.SENCILLOS));
		
	}
	
	
	@Test
	void rechazarPadelConDosJugadores() {
		
		assertThrows(IllegalArgumentException.class, () -> club.reservar(juana, TipoDisciplina.PADEL, "P1", fecha, hora, 60, 2, Modalidad.SENCILLOS));
		
	}
	
	
	@Test
	void rechazarInstalacionInexistente() {
		assertThrows(IllegalArgumentException.class, ()-> club.reservar(juana, TipoDisciplina.TENIS, "NOEXISTE", fecha, hora, 60, 2, Modalidad.SENCILLOS));
	}
}
