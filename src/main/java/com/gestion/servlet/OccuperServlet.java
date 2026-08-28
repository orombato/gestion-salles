package com.gestion.servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import com.gestion.dao.OccuperDAO;
import com.gestion.dao.ProfDAO;
import com.gestion.dao.SalleDAO;
import com.gestion.model.Occuper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/OccuperServlet")
public class OccuperServlet extends HttpServlet {

    private final OccuperDAO occuperDAO = new OccuperDAO();
    private final ProfDAO profDAO = new ProfDAO();
    private final SalleDAO salleDAO = new SalleDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "new":
                    chargerListesDeroulantes(request);
                    request.getRequestDispatcher("/jsp/occuper/form.jsp").forward(request, response);
                    break;
                case "edit":
                    afficherFormulaireEdition(request, response);
                    break;
                case "delete":
                    supprimer(request, response);
                    break;
                default:
                    lister(request, response);
                    break;
            }
        } catch (Exception e) {
            request.setAttribute("erreur", "Erreur : " + e.getMessage());
            request.getRequestDispatcher("/jsp/occuper/list.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            enregistrer(request, response);
        } catch (Exception e) {
            request.setAttribute("erreur", "Erreur lors de l'enregistrement : " + e.getMessage());
            chargerListesDeroulantes(request);
            request.getRequestDispatcher("/jsp/occuper/form.jsp").forward(request, response);
        }
    }

    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("occupations", occuperDAO.findAll());
        request.getRequestDispatcher("/jsp/occuper/list.jsp").forward(request, response);
    }

    private void afficherFormulaireEdition(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        Occuper occupation = occuperDAO.findById(id);
        if (occupation == null) {
            request.setAttribute("erreur", "Occupation introuvable (id=" + id + ")");
            lister(request, response);
            return;
        }
        request.setAttribute("occupation", occupation);
        chargerListesDeroulantes(request);
        request.getRequestDispatcher("/jsp/occuper/form.jsp").forward(request, response);
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        if (!occuperDAO.delete(id)) {
            request.setAttribute("erreur", "Occupation introuvable (id=" + id + ")");
        }
        lister(request, response);
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String erreur = validerParametres(request);
        if (erreur != null) {
            request.setAttribute("erreur", erreur);
            chargerListesDeroulantes(request);
            request.getRequestDispatcher("/jsp/occuper/form.jsp").forward(request, response);
            return;
        }

        Occuper occupation = extraireOccuperDuFormulaire(request);
        if (occupation.getId() == null) {
            occuperDAO.create(occupation);
        } else {
            occuperDAO.update(occupation);
        }
        response.sendRedirect(request.getContextPath() + "/OccuperServlet?action=list");
    }

    private Occuper extraireOccuperDuFormulaire(HttpServletRequest request) {
        Occuper occupation = new Occuper();

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            occupation.setId(Long.valueOf(idParam));
        }

        Long profId = Long.valueOf(request.getParameter("profId"));
        Long salleId = Long.valueOf(request.getParameter("salleId"));
        occupation.setProf(profDAO.findById(profId));
        occupation.setSalle(salleDAO.findById(salleId));

        occupation.setDateOccupation(LocalDate.parse(request.getParameter("dateOccupation")));
        occupation.setHeureDebut(LocalTime.parse(request.getParameter("heureDebut")));
        occupation.setHeureFin(LocalTime.parse(request.getParameter("heureFin")));
        occupation.setMatiere(trim(request.getParameter("matiere")));

        return occupation;
    }

    /**
     * Validation minimale côté serveur : champs obligatoires + cohérence
     * des heures. La détection de conflit de créneau (même salle déjà prise
     * sur la période) viendra en phase "améliorations".
     */
    private String validerParametres(HttpServletRequest request) {
        String profId = request.getParameter("profId");
        String salleId = request.getParameter("salleId");
        String date = request.getParameter("dateOccupation");
        String heureDebut = request.getParameter("heureDebut");
        String heureFin = request.getParameter("heureFin");

        if (isVide(profId) || isVide(salleId)) {
            return "Le professeur et la salle sont obligatoires.";
        }
        if (isVide(date) || isVide(heureDebut) || isVide(heureFin)) {
            return "La date et les heures de début/fin sont obligatoires.";
        }
        try {
            LocalDate.parse(date);
            LocalTime debut = LocalTime.parse(heureDebut);
            LocalTime fin = LocalTime.parse(heureFin);
            if (!fin.isAfter(debut)) {
                return "L'heure de fin doit être après l'heure de début.";
            }
        } catch (DateTimeParseException e) {
            return "Format de date ou d'heure invalide.";
        }
        return null;
    }

    private boolean isVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    private String trim(String valeur) {
        return valeur == null ? null : valeur.trim();
    }

    private void chargerListesDeroulantes(HttpServletRequest request) {
        request.setAttribute("listeProfs", profDAO.findAll());
        request.setAttribute("listeSalles", salleDAO.findAll());
    }
}