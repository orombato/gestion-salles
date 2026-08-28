<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Occupations - Gestion des Salles</title>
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
        <h2>Liste des occupations</h2>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur" role="alert"><c:out value="${erreur}"/></div>
        </c:if>
        <c:if test="${not empty succes}">
            <div class="alert alert-succes" role="status"><c:out value="${succes}"/></div>
        </c:if>

        <p><a class="btn" href="${pageContext.request.contextPath}/OccuperServlet?action=new"><span class="icon icon-plus"></span>Nouvelle occupation</a></p>

        <table>
            <thead>
                <tr>
                    <th scope="col">Date</th>
                    <th scope="col">Début</th>
                    <th scope="col">Fin</th>
                    <th scope="col">Professeur</th>
                    <th scope="col">Salle</th>
                    <th scope="col">Matière</th>
                    <th scope="col">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="o" items="${occupations}">
                    <tr>
                        <td><c:out value="${o.dateOccupation}"/></td>
                        <td><c:out value="${o.heureDebut}"/></td>
                        <td><c:out value="${o.heureFin}"/></td>
                        <td><c:out value="${o.prof.nom} ${o.prof.prenom}"/></td>
                        <td><c:out value="${o.salle.code}"/></td>
                        <td><c:out value="${o.matiere}"/></td>
                        <td class="actions">
                            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/OccuperServlet?action=edit&id=${o.id}"><span class="icon icon-edit"></span>Modifier</a>
                            <a class="btn btn-danger" href="${pageContext.request.contextPath}/OccuperServlet?action=delete&id=${o.id}"
                               data-confirm-label="l'occupation du ${fn:escapeXml(o.dateOccupation)} de ${fn:escapeXml(o.heureDebut)} à ${fn:escapeXml(o.heureFin)} (salle ${fn:escapeXml(o.salle.code)})"
                               onclick="return confirmerSuppression(event, this.dataset.confirmLabel);"><span class="icon icon-trash"></span>Supprimer</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty occupations}">
                    <tr>
                        <td colspan="7">Aucune occupation enregistrée.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </main>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
