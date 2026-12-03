package modelo.estadisticas;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import modelo.Club;
import modelo.comun.TipoDisciplina;

public class EstadisticasClub {

	private final Club club;
	
	public EstadisticasClub(Club club) {
		if(club == null) throw new IllegalArgumentException("El club es obligatorio");
		this.club = club;
	}
	
	public Map<String,Integer> resultadosJugador(String loginSocio, TipoDisciplina disciplina, LocalDate desde, LocalDate hasta){
		Map<String, Integer> resultado = new LinkedHashMap<>();
		resultado.put("Victorias", 0);
		resultado.put("Derrotas" , 0);
		resultado.put("Empates",0);
		return resultado;
	}
	
	public TreeMap<LocalDate, Integer> historialRanking(String loginSocio, TipoDisciplina disciplina, LocalDate desde, LocalDate hasta){
		TreeMap<LocalDate,Integer> resultado = new TreeMap<>();
		return resultado;
	}
	
	public Map<String,Double> ingresosSinImpuestos(LocalDate inicio){
		Map<String,Double> resultado = new LinkedHashMap<>();
		resultado.put("Tienda", 0.0);
        resultado.put("Cafeteria", 0.0);
        resultado.put("Mensualidades", 0.0);
        return resultado;
	}
	
	public TreeMap<Integer,Integer> reservasPorHora(TipoDisciplina disciplina , LocalDate desde, LocalDate hasta){
		TreeMap<Integer,Integer> resultado = new TreeMap<>();
		return resultado;
	}
	
}
