package objectworks.modelo.tests;

import objectworks.controlador.ConsultasController;
import objectworks.modelo.Lista;
import objectworks.modelo.Reserva;
import objectworks.modelo.dao.DAOFactory;
import objectworks.modelo.dao.ReservaDAO;
import objectworks.modelo.enums.EstadoReserva;
import objectworks.modelo.exceptions.ClienteNoEncontradoException;
import objectworks.modelo.exceptions.HotelNoEncontradoException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PRUEBAS DE JPA (reservas y consultas de la opcion 5)
 *
 * Se conectan a la BD real de la aplicacion (db.properties) con la fabrica JPA.
 * Todas las pruebas SOLO LEEN, asi que no modifican ningun dato.
 * Si MySQL no esta arrancado, las pruebas se marcan como omitidas (no fallan).
 */
class JPAReservaTest {

    private static DAOFactory factory;
    private static ReservaDAO reservaDAO;
    private static ConsultasController consultas;

    @BeforeAll
    static void conectar() {
        factory = DAOFactory.getDAOFactory(DAOFactory.JPA);
        Assumptions.assumeTrue(factory.probarConexion(),
                "MySQL no esta disponible: se omiten las pruebas JPA");
        reservaDAO = factory.getReservaDAO();
        consultas = new ConsultasController(factory);
    }

    @AfterAll
    static void cerrar() {
        if (factory != null) {
            factory.cerrar();
        }
    }

    @Test
    void buscarPorId_inexistenteDevuelveNull() throws Exception {
        assertNull(reservaDAO.buscarPorId(Integer.MAX_VALUE));
    }

    @Test
    void listarPorEstado_soloDevuelveEseEstado() throws Exception {
        for (Reserva r : reservaDAO.listarPorEstado(EstadoReserva.CONFIRMADA).getArrayList()) {
            assertEquals(EstadoReserva.CONFIRMADA, r.getEstado());
        }
    }

    @Test
    void listarTodos_noDuplicaReservas() throws Exception {
        Lista<Reserva> reservas = reservaDAO.listarTodos();

        List<Integer> ids = new ArrayList<>();
        for (Reserva r : reservas.getArrayList()) {
            ids.add(r.getId());
        }
        assertEquals(ids.size(), ids.stream().distinct().count());
    }

    @Test
    void consultarPorHotel_inexistenteLanzaExcepcion() {
        assertThrows(HotelNoEncontradoException.class,
                () -> consultas.buscarReservasPorHotel(Integer.MAX_VALUE));
    }

    @Test
    void consultarPorCliente_inexistenteLanzaExcepcion() {
        assertThrows(ClienteNoEncontradoException.class,
                () -> consultas.buscarReservasPorCliente("00000000X"));
    }
}
