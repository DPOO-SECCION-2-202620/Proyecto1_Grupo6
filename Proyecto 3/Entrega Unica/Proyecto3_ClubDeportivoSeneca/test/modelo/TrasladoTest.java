package modelo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import modelo.tienda.ArticuloTienda;
import modelo.tienda.ExistenciaArticulo;
import modelo.tienda.Ubicacion;
import modelo.usuarios.Socio;
class TrasladoTest {

    private Club club;
    private Ubicacion tiendaOrigen;
    private Ubicacion tiendaDestino;
    private ArticuloTienda raqueta;

    @BeforeEach
    void setUp() {
        club = new Club();
        tiendaOrigen = new Ubicacion("T-01");
        tiendaDestino = new Ubicacion("T-02");       
        club.agregarUbicacion(tiendaOrigen);
        club.agregarUbicacion(tiendaDestino);
        raqueta = new ArticuloTienda("PRD-100", "Raqueta Wilson", 150000.0, null);      
        club.agregarProducto(raqueta);
        club.agregarExistenciaArticulo(new ExistenciaArticulo(raqueta, tiendaOrigen, 10));
    }
     
    @Test
    void testTrasladoExitoso() {
    
        club.trasladarProducto("T-01", "T-02", "PRD-100", 10);
        
        assertNull(club.buscarExistencia("T-01", "PRD-100"), "El producto deja de venderse en el origen");
        assertEquals(10, club.consultarStock("T-02", "PRD-100"), "El destino recibe todas las unidades");
    }

    @Test
    void testFallaProductoNoExisteEnOrigen() {

        assertThrows(IllegalArgumentException.class, () -> {
            club.trasladarProducto("T-01", "T-02", "PRD-999", 10);
        }, "Debe lanzar excepción si el producto no existe en el origen");
        assertEquals(10, club.consultarStock("T-01", "PRD-100"), "El stock del origen no debe alterarse tras un error");
    }
 
    @Test
    void testFallaProductoYaExisteEnDestino() {
        club.agregarExistenciaArticulo(new ExistenciaArticulo(raqueta, tiendaDestino, 2)); 
        
        assertThrows(IllegalArgumentException.class, () -> {
            club.trasladarProducto("T-01", "T-02", "PRD-100", 5);
        }, "Debe lanzar excepción porque el producto ya existe en el catálogo de destino");
        
        assertEquals(10, club.consultarStock("T-01", "PRD-100"), "El stock de origen queda intacto");
        assertEquals(2, club.consultarStock("T-02", "PRD-100"), "El stock de destino queda intacto");
    }
    
    @Test
    void compraDescuentaStockYRechazaSinUnidades() {
        Socio socio = new Socio("ana", "clave", "Ana", LocalDate.of(2003, 2, 1));
        club.agregarUsuario(socio);

        club.comprar(socio, "PRD-100", 3, false);
        assertEquals(7, club.consultarStock("T-01", "PRD-100"));

        assertThrows(IllegalStateException.class, () -> club.comprar(socio, "PRD-100", 50, false));
        assertEquals(7, club.consultarStock("T-01", "PRD-100"));
    }
    
    
    @Test
    void testTrasladoParcialRechazado() {
        assertThrows(IllegalArgumentException.class, () -> club.trasladarProducto("T-01", "T-02", "PRD-100", 5));
        assertEquals(10, club.consultarStock("T-01", "PRD-100"), "El origen no cambia");
        assertEquals(0, club.consultarStock("T-02", "PRD-100"), "No se crea nada en el destino");
    }
    
    
}