package com.gestion.dao;

import com.gestion.model.Occuper;
import com.gestion.model.Prof;
import com.gestion.model.Salle;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class HibernateUtil {

    private static final String[] TABLES_ATTENDUES = {"prof", "salle", "occuper"};

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            // Enregistrement explicite en Java : verifie a la compilation,
            // ne depend plus des <mapping class="..."/> du XML (qui peuvent
            // silencieusement ne rien faire si mal ecrits/absents).
            configuration.addAnnotatedClass(Prof.class);
            configuration.addAnnotatedClass(Salle.class);
            configuration.addAnnotatedClass(Occuper.class);

            StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties())
                    .build();

            SessionFactory sessionFactory = configuration.buildSessionFactory(registry);

            verifierSchema(sessionFactory);

            return sessionFactory;
        } catch (Throwable ex) {
            System.err.println("Echec de creation de la SessionFactory : " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    private static void verifierSchema(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            session.doWork(connection -> {
                DatabaseMetaData meta = connection.getMetaData();
                for (String table : TABLES_ATTENDUES) {
                    try (ResultSet rs = meta.getTables(null, null, table, null)) {
                        if (rs.next()) {
                            System.out.println("[Schema] Table '" + table + "' presente - OK");
                        } else {
                            System.err.println("[Schema] ATTENTION : table '" + table + "' introuvable.");
                        }
                    }
                }
            });
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }

    private HibernateUtil() {
    }
}