package objectworks.modelo.dao.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import objectworks.modelo.Habitacion;
import objectworks.modelo.Hotel;
import objectworks.modelo.Lista;
import objectworks.modelo.dao.HabitacionDAO;
import objectworks.modelo.enums.CategoriaHabitacion;
import objectworks.modelo.exceptions.DAOException;
import objectworks.modelo.util.JPAUtil;

import java.time.LocalDate;
import java.util.List;

public class JPAHabitacionDAO implements HabitacionDAO {

    @Override
    public Integer insertar(Habitacion habitacion) throws DAOException {
        validarHabitacion(habitacion);
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            if (habitacion.getHotel() == null && habitacion.getIdHotel() > 0) {
                Hotel hotel = em.find(Hotel.class, habitacion.getIdHotel());
                if (hotel == null) {
                    throw new DAOException("No existe el hotel indicado");
                }
                habitacion.setHotel(hotel);
            }
            tx.begin();
            em.persist(habitacion);
            tx.commit();
            return habitacion.getId();
        } catch (RuntimeException e) {
            deshacer(tx);
            throw new DAOException("Error al insertar la habitación", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void actualizar(Habitacion habitacion) throws DAOException {
        validarHabitacion(habitacion);
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            if (habitacion.getHotel() == null && habitacion.getIdHotel() > 0) {
                Hotel hotel = em.find(Hotel.class, habitacion.getIdHotel());
                if (hotel != null) {
                    habitacion.setHotel(hotel);
                }
            }
            tx.begin();
            em.merge(habitacion);
            tx.commit();
        } catch (RuntimeException e) {
            deshacer(tx);
            throw new DAOException("Error al actualizar la habitación", e);
        } finally {
            em.close();
        }
    }

    @Override
    public void eliminar(Integer id) throws DAOException {
        validarId(id, "habitación");
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Habitacion habitacion = em.find(Habitacion.class, id);
            if (habitacion != null) {
                em.remove(habitacion);
            }
            tx.commit();
        } catch (RuntimeException e) {
            deshacer(tx);
            throw new DAOException("No se ha podido eliminar la habitación", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Habitacion buscarPorId(Integer id) throws DAOException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Habitacion.class, id);
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar la habitación", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> listarTodos() throws DAOException {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Habitacion> resultado = em.createQuery(
                            "SELECT h FROM Habitacion h ORDER BY h.id", Habitacion.class)
                    .getResultList();
            return new Lista<>(resultado);
        } catch (RuntimeException e) {
            throw new DAOException("No se han podido listar las habitaciones", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> buscarPorHotel(int idHotel) throws DAOException {
        validarId(idHotel, "hotel");
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Habitacion> resultado = em.createQuery(
                            "SELECT h FROM Habitacion h WHERE h.id_hotel = :idHotel ORDER BY h.numero", Habitacion.class)
                    .setParameter("idHotel", idHotel)
                    .getResultList();
            return new Lista<>(resultado);
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar habitaciones por hotel", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> buscarPorCategoria(CategoriaHabitacion categoria) throws DAOException {
        validarCategoria(categoria);
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Habitacion> resultado = em.createQuery(
                            "SELECT h FROM Habitacion h WHERE TYPE(h) = :tipo ORDER BY h.id", Habitacion.class)
                    .setParameter("tipo", categoriaToClass(categoria))
                    .getResultList();
            return new Lista<>(resultado);
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar habitaciones por categoría", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> buscarPorHotelCategoria(int idHotel, CategoriaHabitacion categoria) throws DAOException {
        validarId(idHotel, "hotel");
        validarCategoria(categoria);
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Habitacion> resultado = em.createQuery(
                            "SELECT h FROM Habitacion h WHERE h.id_hotel = :idHotel AND TYPE(h) = :tipo ORDER BY h.id", Habitacion.class)
                    .setParameter("idHotel", idHotel)
                    .setParameter("tipo", categoriaToClass(categoria))
                    .getResultList();
            return new Lista<>(resultado);
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar habitaciones por hotel y categoría", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> buscarPorNumPersonas(int personas) throws DAOException {
        validarPersonas(personas);
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Habitacion> resultado = em.createQuery(
                            "SELECT h FROM Habitacion h WHERE h.capacidad >= :personas ORDER BY h.id", Habitacion.class)
                    .setParameter("personas", personas)
                    .getResultList();
            return new Lista<>(resultado);
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar habitaciones por número de personas", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> buscarPorHotelNumPersonas(int idHotel, int personas) throws DAOException {
        validarId(idHotel, "hotel");
        validarPersonas(personas);
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Habitacion> resultado = em.createQuery(
                            "SELECT h FROM Habitacion h WHERE h.id_hotel = :idHotel AND h.capacidad >= :personas ORDER BY h.numero", Habitacion.class)
                    .setParameter("idHotel", idHotel)
                    .setParameter("personas", personas)
                    .getResultList();
            return new Lista<>(resultado);
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar habitaciones por hotel y personas", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Lista<Habitacion> buscarDisponibles(LocalDate entrada, LocalDate salida) throws DAOException {
        return buscarDisponibles(entrada, salida, null);
    }

    @Override
    public Lista<Habitacion> buscarDisponibles(LocalDate entrada, LocalDate salida, Integer idReservaIgnorada) throws DAOException {
        return consultarDisponibles(null, entrada, salida, idReservaIgnorada);
    }

    @Override
    public Lista<Habitacion> buscarDisponiblesPorHotel(int idHotel, LocalDate entrada, LocalDate salida) throws DAOException {
        return buscarDisponiblesPorHotel(idHotel, entrada, salida, null);
    }

    @Override
    public Lista<Habitacion> buscarDisponiblesPorHotel(int idHotel, LocalDate entrada, LocalDate salida, Integer idReservaIgnorada) throws DAOException {
        validarId(idHotel, "hotel");
        return consultarDisponibles(idHotel, entrada, salida, idReservaIgnorada);
    }

    private Lista<Habitacion> consultarDisponibles(Integer idHotel, LocalDate entrada, LocalDate salida, Integer idReservaIgnorada) throws DAOException {
        if (entrada == null || salida == null || !salida.isAfter(entrada)) {
            throw new DAOException("La salida debe ser posterior a la entrada y ambas fechas son obligatorias");
        }
        if (idReservaIgnorada != null) {
            validarId(idReservaIgnorada, "reserva");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT h FROM Habitacion h WHERE 1=1 ");
            if (idHotel != null) {
                jpql.append("AND h.id_hotel = :idHotel ");
            }
            jpql.append("AND NOT EXISTS (SELECT rh FROM Reserva r JOIN r.habitaciones rh " +
                    "WHERE rh = h AND r.estado <> 'CANCELADA' " +
                    "AND r.fechaEntrada < :salida AND r.fechaSalida > :entrada ");
            if (idReservaIgnorada != null) {
                jpql.append("AND r.id <> :idReservaIgnorada ");
            }
            jpql.append(") ORDER BY h.numero");

            var query = em.createQuery(jpql.toString(), Habitacion.class)
                    .setParameter("salida", salida)
                    .setParameter("entrada", entrada);
            if (idHotel != null) {
                query.setParameter("idHotel", idHotel);
            }
            if (idReservaIgnorada != null) {
                query.setParameter("idReservaIgnorada", idReservaIgnorada);
            }

            return new Lista<>(query.getResultList());
        } catch (RuntimeException e) {
            throw new DAOException("Error al buscar habitaciones disponibles", e);
        } finally {
            em.close();
        }
    }

    private Class<? extends Habitacion> categoriaToClass(CategoriaHabitacion categoria) {
        return switch (categoria) {
            case ESTANDAR -> objectworks.modelo.HabitacionEstandar.class;
            case SUPERIOR -> objectworks.modelo.HabitacionSuperior.class;
            case SUITE -> objectworks.modelo.Suite.class;
        };
    }

    private void validarHabitacion(Habitacion h) throws DAOException {
        if (h == null) throw new DAOException("La habitación es obligatoria");
        validarId(h.getIdHotel(), "hotel");
        validarCategoria(h.getCategoria());
        if (h.getNumero() == null || h.getNumero().isBlank() || h.getNumero().length() > 10
                || h.getPlanta() == null || h.getPlanta().isBlank() || h.getPlanta().length() > 10) {
            throw new DAOException("Número y planta son obligatorios y admiten hasta 10 caracteres");
        }
        if (h.getCapacidad() <= 0 || h.getCapacidad() > 255) {
            throw new DAOException("La capacidad debe estar entre 1 y 255");
        }
        if (!Double.isFinite(h.getPrecioBaseNoche()) || h.getPrecioBaseNoche() < 0
                || h.getPrecioBaseNoche() > 999999.99) {
            throw new DAOException("El precio base debe estar entre 0 y 999999.99");
        }
    }

    private void validarId(Integer id, String entidad) throws DAOException {
        if (id == null || id <= 0) throw new DAOException("El identificador de " + entidad + " debe ser positivo");
    }

    private void validarPersonas(int personas) throws DAOException {
        if (personas <= 0) throw new DAOException("El número de personas debe ser positivo");
    }

    private void validarCategoria(CategoriaHabitacion categoria) throws DAOException {
        if (categoria == null) throw new DAOException("La categoría es obligatoria");
    }

    private void deshacer(EntityTransaction tx) {
        if (tx.isActive()) {
            tx.rollback();
        }
    }
}