<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Salles - Gestion des Salles</title>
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
        <h2>Liste des salles</h2>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur" role="alert"><c:out value="${erreur}"/></div>
        </c:if>
        <c:if test="${not empty succes}">
            <div class="alert alert-succes" role="status"><c:out value="${succes}"/></div>
        </c:if>

        <p><a class="btn" href="${pageContext.request.contextPath}/SalleServlet?action=new"><span class="icon icon-plus"></span>Nouvelle salle</a></p>

        <table>
            <thead>
                <tr>
                    <th scope="col">Code</th>
                    <th scope="col">Nom</th>
                    <th scope="col">Capacité</th>
                    <th scope="col">Type</th>
                    <th scope="col">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="s" items="${salles}">
                    <tr>
                        <td><c:out value="${s.code}"/></td>
                        <td><c:out value="${s.nom}"/></td>
                        <td><c:out value="${s.capacite}"/></td>
                        <td><c:out value="${s.type}"/></td>
                        <td class="actions">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/SalleServlet?action=edit&id=${s.id}"><span class="icon icon-edit"></span>Modifier</a>
                            <a class="btn btn-danger" href="${pageContext.request.contextPath}/SalleServlet?action=delete&id=${s.id}"
                               data-confirm-label="la salle ${fn:escapeXml(s.code)}${not empty s.nom ? ' - ' : ''}${fn:escapeXml(s.nom)}"
                               onclick="return confirmerSuppression(event, this.dataset.confirmLabel);"><span class="icon icon-trash"></span>Supprimer</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty salles}">
                    <tr>
                        <td colspan="5">Aucune salle enregistrée.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </main>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
