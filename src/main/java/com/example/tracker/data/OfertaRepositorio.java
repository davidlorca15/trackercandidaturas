package com.example.tracker.data;

import com.example.tracker.model.Empresa;
import com.example.tracker.model.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Acceso a la entidad {@link Oferta} mediante Hibernate ({@link EntityManager})
 * y consultas HQL para operaciones CRUD, filtros y estadísticas.
 */
public class OfertaRepositorio {

    private final EmpresaRepositorio empresaRepositorio = new EmpresaRepositorio();

    /**
     * Inserta una oferta utilizando un {@link EntityManager} ya abierto (útil para
     * operaciones por lotes o transacciones compartidas como la importación CSV).
     *
     * @param em               gestor de persistencia activo
     * @param empresa          entidad {@link Empresa} asociada
     * @param titulo           título del puesto
     * @param estado           estado de la candidatura
     * @param fechaPostulacion fecha de postulación
     * @param enlace           URL de la oferta
     * @return entidad {@link Oferta} persistida con su ID asignado
     */
    public Oferta insertar(EntityManager em, Empresa empresa, String titulo, String estado,
                           LocalDate fechaPostulacion, String enlace) {
        validarCamposBase(titulo, estado, fechaPostulacion);

        Oferta oferta = new Oferta();
        oferta.setTitulo(titulo.trim());
        oferta.setEmpresa(empresa);
        oferta.setEstado(estado.trim());
        oferta.setFechaPostulacion(fechaPostulacion);
        oferta.setEnlace(enlace == null ? "" : enlace.trim());
        oferta.setDescripcion("");
        oferta.setSalario(BigDecimal.ZERO);

        em.persist(oferta);
        return oferta;
    }

    /**
     * Crea y persiste una nueva oferta en una transacción propia, buscando o creando
     * la empresa indicada por nombre.
     *
     * @param titulo           título del puesto
     * @param nombreEmpresa    nombre de la empresa
     * @param estado           estado de la candidatura
     * @param fechaPostulacion fecha de postulación
     * @param enlace           URL de la oferta
     * @return identificador ({@code id}) generado para la oferta
     */
    public long anadir(String titulo, String nombreEmpresa, String estado,
                       LocalDate fechaPostulacion, String enlace) {
        validarCamposBase(titulo, estado, fechaPostulacion);

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Empresa empresa = empresaRepositorio.obtenerOCrear(em, nombreEmpresa, fechaPostulacion);
            Oferta oferta = insertar(em, empresa, titulo, estado, fechaPostulacion, enlace);
            tx.commit();
            return oferta.getId();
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
     * Lista ofertas filtrando opcionalmente por estado y/o nombre de empresa.
     *
     * @param estado  estado a filtrar (opcional)
     * @param empresa texto de búsqueda para el nombre de empresa (opcional)
     * @return lista de {@link Oferta} ordenada por fecha descendente
     */
    public List<Oferta> listar(String estado, String empresa) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            StringBuilder hql = new StringBuilder("""
                    SELECT DISTINCT o FROM Oferta o
                    JOIN FETCH o.empresa e
                    WHERE 1=1
                    """);

            boolean tieneEstado = estado != null && !estado.isBlank();
            boolean tieneEmpresa = empresa != null && !empresa.isBlank();

            if (tieneEstado) {
                hql.append(" AND LOWER(o.estado) = LOWER(:estado)");
            }
            if (tieneEmpresa) {
                hql.append(" AND LOWER(e.nombre) LIKE LOWER(:empresa)");
            }
            hql.append(" ORDER BY o.fechaPostulacion DESC, o.id DESC");

            TypedQuery<Oferta> query = em.createQuery(hql.toString(), Oferta.class);
            if (tieneEstado) {
                query.setParameter("estado", estado.trim());
            }
            if (tieneEmpresa) {
                query.setParameter("empresa", "%" + empresa.trim() + "%");
            }

            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Busca una oferta por su identificador cargando empresa, entrevistas y notas.
     *
     * @param id identificador de la oferta
     * @return {@link Optional} con la oferta si existe
     */
    public Optional<Oferta> buscarPorId(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Oferta> resultados = em.createQuery("""
                    SELECT o FROM Oferta o
                    JOIN FETCH o.empresa
                    LEFT JOIN FETCH o.entrevistas
                    LEFT JOIN FETCH o.notas
                    WHERE o.id = :id
                    """, Oferta.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza el estado de una oferta existente.
     *
     * @param id          identificador de la oferta
     * @param nuevoEstado nuevo estado de la candidatura
     * @return {@code true} si se actualizó, {@code false} si no existe el ID
     */
    public boolean actualizarEstado(long id, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }

        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Oferta oferta = em.find(Oferta.class, id);
            if (oferta == null) {
                tx.rollback();
                return false;
            }
            oferta.setEstado(nuevoEstado.trim());
            em.merge(oferta);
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
     * Elimina una oferta por su identificador.
     *
     * @param id identificador de la oferta
     * @return {@code true} si existía y se eliminó, {@code false} en caso contrario
     */
    public boolean borrar(long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Oferta oferta = em.find(Oferta.class, id);
            if (oferta == null) {
                tx.rollback();
                return false;
            }
            em.remove(oferta);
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
     * Estadística HQL: número de ofertas por empresa.
     *
     * @return mapa ordenado con nombre de empresa y cantidad de ofertas
     */
    public Map<String, Long> contarOfertasPorEmpresa() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createQuery("""
                    SELECT e.nombre, COUNT(o.id)
                    FROM Oferta o
                    JOIN o.empresa e
                    GROUP BY e.id, e.nombre
                    ORDER BY COUNT(o.id) DESC, e.nombre ASC
                    """, Object[].class)
                    .getResultList();

            Map<String, Long> resultado = new LinkedHashMap<>();
            for (Object[] fila : filas) {
                resultado.put((String) fila[0], ((Number) fila[1]).longValue());
            }
            return resultado;
        } finally {
            em.close();
        }
    }

    /**
     * Estadística HQL: conteo de ofertas por estado.
     *
     * @return mapa con cada estado y su número de ofertas
     */
    public Map<String, Long> contarOfertasPorEstado() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createQuery("""
                    SELECT o.estado, COUNT(o.id)
                    FROM Oferta o
                    GROUP BY o.estado
                    ORDER BY o.estado ASC
                    """, Object[].class)
                    .getResultList();

            Map<String, Long> resultado = new LinkedHashMap<>();
            for (Object[] fila : filas) {
                resultado.put((String) fila[0], ((Number) fila[1]).longValue());
            }
            return resultado;
        } finally {
            em.close();
        }
    }

    /**
     * Resumen agregado de candidaturas: total y aceptadas.
     *
     * @param total     total de candidaturas
     * @param aceptadas candidaturas en estado aceptado
     */
    public record ResumenOfertas(long total, long aceptadas) {

        /**
         * @return porcentaje de éxito entre 0.0 y 100.0
         */
        public double porcentajeExito() {
            return total == 0 ? 0.0 : (aceptadas * 100.0) / total;
        }
    }

    /**
     * Obtiene el total de candidaturas y las aceptadas en una sola consulta.
     *
     * @return resumen de candidaturas
     */
    public ResumenOfertas obtenerResumen() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            Object[] fila = em.createQuery("""
                    SELECT COUNT(o.id),
                           SUM(CASE WHEN LOWER(o.estado) = 'aceptado' THEN 1 ELSE 0 END)
                    FROM Oferta o
                    """, Object[].class)
                    .getSingleResult();

            long total = ((Number) fila[0]).longValue();
            long aceptadas = fila[1] == null ? 0L : ((Number) fila[1]).longValue();
            return new ResumenOfertas(total, aceptadas);
        } finally {
            em.close();
        }
    }

    /**
     * Calcula el porcentaje de éxito (aceptadas / totales * 100).
     *
     * @return porcentaje entre 0.0 y 100.0
     */
    public double calcularPorcentajeExito() {
        return obtenerResumen().porcentajeExito();
    }

    /**
     * Estadística HQL: ofertas agrupadas por año y mes de postulación (formato {@code YYYY-MM}).
     *
     * @return mapa ordenado cronológicamente con clave {@code YYYY-MM} y cantidad de ofertas
     */
    public Map<String, Long> contarOfertasPorMes() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            List<Object[]> filas = em.createQuery("""
                    SELECT EXTRACT(YEAR FROM o.fechaPostulacion),
                           EXTRACT(MONTH FROM o.fechaPostulacion),
                           COUNT(o.id)
                    FROM Oferta o
                    WHERE o.fechaPostulacion IS NOT NULL
                    GROUP BY EXTRACT(YEAR FROM o.fechaPostulacion), EXTRACT(MONTH FROM o.fechaPostulacion)
                    ORDER BY EXTRACT(YEAR FROM o.fechaPostulacion) ASC, EXTRACT(MONTH FROM o.fechaPostulacion) ASC
                    """, Object[].class)
                    .getResultList();

            Map<String, Long> resultado = new LinkedHashMap<>();
            for (Object[] fila : filas) {
                int anio = ((Number) fila[0]).intValue();
                int mes = ((Number) fila[1]).intValue();
                long cantidad = ((Number) fila[2]).longValue();
                String clave = String.format("%04d-%02d", anio, mes);
                resultado.put(clave, cantidad);
            }
            return resultado;
        } finally {
            em.close();
        }
    }

    private static void validarCamposBase(String titulo, String estado, LocalDate fechaPostulacion) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la oferta no puede estar vacío");
        }
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado de la oferta no puede estar vacío");
        }
        if (fechaPostulacion == null) {
            throw new IllegalArgumentException("La fecha de postulación es obligatoria");
        }
    }
}