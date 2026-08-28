<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rechercher un professeur - Gestion des Salles</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header><h1><span class="icon icon-school icon-white"></span>Gestion des Salles de Classe</h1></header>
    <nav>
        <a href="${pageContext.request.contextPath}/index.jsp"><span class="icon icon-home"></span>Accueil</a>
        <a href="${pageContext.request.contextPath}/ProfServlet"><span class="icon icon-prof"></span>Professeurs</a>
        <a href="${pageContext.request.contextPath}/SalleServlet"><span class="icon icon-salle"></span>Salles</a>
        <a href="${pageContext.request.contextPath}/OccuperServlet"><span class="icon icon-occ"></span>Occupations</a>
    </nav>
    <main>
        <h2><span class="icon icon-search"></span>Rechercher un professeur</h2>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur" role="alert"><c:out value="${erreur}"/></div>
        </c:if>
        <c:if test="${not empty succes}">
            <div class="alert alert-succes" role="status"><c:out value="${succes}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/ProfServlet" method="get"
              onsubmit="return desactiverSoumission(this);">
            <input type="hidden" name="action" value="search">
            <div class="form-group">
                <label for="motCle">Nom ou prénom</label>
                <input type="text" id="motCle" name="motCle" value="${motCle}"
                       placeholder="ex : Rakoto ou Jean">
            </div>
            <button type="submit" class="btn"><span class="icon icon-search"></span>Rechercher</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/ProfServlet?action=list"><span class="icon icon-list"></span>Retour à la liste</a>
        </form>

        <c:if test="${not empty motCle}">
            <h3>Résultats</h3>
        </c:if>

        <table>
            <thead>
                <tr>
                    <th scope="col">Nom</th>
                    <th scope="col">Prénom</th>
                    <th scope="col">Email</th>
                    <th scope="col">Téléphone</th>
                    <th scope="col">Spécialité</th>
                    <th scope="col">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${profs}">
                    <tr>
                        <td><c:out value="${p.nom}"/></td>
                        <td><c:out value="${p.prenom}"/></td>
                        <td><c:out value="${p.email}"/></td>
                        <td><c:out value="${p.telephone}"/></td>
                        <td><c:out value="${p.specialite}"/></td>
                        <td class="actions">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/ProfServlet?action=edit&id=${p.id}"><span class="icon icon-edit"></span>Modifier</a>
                            <a class="btn btn-danger" href="${pageContext.request.contextPath}/ProfServlet?action=delete&id=${p.id}"
                               data-confirm-label="le professeur ${fn:escapeXml(p.nom)} ${fn:escapeXml(p.prenom)}"
                               onclick="return confirmerSuppression(event, this.dataset.confirmLabel);"><span class="icon icon-trash"></span>Supprimer</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty profs}">
                    <tr>
                        <td colspan="6">Aucun résultat.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </main>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
