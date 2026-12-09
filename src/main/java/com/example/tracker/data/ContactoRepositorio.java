package com.example.tracker.data;

import com.example.tracker.model.Contacto;
import com.example.tracker.model.Empresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la entidad {@link Contacto} mediante Hibernate ({@link EntityManager})
 * y consultas HQL para operaciones CRUD completas.
 */
public class ContactoRepositorio {

    /**
     * Crea y persiste un nuevo contacto profesional asociado a una empresa.
     *
     * @param nombre         nombre completo del contacto
     * @param email          correo electrónico
     * @param telefono       teléfono de contacto (opcional)
     * @param idEmpresa      identificador de la empresa actual
     * @param puesto         puesto que ocupa en dicha empresa
     * @param fechaContacto  fecha del último contacto
     * @param notas          notas personales sobre el contacto
     * @return identificador ({@code id}) generado para el contacto
     */
    public long crear(String nombre, String email, String telefono, long idEmpresa,
                      String puesto, LocalDate fechaContacto, String notas) {
        validar(nombre, idEmpresa);

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Empresa empresa = em.find(Empresa.class, idEmpresa);
            if (empresa == null) {
                throw new IllegalArgumentException("No existe la empresa con ID " + idEmpresa);
            }

            Contacto contacto = new Contacto();
            contacto.setNombre(nombre.trim());
            contacto.setEmail(email == null ? "" : email.trim());
            contacto.setTelefono(telefono == null ? "" : telefono.trim());
            contacto.setEmpresaActual(empresa);
            contacto.setPuesto(puesto == null ? "" : puesto.trim());
            contacto.setFechaContacto(fechaContacto != null ? fechaContacto : LocalDate.now());
            contacto.setNotas(notas == null ? "" : notas.trim());

            em.persist(contacto);
            tx.commit();
            return contacto.getId();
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
     * Lista todos los contactos cargando su empresa actual, filtrando opcionalmente
     * por nombre, puesto o nombre de empresa.
     *
     * @param filtro texto de búsqueda parcial (opcional)
     * @return lista de {@link Contacto} ordenada por nombre
     */
    public List<Contacto> listar(String filtro) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            if (filtro != null && !filtro.isBlank()) {
                String hql = """
                        SELECT c FROM Contacto c
                        JOIN FETCH c.empresaActual e
                        WHERE LOWER(c.nombre) LIKE LOWER(:patron)
                           OR LOWER(c.puesto) LIKE LOWER(:patron)
                           OR LOWER(e.nombre) LIKE LOWER(:patron)
                        ORDER BY c.nombre ASC, c.id DESC
                        """;
                return em.createQuery(hql, Contacto.class)
                        .setParameter("patron", "%" + filtro.trim() + "%")
                        .getResultList();
            }

            String hql = """
                    SELECT c FROM Contacto c
                    JOIN FETCH c.empresaActual e
                    ORDER BY c.nombre ASC, c.id DESC
                    """;
            return em.createQuery(hql, Contacto.class).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Lista los contactos asociados a una empresa concreta.
     *
     * @param idEmpresa identificador de la empresa
     * @return lista de {@link Contacto} de esa empresa
     */
    public List<Contacto> listarPorEmpresa(long idEmpresa) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("""
                    SELECT c FROM Contacto c
                    JOIN FETCH c.empresaActual e
                    WHERE e.id = :idEmpresa
                    ORDER BY c.fechaContacto DESC, c.nombre ASC
                    """, Contacto.class)
                    .setParameter("idEmpresa", idEmpresa)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Busca un contacto por su identificador.
     *
     * @param id identificador del contacto
     * @return {@link Optional} con el contacto si existe
     */
    public Optional<Contacto> buscarPorId(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Contacto> res = em.createQuery("""
                    SELECT c FROM Contacto c
                    JOIN FETCH c.empresaActual
                    WHERE c.id = :id
                    """, Contacto.class)
                    .setParameter("id", id)
                    .getResultList();
            return res.isEmpty() ? Optional.empty() : Optional.of(res.get(0));
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza los datos de un contacto existente.
     *
     * @param id            identificador del contacto a modificar
     * @param nombre        nuevo nombre completo
     * @param email         nuevo correo electrónico
     * @param telefono      nuevo teléfono
     * @param idEmpresa     nuevo ID de empresa actual
     * @param puesto        nuevo puesto
     * @param fechaContacto nueva fecha de último contacto
     * @param notas         nuevas notas personales
     * @return {@code true} si se actualizó, {@code false} si no existía el ID
     */
    public boolean actualizar(long id, String nombre, String email, String telefono,
                              long idEmpresa, String puesto, LocalDate fechaContacto, String notas) {
        validar(nombre, idEmpresa);

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Contacto contacto = em.find(Contacto.class, id);
            if (contacto == null) {
                tx.rollback();
                return false;
            }

            Empresa empresa = em.find(Empresa.class, idEmpresa);
            if (empresa == null) {
                throw new IllegalArgumentException("No existe la empresa con ID " + idEmpresa);
            }

            contacto.setNombre(nombre.trim());
            contacto.setEmail(email == null ? "" : email.trim());
            contacto.setTelefono(telefono == null ? "" : telefono.trim());
            contacto.setEmpresaActual(empresa);
            contacto.setPuesto(puesto == null ? "" : puesto.trim());
            contacto.setFechaContacto(fechaContacto);
            contacto.setNotas(notas == null ? "" : notas.trim());

            em.merge(contacto);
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
     * Elimina un contacto por su identificador.
     *
     * @param id identificador del contacto
     * @return {@code true} si se eliminó, {@code false} si no existía
     */
    public boolean borrar(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Contacto contacto = em.find(Contacto.class, id);
            if (contacto == null) {
                tx.rollback();
                return false;
            }

            em.remove(contacto);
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

    private static void validar(String nombre, long idEmpresa) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del contacto no puede estar vacío");
        }
        if (nombre.length() > 150) {
            throw new IllegalArgumentException("El nombre del contacto supera los 150 caracteres permitidos");
        }
        if (idEmpresa <= 0) {
            throw new IllegalArgumentException("Debes seleccionar una empresa válida");
        }
    }
}