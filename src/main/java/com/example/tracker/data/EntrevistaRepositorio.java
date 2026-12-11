package com.example.tracker.data;

import com.example.tracker.model.Entrevista;
import com.example.tracker.model.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;

/**
 * Acceso a la entidad {@link Entrevista} mediante Hibernate.
 * Reutiliza el pool de conexiones de {@link HibernateUtil} en lugar de abrir
 * una conexión JDBC nueva en cada operación.
 */
public class EntrevistaRepositorio {

    /**
     * Lista todas las entrevistas con su oferta y empresa cargadas.
     *
     * @return entrevistas ordenadas por fecha descendente
     */
    public List<Entrevista> listar() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("""
                    SELECT e FROM Entrevista e
                    JOIN FETCH e.oferta o
                    JOIN FETCH o.empresa
                    ORDER BY e.fecha DESC, e.id DESC
                    """, Entrevista.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Agenda una entrevista asociada a una candidatura existente.
     *
     * @param idOferta identificador de la oferta
     * @param fecha    fecha de la entrevista
     * @param tipo     fase o tipo de entrevista
     * @param notas    notas opcionales
     * @param resultado resultado de la entrevista
     * @return identificador generado para la entrevista
     */
    public long anadir(long idOferta, LocalDate fecha, String tipo,
                       String notas, String resultado) {
        validar(idOferta, fecha, tipo, resultado);

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Oferta oferta = em.find(Oferta.class, idOferta);
            if (oferta == null) {
                throw new IllegalArgumentException("No existe la candidatura con ID " + idOferta);
            }

            Entrevista entrevista = new Entrevista();
            entrevista.setOferta(oferta);
            entrevista.setFecha(fecha);
            entrevista.setTipo(tipo.trim());
            entrevista.setNotas(notas == null ? "" : notas.trim());
            entrevista.setResultado(resultado.trim());

            em.persist(entrevista);
            tx.commit();
            return entrevista.getId();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Elimina una entrevista por su identificador.
     *
     * @param id identificador de la entrevista
     * @return {@code true} si se eliminó, {@code false} si no existía
     */
    public boolean borrar(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Entrevista entrevista = em.find(Entrevista.class, id);
            if (entrevista == null) {
                tx.rollback();
                return false;
            }

            em.remove(entrevista);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Cuenta el número total de entrevistas.
     *
     * @return total de entrevistas registradas
     */
    public long contar() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(e.id) FROM Entrevista e", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    private static void validar(long idOferta, LocalDate fecha, String tipo, String resultado) {
        if (idOferta <= 0) {
            throw new IllegalArgumentException("Selecciona una candidatura válida");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la entrevista es obligatoria");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo de entrevista no puede estar vacío");
        }
        if (tipo.length() > 50) {
            throw new IllegalArgumentException("El tipo supera los 50 caracteres permitidos");
        }
        if (resultado == null || resultado.isBlank()) {
            throw new IllegalArgumentException("El resultado no puede estar vacío");
        }
        if (resultado.length() > 30) {
            throw new IllegalArgumentException("El resultado supera los 30 caracteres permitidos");
        }
    }
}
