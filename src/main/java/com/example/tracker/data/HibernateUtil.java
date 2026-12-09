package com.example.tracker.data;

import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Gestiona el ciclo de vida de {@link SessionFactory} y la creación de instancias
 * de {@link EntityManager} a partir de {@code hibernate.cfg.xml}.
 */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    /**
     * Construye la {@link SessionFactory} cargando la configuración desde {@code hibernate.cfg.xml}.
     *
     * @return fábrica de sesiones configurada
     */
    private static SessionFactory buildSessionFactory() {
        return new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();
    }

    /**
     * Devuelve la {@link SessionFactory} activa de la aplicación.
     *
     * @return instancia de {@link SessionFactory}
     */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    /**
     * Abre y devuelve un nuevo {@link EntityManager}.
     *
     * @return nuevo {@link EntityManager}
     */
    public static EntityManager getEntityManager() {
        return SESSION_FACTORY.createEntityManager();
    }

    /**
     * Cierra la {@link SessionFactory} si sigue abierta.
     */
    public static void close() {
        if (SESSION_FACTORY.isOpen()) {
            SESSION_FACTORY.close();
        }
    }
}