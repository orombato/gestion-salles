<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:choose><c:when test="${not empty prof.id}">Modifier</c:when><c:otherwise>Nouveau</c:otherwise></c:choose> professeur - Gestion des Salles</title>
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
        <h2><c:choose><c:when test="${not empty prof.id}"><span class="icon icon-edit"></span>Modifier</c:when><c:otherwise><span class="icon icon-plus"></span>Nouveau</c:otherwise></c:choose> professeur</h2>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur" role="alert"><c:out value="${erreur}"/></div>
        </c:if>

        <form action="${pageContext.request.contextPath}/ProfServlet" method="post"
              onsubmit="return validerFormulaire(this) && desactiverSoumission(this);">
            <input type="hidden" name="id" value="${prof.id}">

            <div class="form-group">
                <label for="nom">Nom *</label>
                <input type="text" id="nom" name="nom" value="${prof.nom}"
                       placeholder="ex : Rakoto" required>
            </div>
            <div class="form-group">
                <label for="prenom">Prénom *</label>
                <input type="text" id="prenom" name="prenom" value="${prof.prenom}"
                       placeholder="ex : Jean" required>
            </div>
            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" value="${prof.email}"
                       placeholder="ex : jean.rakoto@eni.mg">
            </div>
            <div class="form-group">
                <label for="telephone">Téléphone</label>
                <input type="tel" id="telephone" name="telephone" value="${prof.telephone}"
                       placeholder="ex : +261 34 00 000 00">
            </div>
            <div class="form-group">
                <label for="specialite">Spécialité</label>
                <input type="text" id="specialite" name="specialite" value="${prof.specialite}"
                       placeholder="ex : Informatique, Mathématiques">
            </div>

            <button type="submit" class="btn"><span class="icon icon-save"></span>Enregistrer</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/ProfServlet?action=list"><span class="icon icon-back"></span>Annuler</a>
        </form>
    </main>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
