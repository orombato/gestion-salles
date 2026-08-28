package com.gestion.dao;

import com.gestion.model.Occuper;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;


import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

public class OccuperDAO {

    public Long create(Occuper occuper) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(occuper);
            tx.commit();
            return occuper.getId();
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la creation de l'occupation : " + e.getMessage(), e);
        }
    }

    public Occuper findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Occuper> query = session.createQuery(
                    "FROM Occuper o JOIN FETCH o.prof JOIN FETCH o.salle WHERE o.id = :id",
                    Occuper.class);
            query.setParameter("id", id);
            return query.uniqueResultOptional().orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche de l'occupation id=" + id, e);
        }
    }

    public List<Occuper> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Occuper> query = session.createQuery(
                    "FROM Occuper o JOIN FETCH o.prof JOIN FETCH o.salle " +
                    "ORDER BY o.dateOccupation DESC, o.heureDebut ASC", Occuper.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recuperation des occupations", e);
        }
    }

    public void update(Occuper occuper) {
        if (occuper.getId() == null) {
            throw new IllegalArgumentException("Impossible de mettre a jour une occupation sans id");
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(occuper);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la mise a jour de l'occupation id=" + occuper.getId(), e);
        }
    }

    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Occuper occuper = session.find(Occuper.class, id);
            if (occuper == null) {
                rollbackSilently(tx);
                return false;
            }
            session.remove(occuper);
            tx.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            rollbackSilently(tx);
            throw new RuntimeException("Erreur lors de la suppression de l'occupation id=" + id, e);
        }
    }
        /**
     * Recherche une occupation existante pour une salle et un creneau precis
     * (meme date + meme heure de debut). Evite les doublons ; servira aussi
     * plus tard a detecter un conflit de reservation (Phase amelioration).
     * @return l'occupation trouvee, ou null si aucune ne correspond
     */
    public Occuper findBySalleAndCreneau(Long salleId, LocalDate date, LocalTime heureDebut) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Occuper> query = session.createQuery(
                    "FROM Occuper o WHERE o.salle.id = :salleId " +
                    "AND o.dateOccupation = :date AND o.heureDebut = :heureDebut", Occuper.class);
            query.setParameter("salleId", salleId);
            query.setParameter("date", date);
            query.setParameter("heureDebut", heureDebut);
            return query.uniqueResultOptional().orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche d'occupation", e);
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