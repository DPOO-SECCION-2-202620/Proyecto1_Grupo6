package modelo.tienda;

import java.time.LocalDate;
import java.util.Objects;

import modelo.comun.TipoIngreso;

public class RegistroIngreso {

	
	private final LocalDate fecha;
	private final TipoIngreso tipo;
	private final double montoSinImpuestos;
	
	
	public RegistroIngreso(LocalDate fecha, TipoIngreso tipo, double montoSinImpuestos) {
		this.fecha = Objects.requireNonNull(fecha,"La fecha es obligatoria");
		this.tipo = Objects.requireNonNull(tipo, "El tipo es obligatorio");
		if(montoSinImpuestos < 0) throw new IllegalArgumentException("El monto no puede ser negativo");
		this.montoSinImpuestos = montoSinImpuestos;
	}


	public LocalDate getFecha() {
		return fecha;
	}


	public TipoIngreso getTipo() {
		return tipo;
	}


	public double getMontoSinImpuestos() {
		return montoSinImpuestos;
	}
	
	
	
	
	
	
}
