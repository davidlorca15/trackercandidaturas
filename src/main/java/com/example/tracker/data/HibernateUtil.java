package com.example.tracker.data;

import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.util.Properties;

/**
 * Gestiona el ciclo de vida de {@link SessionFactory} y la creación de instancias
 * de {@link EntityManager} a partir de {@code hibernate.cfg.xml}.
 * <p>
 * Las credenciales de conexión se leen de {@code config.properties} para no
 * duplicarlas en la configuración de Hibernate.
 */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    /**
     * Construye la {@link SessionFactory} cargando la configuración desde {@code hibernate.cfg.xml}
     * y las credenciales desde {@code config.properties}.
     *
     * @return fábrica de sesiones configurada
     */
    private static SessionFactory buildSessionFactory() {
        Properties props = cargarPropiedades();

        Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
        configuration.setProperty("hibernate.connection.url", props.getProperty("db.url"));
        configuration.setProperty("hibernate.connection.username", props.getProperty("db.user"));
        configuration.setProperty("hibernate.connection.password", props.getProperty("db.password"));

        return configuration.buildSessionFactory();
    }

    /**
     * Carga {@code config.properties} desde el classpath.
     *
     * @return propiedades de conexión a la base de datos
     * @throws IllegalStateException si el archivo no existe o faltan datos obligatorios
     */
    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream input = HibernateUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("No se encontró config.properties en resources");
            }
            props.load(input);
        } catch (Exception e) {
            throw new IllegalStateException("Error cargando config.properties: " + e.getMessage(), e);
        }

        exigirPropiedad(props, "db.url");
        exigirPropiedad(props, "db.user");
        exigirPropiedad(props, "db.password");
        return props;
    }

    private static void exigirPropiedad(Properties props, String clave) {
        String valor = props.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta la propiedad '" + clave + "' en config.properties");
        }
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