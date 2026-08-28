<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String flashSucces = (String) session.getAttribute("succes");
    String flashErreur = (String) session.getAttribute("erreur");
    if (flashSucces != null) { request.setAttribute("succes", flashSucces); session.removeAttribute("succes"); }
    if (flashErreur != null) { request.setAttribute("erreur", flashErreur); session.removeAttribute("erreur"); }
    String succesMsg = (String) request.getAttribute("succes");
    String erreurMsg = (String) request.getAttribute("erreur");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des Salles de Classe</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header class="app-header">
        <h1><span class="icon icon-school icon-white"></span>Gestion des Salles de Classe</h1>
        <p class="slogan">Gerez simplement professeurs, salles et occupations.</p>
    </header>

    <nav class="app-nav">
        <a href="${pageContext.request.contextPath}/index.jsp"><span class="icon icon-home"></span>Accueil</a>
        <a href="${pageContext.request.contextPath}/ProfServlet"><span class="icon icon-prof"></span>Professeurs</a>
        <a href="${pageContext.request.contextPath}/SalleServlet"><span class="icon icon-salle"></span>Salles</a>
        <a href="${pageContext.request.contextPath}/OccuperServlet"><span class="icon icon-occ"></span>Occupations</a>
    </nav>

    <main class="container">
        <% if (succesMsg != null && !succesMsg.isBlank()) { %>
            <div class="alert alert-succes" role="status"><%= succesMsg %></div>
        <% } %>
        <% if (erreurMsg != null && !erreurMsg.isBlank()) { %>
            <div class="alert alert-erreur" role="alert"><%= erreurMsg %></div>
        <% } %>

        <h2 class="home-titre">Bienvenue sur l'application</h2>

        <p>Choisissez une rubrique :</p>

        <ul class="home-nav">
            <li>
                <a class="card-home" href="${pageContext.request.contextPath}/ProfServlet">
                    <div class="card-home-icon icon icon-prof icon-dark"></div>
                    <h3>Professeurs</h3>
                    <p>Consulter, ajouter, modifier, supprimer des professeurs et les rechercher.</p>
                </a>
            </li>
            <li>
                <a class="card-home" href="${pageContext.request.contextPath}/SalleServlet">
                    <div class="card-home-icon icon icon-salle icon-dark"></div>
                    <h3>Salles</h3>
                    <p>Consulter, ajouter, modifier, supprimer des salles (code, nom, capacite).</p>
                </a>
            </li>
            <li>
                <a class="card-home" href="${pageContext.request.contextPath}/OccuperServlet">
                    <div class="card-home-icon icon icon-occ icon-dark"></div>
                    <h3>Occupations</h3>
                    <p>Planifier les occupations : prof + salle + date + creneau horaire.</p>
                </a>
            </li>
        </ul>
    </main>

    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
