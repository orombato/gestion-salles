<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:choose><c:when test="${not empty occupation.id}">Modifier</c:when><c:otherwise>Nouvelle</c:otherwise></c:choose> occupation - Gestion des Salles</title>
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
        <h2><c:choose><c:when test="${not empty occupation.id}"><span class="icon icon-edit"></span>Modifier</c:when><c:otherwise><span class="icon icon-plus"></span>Nouvelle</c:otherwise></c:choose> occupation</h2>

        <c:if test="${not empty erreur}">
            <div class="alert alert-erreur" role="alert"><c:out value="${erreur}"/></div>
        </c:if>
        <c:if test="${not empty succes}">
            <div class="alert alert-succes" role="status"><c:out value="${succes}"/></div>
        </c:if>

        <c:if test="${empty listeProfs or empty listeSalles}">
            <div class="alert alert-erreur" role="alert">
                Il faut au moins un professeur et une salle enregistrés avant de créer une occupation.
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/OccuperServlet" method="post"
              onsubmit="return validerFormulaire(this) && validerHoraires(this) && desactiverSoumission(this);">
            <input type="hidden" name="id" value="${occupation.id}">

            <div class="form-group">
                <label for="profId">Professeur *</label>
                <select id="profId" name="profId" required>
                    <option value="">-- Choisir --</option>
                    <c:forEach var="p" items="${listeProfs}">
                        <option value="${p.id}" ${p.id == occupation.prof.id ? 'selected' : ''}>
                            <c:out value="${p.nom} ${p.prenom}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="salleId">Salle *</label>
                <select id="salleId" name="salleId" required>
                    <option value="">-- Choisir --</option>
                    <c:forEach var="s" items="${listeSalles}">
                        <option value="${s.id}" ${s.id == occupation.salle.id ? 'selected' : ''}>
                            <c:out value="${s.code} - ${s.nom}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="dateOccupation">Date *</label>
                <input type="date" id="dateOccupation" name="dateOccupation"
                       value="${occupation.dateOccupation}" required>
            </div>
            <div class="form-group">
                <label for="heureDebut">Heure de début *</label>
                <input type="time" id="heureDebut" name="heureDebut"
                       value="${occupation.heureDebut}" required>
            </div>
            <div class="form-group">
                <label for="heureFin">Heure de fin *</label>
                <input type="time" id="heureFin" name="heureFin"
                       value="${occupation.heureFin}" required>
            </div>
            <div class="form-group">
                <label for="matiere">Matière</label>
                <input type="text" id="matiere" name="matiere"
                       value="${occupation.matiere}" placeholder="ex : Algorithmique">
            </div>

            <c:if test="${not empty listeProfs and not empty listeSalles}">
                <button type="submit" class="btn"><span class="icon icon-save"></span>Enregistrer</button>
            </c:if>
            <c:if test="${empty listeProfs or empty listeSalles}">
                <button type="submit" class="btn" disabled><span class="icon icon-save"></span>Enregistrer</button>
            </c:if>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/OccuperServlet?action=list"><span class="icon icon-back"></span>Annuler</a>
        </form>
    </main>
    <script src="${pageContext.request.contextPath}/js/validation.js"></script>
</body>
</html>
