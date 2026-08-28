package com.gestion.servlet;

import java.io.IOException;

import com.gestion.dao.SalleDAO;
import com.gestion.model.Salle;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/SalleServlet")
public class SalleServlet extends HttpServlet {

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
                    request.getRequestDispatcher("/jsp/salle/form.jsp").forward(request, response);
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
            request.getRequestDispatcher("/jsp/salle/list.jsp").forward(request, response);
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
            request.setAttribute("salle", extraireSalleDuFormulaire(request));
            request.getRequestDispatcher("/jsp/salle/form.jsp").forward(request, response);
        }
    }

    //modification ajouter
    private void recupererMessageSucces(HttpServletRequest request) {
    String succes = (String) request.getSession().getAttribute("succes");
        if (succes != null) {
            request.setAttribute("succes", succes);
            request.getSession().removeAttribute("succes");
        }
    }


    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        recupererMessageSucces(request);
        request.setAttribute("salles", salleDAO.findAll());
        request.getRequestDispatcher("/jsp/salle/list.jsp").forward(request, response);
    }

    private void afficherFormulaireEdition(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        Salle salle = salleDAO.findById(id);
        if (salle == null) {
            request.setAttribute("erreur", "Salle introuvable (id=" + id + ")");
            lister(request, response);
            return;
        }
        request.setAttribute("salle", salle);
        request.getRequestDispatcher("/jsp/salle/form.jsp").forward(request, response);
    }

    private void supprimer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = Long.valueOf(request.getParameter("id"));
        try {
            if (!salleDAO.delete(id)) {
                request.setAttribute("erreur", "Salle introuvable (id=" + id + ")");
            }else {
            request.getSession().setAttribute("succes", "Salle supprimée avec succès.");
            }
        } catch (RuntimeException e) {
            request.setAttribute("erreur", e.getMessage());
        }
        lister(request, response);
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Salle salle = extraireSalleDuFormulaire(request);

        String erreur = valider(salle);
        if (erreur != null) {
            request.setAttribute("erreur", erreur);
            request.setAttribute("salle", salle);
            request.getRequestDispatcher("/jsp/salle/form.jsp").forward(request, response);
            return;
        }

        if (salle.getId() == null) {
            salleDAO.create(salle);
            request.getSession().setAttribute( "succes", "Salle ajoutée avec succès.");
        } else {
            salleDAO.update(salle);
            request.getSession().setAttribute("succes", "Salle mise à jour avec succès.");
        }
        response.sendRedirect(request.getContextPath() + "/SalleServlet?action=list");
    }

    private Salle extraireSalleDuFormulaire(HttpServletRequest request) {
        Salle salle = new Salle();
        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            salle.setId(Long.valueOf(idParam));
        }
        salle.setCode(trim(request.getParameter("code")));
        salle.setNom(trim(request.getParameter("nom")));
        salle.setType(trim(request.getParameter("type")));

        String capaciteParam = request.getParameter("capacite");
        if (capaciteParam != null && !capaciteParam.isBlank()) {
            salle.setCapacite(Integer.valueOf(capaciteParam.trim()));
        }
        return salle;
    }

    private String trim(String valeur) {
        return valeur == null ? null : valeur.trim();
    }

    private String valider(Salle salle) {
        if (salle.getCode() == null || salle.getCode().isEmpty()) {
            return "Le code de la salle est obligatoire.";
        }
        Salle existante = salleDAO.findByCode(salle.getCode());
        if (existante != null && !existante.getId().equals(salle.getId())) {
            return "Ce code de salle est déjà utilisé.";
        }
        return null;
    }
}