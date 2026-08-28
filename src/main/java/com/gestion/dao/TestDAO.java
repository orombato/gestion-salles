package com.gestion.dao;

import com.gestion.model.Occuper;
import com.gestion.model.Prof;
import com.gestion.model.Salle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Test manuel (pas un vrai JUnit) pour verifier Hibernate/MySQL/les DAO.
 * Idempotent : peut etre relance plusieurs fois sans erreur de doublon,
 * chaque etape reutilise les donnees deja presentes en base au lieu de
 * re-inserer.
 */
public class TestDAO {

    public static void main(String[] args) {
        try {
            ProfDAO profDAO = new ProfDAO();
            SalleDAO salleDAO = new SalleDAO();
            OccuperDAO occuperDAO = new OccuperDAO();

            // --- Prof : reutilise s'il existe deja (email unique) ---
            String email = "jean.rakoto@ecole.mg";
            Prof prof = profDAO.findByEmail(email);
            if (prof == null) {
                prof = new Prof("Rakoto", "Jean", email, "0341234567", "Mathematiques");
                profDAO.create(prof);
                System.out.println("Prof cree, id = " + prof.getId());
            } else {
                System.out.println("Prof deja existant, id = " + prof.getId());
            }

            // --- Salle : reutilise si elle existe deja (code unique) ---
            String code = "A101";
            Salle salle = salleDAO.findByCode(code);
            if (salle == null) {
                salle = new Salle(code, "Salle Informatique 1", 30, "TP");
                salleDAO.create(salle);
                System.out.println("Salle creee, id = " + salle.getId());
            } else {
                System.out.println("Salle deja existante, id = " + salle.getId());
            }

            // --- Occupation : reutilise si le meme creneau existe deja ---
            LocalDate date = LocalDate.now();
            LocalTime heureDebut = LocalTime.of(8, 0);
            Occuper occ = occuperDAO.findBySalleAndCreneau(salle.getId(), date, heureDebut);
            if (occ == null) {
                occ = new Occuper(prof, salle, date, heureDebut, LocalTime.of(10, 0), "Algorithmique");
                occuperDAO.create(occ);
                System.out.println("Occupation creee, id = " + occ.getId());
            } else {
                System.out.println("Occupation deja existante, id = " + occ.getId());
            }

            System.out.println("--- Liste des profs ---");
            profDAO.findAll().forEach(System.out::println);

            System.out.println("--- Liste des occupations (prof/salle deja charges) ---");
            List<Occuper> occs = occuperDAO.findAll();
            for (Occuper o : occs) {
                System.out.println(o.getDateOccupation() + " " + o.getHeureDebut()
                        + " - " + o.getProf().getNom() + " - salle " + o.getSalle().getCode());
            }

            System.out.println("--- Recherche 'rako' ---");
            profDAO.searchByNomOuPrenom("rako").forEach(System.out::println);

        } finally {
            HibernateUtil.shutdown();
        }
    }
}