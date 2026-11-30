<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty appTitle ? appTitle : 'Visualiseur du Pipeline Java EE'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<header class="app-header">
    <div>
        <h1>Visualiseur Interactif du Pipeline des Servlets Java EE</h1>
        <p>2IDSD2 – Groupe 3 • Tomcat • Servlets • Filters • Sessions • JSP • MVC • DAO</p>
    </div>
    <div class="badge-group">
        <span class="badge">Session ID : <code>${pageContext.session.id}</code></span>
        <span class="badge">Requêtes globales : <strong>${applicationScope.globalRequestCount}</strong></span>
    </div>
</header>

<main class="layout-grid">
    <!-- Volet A : Scénarios de démonstration -->
    <section class="card" id="volet-a">
        <h2>Volet A — Scénarios de démonstration</h2>
        <div class="scenario-buttons">
            <form method="get" action="${pageContext.request.contextPath}/scenarios">
                <input type="hidden" name="action" value="get">
                <input type="text" name="student" placeholder="Nom étudiant" value="Omar Drira">
                <button type="submit">1. Tester GET</button>
            </form>

            <form method="post" action="${pageContext.request.contextPath}/scenarios">
                <input type="hidden" name="action" value="post">
                <input type="hidden" name="student" value="Omar Drira">
                <button type="submit">2. Tester POST</button>
            </form>

            <form method="post" action="${pageContext.request.contextPath}/scenarios">
                <input type="hidden" name="action" value="forward">
                <button type="submit">3. Tester Forward</button>
            </form>

            <form method="post" action="${pageContext.request.contextPath}/scenarios">
                <input type="hidden" name="action" value="redirect">
                <button type="submit">4. Tester Redirect + Session</button>
            </form>
        </div>

        <c:if test="${not empty demoResult}">
            <p class="notice">${demoResult}</p>
        </c:if>
    </section>

    <!-- Volet B : Gestion CRUD des certifications -->
    <section class="card" id="volet-b">
        <h2>Volet B — Gestion CRUD des certifications</h2>
        <!-- TODO (Membre 6) : Formulaire Create / Update + tableau des certifications -->
        <c:if test="${not empty dbError}">
            <p class="notice warn">${dbError}</p>
        </c:if>
        <p class="muted">Liste des certifications (${not empty certifications ? certifications.size() : 0} élément(s)) — structure prête pour le CRUD JDBC/DAO.</p>
    </section>

    <!-- Inspecteur du Pipeline en 6 étapes -->
    <%@ include file="/WEB-INF/views/fragments/pipeline-inspector.jspf" %>
</main>

<script src="${pageContext.request.contextPath}/assets/js/inspector.js"></script>
</body>
</html>
