package com.gestion.dao;

import com.gestion.model.Prof;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class ProfDAO {

    public Long create(Prof prof) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(prof);
            tx.commit();
            return prof.getId();
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la creation du professeur : " + e.getMessage(), e);
        }
    }

    public Prof findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Prof.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche du professeur id=" + id, e);
        }
    }

    public List<Prof> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Prof> query = session.createQuery(
                    "FROM Prof p ORDER BY p.nom ASC, p.prenom ASC", Prof.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recuperation des professeurs", e);
        }
    }

    public void update(Prof prof) {
        if (prof.getId() == null) {
            throw new IllegalArgumentException("Impossible de mettre a jour un professeur sans id");
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(prof);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la mise a jour du professeur id=" + prof.getId(), e);
        }
    }

    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Prof prof = session.find(Prof.class, id);
            if (prof == null) {
                rollbackSilently(tx);
                return false;
            }
            session.remove(prof);
            tx.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException(
                    "Impossible de supprimer ce professeur : verifie qu'il n'a plus d'occupation associee.", e);
        }
    }

    public List<Prof> searchByNomOuPrenom(String motCle) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Prof> query = session.createQuery(
                    "FROM Prof p WHERE LOWER(p.nom) LIKE :motCle OR LOWER(p.prenom) LIKE :motCle " +
                    "ORDER BY p.nom ASC", Prof.class);
            query.setParameter("motCle", "%" + motCle.toLowerCase() + "%");
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de professeurs", e);
        }
    }

        /**
     * Recherche un professeur par email exact (unique). Permet de verifier
     * l'existence avant creation, evite les doublons.
     * @return le professeur trouve, ou null si aucun ne correspond
     */
    public Prof findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Prof> query = session.createQuery(
                    "FROM Prof p WHERE p.email = :email", Prof.class);
            query.setParameter("email", email);
            return query.uniqueResultOptional().orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche du professeur email=" + email, e);
        }
    }

    /**
     * Tente un rollback sans jamais lever d'exception : si la session est
     * deja fermee (cas d'un commit() qui a echoue sous try-with-resources),
     * on logge simplement sans ecraser l'exception d'origine.
     */
    private void rollbackSilently(Transaction tx) {
        if (tx != null && tx.isActive()) {
            try {
                tx.rollback();
            } catch (Exception rollbackEx) {
                System.err.println("Erreur additionnelle lors du rollback : " + rollbackEx.getMessage());
            }
        }
    }
}