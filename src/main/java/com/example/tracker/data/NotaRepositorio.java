package com.example.tracker.data;

import com.example.tracker.model.Nota;
import com.example.tracker.model.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la entidad {@link Nota} mediante Hibernate ({@link EntityManager})
 * y consultas HQL para operaciones CRUD completas sobre notas de ofertas.
 */
public class NotaRepositorio {

    /**
     * Crea y persiste una nueva nota asociada a una oferta.
     *
     * @param idOferta  identificador de la oferta
     * @param contenido texto de la nota
     * @param fecha     fecha de creación de la nota
     * @return identificador ({@code id}) generado para la nota
     */
    public long crear(long idOferta, String contenido, LocalDate fecha) {
        validar(idOferta, contenido);

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Oferta oferta = em.find(Oferta.class, idOferta);
            if (oferta == null) {
                throw new IllegalArgumentException("No existe la oferta con ID " + idOferta);
            }

            Nota nota = new Nota();
            nota.setOferta(oferta);
            nota.setContenido(contenido.trim());
            nota.setFecha(fecha != null ? fecha : LocalDate.now());

            em.persist(nota);
            tx.commit();
            return nota.getId();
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
     * Lista todas las notas de una oferta ordenadas por fecha descendente.
     *
     * @param idOferta identificador de la oferta
     * @return lista de {@link Nota} asociadas a la oferta
     */
    public List<Nota> listarPorOferta(long idOferta) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("""
                    SELECT n FROM Nota n
                    JOIN FETCH n.oferta o
                    WHERE o.id = :idOferta
                    ORDER BY n.fecha DESC, n.id DESC
                    """, Nota.class)
                    .setParameter("idOferta", idOferta)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Busca una nota por su identificador.
     *
     * @param id identificador de la nota
     * @return {@link Optional} con la nota si existe
     */
    public Optional<Nota> buscarPorId(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Nota> res = em.createQuery("""
                    SELECT n FROM Nota n
                    JOIN FETCH n.oferta
                    WHERE n.id = :id
                    """, Nota.class)
                    .setParameter("id", id)
                    .getResultList();
            return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza el contenido y la fecha de una nota existente.
     *
     * @param id        identificador de la nota
     * @param contenido nuevo texto de la nota
     * @param fecha     nueva fecha de la nota
     * @return {@code true} si se actualizó, {@code false} si no existía el ID
     */
    public boolean actualizar(long id, String contenido, LocalDate fecha) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido de la nota no puede estar vacío");
        }

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Nota nota = em.find(Nota.class, id);
            if (nota == null) {
                tx.rollback();
                return false;
            }

            nota.setContenido(contenido.trim());
            if (fecha != null) {
                nota.setFecha(fecha);
            }

            em.merge(nota);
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
     * Elimina una nota por su identificador.
     *
     * @param id identificador de la nota
     * @return {@code true} si se eliminó, {@code false} si no existía
     */
    public boolean borrar(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Nota nota = em.find(Nota.class, id);
            if (nota == null) {
                tx.rollback();
                return false;
            }

            em.remove(nota);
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

    private static void validar(long idOferta, String contenido) {
        if (idOferta <= 0) {
            throw new IllegalArgumentException("Debes seleccionar una oferta válida");
        }
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido de la nota no puede estar vacío");
        }
    }
}