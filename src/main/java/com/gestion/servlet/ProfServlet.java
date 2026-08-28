package com.gestion.servlet;

import java.io.IOException;
import java.util.List;

import com.gestion.dao.ProfDAO;
import com.gestion.model.Prof;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ProfServlet")
public class ProfServlet extends HttpServlet {

    private final ProfDAO profDAO = new ProfDAO();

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
                    request.getRequestDispatcher("/jsp/prof/form.jsp").forward(request, response);
                    break;
                case "edit":
                    afficherFormulaireEdition(request, response);
                    break;
                case "delete":
                    supprimer(request, response);
                    break;
                case "search":
                    rechercher(request, response);
                    break;
                default:
                    lister(request, response);
                    break;
            }
        } catch (Exception e) {
            request.setAttribute("erreur", "Erreur : " + e.getMessage());
            request.getRequestDispatcher("/jsp/prof/list.jsp").forward(request, response);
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
            request.setAttribute("prof", extraireProfDuFormulaire(request));
            request.getRequestDispatcher("/jsp/prof/form.jsp").forward(request, response);
        }
    }

    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("profs", profDAO.findAll());
        request.getRequestDispatcher("/jsp/prof/list.jsp").forward(request, response);
    }

    private void afficherFormulaireEdition(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        Prof prof = profDAO.findById(id);
        if (prof == null) {
            request.setAttribute("erreur", "Professeur introuvable (id=" + id + ")");
            lister(request, response);
            return;
        }
        request.setAttribute("prof", prof);
        request.getRequestDispatcher("/jsp/prof/form.jsp").forward(request, response);
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        try {
            if (!profDAO.delete(id)) {
                request.setAttribute("erreur", "Professeur introuvable (id=" + id + ")");
            }
        } catch (RuntimeException e) {
            request.setAttribute("erreur", e.getMessage());
        }
        lister(request, response);
    }

    private void rechercher(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String motCle = request.getParameter("motCle");
        List<Prof> profs = (motCle == null || motCle.isBlank())
                ? profDAO.findAll()
                : profDAO.searchByNomOuPrenom(motCle.trim());
        request.setAttribute("profs", profs);
        request.setAttribute("motCle", motCle);
        request.getRequestDispatcher("/jsp/prof/search.jsp").forward(request, response);
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Prof prof = extraireProfDuFormulaire(request);

        String erreur = valider(prof);
        if (erreur != null) {
            request.setAttribute("erreur", erreur);
            request.setAttribute("prof", prof);
            request.getRequestDispatcher("/jsp/prof/form.jsp").forward(request, response);
            return;
        }

        if (prof.getId() == null) {
            profDAO.create(prof);
        } else {
            profDAO.update(prof);
        }
        response.sendRedirect(request.getContextPath() + "/ProfServlet?action=list");
    }

    private Prof extraireProfDuFormulaire(HttpServletRequest request) {
        Prof prof = new Prof();
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            prof.setId(Long.valueOf(idParam));
        }
        prof.setNom(trim(request.getParameter("nom")));
        prof.setPrenom(trim(request.getParameter("prenom")));
        prof.setEmail(trim(request.getParameter("email")));
        prof.setTelephone(trim(request.getParameter("telephone")));
        prof.setSpecialite(trim(request.getParameter("specialite")));
        return prof;
    }

    private String trim(String valeur) {
        return valeur == null ? null : valeur.trim();
    }

    /**
     * Validation minimale côté serveur (champs obligatoires + email unique
     * via ProfDAO.findByEmail). Une validation plus poussée (regex, longueurs)
     * viendra en phase "améliorations".
     */
    private String valider(Prof prof) {
        if (prof.getNom() == null || prof.getNom().isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (prof.getPrenom() == null || prof.getPrenom().isEmpty()) {
            return "Le prénom est obligatoire.";
        }
        if (prof.getEmail() != null && !prof.getEmail().isEmpty()) {
            Prof existant = profDAO.findByEmail(prof.getEmail());
            if (existant != null && !existant.getId().equals(prof.getId())) {
                return "Cet email est déjà utilisé par un autre professeur.";
            }
        }
        return null;
    }
}