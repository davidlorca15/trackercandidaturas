package com.example.tracker.data;

import com.example.tracker.model.Empresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;

/**
 * Acceso a la entidad {@link Empresa} mediante Hibernate ({@link EntityManager}).
 * Reutiliza la empresa si ya existe (comparando el nombre sin distinción de
 * mayúsculas) y la crea en caso contrario.
 */
public class EmpresaRepositorio {

    /**
     * Busca una empresa por nombre (sin distinguir mayúsculas ni minúsculas) usando
     * el {@link EntityManager} recibido; si no existe, la crea con sector y web vacíos.
     *
     * @param em            gestor de persistencia activo (permite participar en transacciones externas)
     * @param nombreEmpresa nombre de la empresa a buscar o crear
     * @param fechaRegistro fecha de registro a asignar si se crea una nueva empresa
     * @return instancia de {@link Empresa} existente o recién persistida
     * @throws IllegalArgumentException si el nombre es nulo, está en blanco o supera los 150 caracteres
     */
    public Empresa obtenerOCrear(EntityManager em, String nombreEmpresa, LocalDate fechaRegistro) {
        validar(nombreEmpresa);
        String nombreLimpio = nombreEmpresa.trim();

        TypedQuery<Empresa> query = em.createQuery(
                "SELECT e FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre)",
                Empresa.class
        );
        query.setParameter("nombre", nombreLimpio);

        List<Empresa> encontradas = query.getResultList();
        if (!encontradas.isEmpty()) {
            return encontradas.get(0);
        }

        Empresa nueva = new Empresa();
        nueva.setNombre(nombreLimpio);
        nueva.setSector("");
        nueva.setWeb("");
        nueva.setFechaRegistro(fechaRegistro);
        em.persist(nueva);
        return nueva;
    }

    /**
     * Crea una empresa nueva en una transacción propia. No permite repetir el nombre
     * sin distinción de mayúsculas.
     *
     * @param nombre        nombre de la empresa
     * @param sector        sector de actividad (opcional, máximo 100 caracteres)
     * @param web           sitio web de la empresa (opcional, máximo 255 caracteres)
     * @param fechaRegistro fecha de registro de la empresa
     * @return identificador ({@code id}) generado para la nueva empresa
     * @throws IllegalArgumentException si ya existe una empresa con ese nombre, el nombre no es válido
     *                                  o algún campo opcional excede su longitud máxima
     */
    public long anadir(String nombre, String sector, String web, LocalDate fechaRegistro) {
        validar(nombre);
        validarCamposOpcionales(sector, web);
        String nombreLimpio = nombre.trim();

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Long count = em.createQuery(
                            "SELECT COUNT(e) FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre)",
                            Long.class
                    )
                    .setParameter("nombre", nombreLimpio)
                    .getSingleResult();

            if (count > 0) {
                throw new IllegalArgumentException("Ya existe una empresa con el nombre \"" + nombreLimpio + "\".");
            }

            Empresa empresa = new Empresa();
            empresa.setNombre(nombreLimpio);
            empresa.setSector(sector == null ? "" : sector.trim());
            empresa.setWeb(web == null ? "" : web.trim());
            empresa.setFechaRegistro(fechaRegistro);

            em.persist(empresa);
            tx.commit();
            return empresa.getId();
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
     * Lista las empresas ordenadas por nombre junto con sus ofertas ({@code OFERTA})
     * vinculadas, filtrando opcionalmente por nombre o sector.
     *
     * @param filtro texto de búsqueda parcial para filtrar por nombre o sector; si es
     *               nulo o está en blanco, devuelve todas las empresas
     * @return lista de {@link Empresa} con sus ofertas cargadas
     */
    public List<Empresa> listar(String filtro) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            if (filtro != null && !filtro.isBlank()) {
                String jpql = """
                        SELECT DISTINCT e FROM Empresa e
                        LEFT JOIN FETCH e.ofertas
                        WHERE LOWER(e.nombre) LIKE LOWER(:patron)
                           OR LOWER(e.sector) LIKE LOWER(:patron)
                        ORDER BY e.nombre ASC
                        """;
                return em.createQuery(jpql, Empresa.class)
                        .setParameter("patron", "%" + filtro.trim() + "%")
                        .getResultList();
            } else {
                String jpql = """
                        SELECT DISTINCT e FROM Empresa e
                        LEFT JOIN FETCH e.ofertas
                        ORDER BY e.nombre ASC
                        """;
                return em.createQuery(jpql, Empresa.class).getResultList();
            }
        } finally {
            em.close();
        }
    }

    /**
     * Cuenta el número total de empresas.
     *
     * @return total de empresas registradas
     */
    public long contar() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(e.id) FROM Empresa e", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Valida que el nombre de la empresa no sea nulo, no esté en blanco y no supere
     * los 150 caracteres.
     *
     * @param nombre nombre de la empresa a validar
     * @throws IllegalArgumentException si el nombre no cumple las restricciones
     */
    private static void validar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa no puede estar vacío");
        }
        if (nombre.length() > 150) {
            throw new IllegalArgumentException("El nombre de la empresa supera los 150 caracteres permitidos");
        }
    }

    /**
     * Valida la longitud máxima de los campos opcionales sector y web.
     *
     * @param sector sector de la empresa
     * @param web    sitio web de la empresa
     * @throws IllegalArgumentException si alguno de los campos supera su longitud permitida
     */
    private static void validarCamposOpcionales(String sector, String web) {
        if (sector != null && sector.length() > 100) {
            throw new IllegalArgumentException("El sector supera los 100 caracteres permitidos");
        }
        if (web != null && web.length() > 255) {
            throw new IllegalArgumentException("La web supera los 255 caracteres permitidos");
        }
    }
}