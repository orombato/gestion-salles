package com.gestion.dao;

import com.gestion.model.Salle;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class SalleDAO {

    public Long create(Salle salle) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(salle);
            tx.commit();
            return salle.getId();
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la creation de la salle : " + e.getMessage(), e);
        }
    }

    public Salle findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Salle.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de la salle id=" + id, e);
        }
    }

    public List<Salle> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Salle> query = session.createQuery(
                    "FROM Salle s ORDER BY s.code ASC", Salle.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recuperation des salles", e);
        }
    }

    public void update(Salle salle) {
        if (salle.getId() == null) {
            throw new IllegalArgumentException("Impossible de mettre a jour une salle sans id");
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(salle);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la mise a jour de la salle id=" + salle.getId(), e);
        }
    }

    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Salle salle = session.find(Salle.class, id);
            if (salle == null) {
                rollbackSilently(tx);
                return false;
            }
            session.remove(salle);
            tx.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException(
                    "Impossible de supprimer cette salle : verifie qu'elle n'a plus d'occupation associee.", e);
        }
    }

    public List<Salle> searchByCodeOuNom(String motCle) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Salle> query = session.createQuery(
                    "FROM Salle s WHERE LOWER(s.code) LIKE :motCle OR LOWER(s.nom) LIKE :motCle " +
                    "ORDER BY s.code ASC", Salle.class);
            query.setParameter("motCle", "%" + motCle.toLowerCase() + "%");
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de salles", e);
        }
    }
        /**
     * Recherche une salle par son code exact (unique). Permet de verifier
     * l'existence avant creation, evite les doublons.
     * @return la salle trouvee, ou null si aucune ne correspond
     */
    public Salle findByCode(String code) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Salle> query = session.createQuery(
                    "FROM Salle s WHERE s.code = :code", Salle.class);
            query.setParameter("code", code);
            return query.uniqueResultOptional().orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de la salle code=" + code, e);
        }
    }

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