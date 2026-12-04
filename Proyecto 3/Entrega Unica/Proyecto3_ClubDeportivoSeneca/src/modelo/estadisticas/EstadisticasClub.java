package modelo.estadisticas;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import modelo.Club;
import modelo.comun.TipoDisciplina;
import modelo.comun.TipoIngreso;
import modelo.individual.DisciplinaIndividual;
import modelo.individual.InscripcionIndividual;
import modelo.individual.RegistroPartidoIndividual;
import modelo.individual.Reserva;
import modelo.tienda.RegistroIngreso;
import modelo.usuarios.Socio;
import modelo.usuarios.Usuario;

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
		
		
		InscripcionIndividual i = buscarInscripcion(loginSocio, disciplina);
		
		if(i == null) {
			return resultado;
		}
		
		for(RegistroPartidoIndividual reg : i.getHistorial()) {
			if(reg.getFecha().isBefore(desde) || reg.getFecha().isAfter(hasta)) {
				continue;
			}
			
			if(reg.isGano()) {
				resultado.put("Victorias", resultado.get("Victorias") + 1);
			}
			else {
				resultado.put("Derrotas", resultado.get("Derrotas") + 1);
			}
		}		
		return resultado;
	}
	
	public TreeMap<LocalDate, Integer> historialRanking(String loginSocio, TipoDisciplina disciplina, LocalDate desde, LocalDate hasta){
		TreeMap<LocalDate,Integer> resultado = new TreeMap<>();
		
InscripcionIndividual i = buscarInscripcion(loginSocio, disciplina);
		
		if(i == null) {
			return resultado;
		}
		
		for(RegistroPartidoIndividual reg : i.getHistorial()) {
			if(reg.getFecha().isBefore(desde) || reg.getFecha().isAfter(hasta)) {
				continue;
			}
				resultado.put(reg.getFecha(), reg.getPuntajeDespues());
		}				
		return resultado;
	}
	
	public Map<String,Double> ingresosSinImpuestos(LocalDate inicio){
		Map<String,Double> resultado = new LinkedHashMap<>();
		resultado.put("Tienda", 0.0);
        resultado.put("Cafeteria", 0.0);
        resultado.put("Mensualidades", 0.0);
        
        
         LocalDate fin = inicio.plusDays(4);
         
         for(RegistroIngreso r : club.getIngresos()) {
        	 if(r.getFecha().isAfter(fin) || r.getFecha().isBefore(inicio)) {
        		 continue;
        	 }
        	 
             if (r.getTipo() == TipoIngreso.TIENDA) {
                 resultado.put("Tienda", resultado.get("Tienda") + r.getMontoSinImpuestos());
             } else if (r.getTipo() == TipoIngreso.CAFETERIA) {
                 resultado.put("Cafeteria", resultado.get("Cafeteria") + r.getMontoSinImpuestos());
             } else if (r.getTipo() == TipoIngreso.MENSUALIDAD) {
                 resultado.put("Mensualidades", resultado.get("Mensualidades") + r.getMontoSinImpuestos());
             }
        	 
         }
        
        
        return resultado;
	}
	
	public TreeMap<Integer,Integer> reservasPorHora(TipoDisciplina disciplina , LocalDate desde, LocalDate hasta){
		TreeMap<Integer,Integer> resultado = new TreeMap<>();
		
		DisciplinaIndividual d = club.buscarDisciplina(disciplina);
		
		if(d == null) {
			return resultado;
		}
		
		for( Reserva r : d.getReservas()) {
			if(r.getFecha().isBefore(desde) || r.getFecha().isAfter(hasta)) {
				continue;
			}
			
			int hora = r.getHoraInicio().getHour();
			
			if(resultado.containsKey(hora)) {
				resultado.put(hora, resultado.get(hora)+1);
			}
			else {
				resultado.put(hora,1);
			}
		}
		return resultado;
	}
	
	
	private InscripcionIndividual buscarInscripcion(String loginSocio, TipoDisciplina disciplina) {
		
		DisciplinaIndividual d = club.buscarDisciplina(disciplina);
		
		if(d == null) {
			return null;
		}
		
		Usuario u = club.buscarUsuario(loginSocio);
		
			if(!( u instanceof Socio)) {
				return null;
				}
			
		return d.buscarInscripcion((Socio)u);
			
		}
		
		
	
	}
	
	
	
	
	
	

