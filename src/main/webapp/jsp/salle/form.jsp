<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:choose><c:when test="${not empty salle.id}">Modifier</c:when><c:otherwise>Nouvelle</c:otherwise></c:choose> salle - Gestion des Salles</title>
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
        <h2><c:choose><c:when test="${not empty salle.id}"><span class="icon icon-edit"></span>Modifier</c:when><c:otherwise><span class="icon icon-plus"></span>Nouvelle</c:otherwise></c:choose> salle</h2>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur" role="alert"><c:out value="${erreur}"/></div>
        </c:if>
        <c:if test="${not empty succes}">
            <div class="alert alert-succes" role="status"><c:out value="${succes}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/SalleServlet" method="post"
              onsubmit="return validerFormulaire(this) && desactiverSoumission(this);">
            <input type="hidden" name="id" value="${salle.id}">

            <div class="form-group">
                <label for="code">Code *</label>
                <input type="text" id="code" name="code" value="${salle.code}"
                       placeholder="ex : A101" required>
            </div>
            <div class="form-group">
                <label for="nom">Nom</label>
                <input type="text" id="nom" name="nom" value="${salle.nom}"
                       placeholder="ex : Salle Informatique 1">
            </div>
            <div class="form-group">
                <label for="capacite">Capacité</label>
                <input type="number" id="capacite" name="capacite" value="${salle.capacite}"
                       min="1" placeholder="ex : 40">
            </div>
            <div class="form-group">
                <label for="type">Type</label>
                <input type="text" id="type" name="type" value="${salle.type}"
                       placeholder="ex : TP, TD, Amphi">
            </div>

            <button type="submit" class="btn"><span class="icon icon-save"></span>Enregistrer</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/SalleServlet?action=list"><span class="icon icon-back"></span>Annuler</a>
        </form>
    </main>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
