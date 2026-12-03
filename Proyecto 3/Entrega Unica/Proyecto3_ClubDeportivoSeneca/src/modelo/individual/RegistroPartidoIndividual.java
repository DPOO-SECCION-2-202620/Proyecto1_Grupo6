package modelo.individual;

import java.time.LocalDate;
import java.util.Objects;

public class RegistroPartidoIndividual {

	private final LocalDate fecha;
	
	private final boolean gano;
	
	private final int puntajeDespues;

	public RegistroPartidoIndividual(LocalDate fecha, boolean gano, int puntajeDespues) {
		this.fecha = Objects.requireNonNull(fecha, "La fecha es obligatoria");
		if(puntajeDespues < 0) throw new IllegalArgumentException("El ranking no puede ser negativo");
		this.gano = gano;
		this.puntajeDespues = puntajeDespues;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public boolean isGano() {
		return gano;
	}

	public int getPuntajeDespues() {
		return puntajeDespues;
	}

}
