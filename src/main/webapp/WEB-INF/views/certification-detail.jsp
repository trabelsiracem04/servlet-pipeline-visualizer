<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Détail de la certification</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<main class="layout-grid">
    <section class="card">
        <h2>Détail / Modification de certification (Forward JSP)</h2>
        <!-- TODO (Membre 6) : afficher et modifier l'objet certification transmis en Request scope -->
        <a href="${pageContext.request.contextPath}/app">← Retour au tableau de bord</a>
    </section>

    <%@ include file="/WEB-INF/views/fragments/pipeline-inspector.jspf" %>
</main>
<script src="${pageContext.request.contextPath}/assets/js/inspector.js"></script>
</body>
</html>
