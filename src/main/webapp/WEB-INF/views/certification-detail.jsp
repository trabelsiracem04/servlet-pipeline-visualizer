<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Détail de la certification</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<header class="app-header">
    <div>
        <h1>Détail &amp; Modification (Forward JSP)</h1>
        <p class="subtitle">Certification chargée côté serveur via RequestDispatcher.forward()</p>
    </div>
    <a class="btn secondary" href="${pageContext.request.contextPath}/app">← Retour au tableau de bord</a>
</header>

<main class="main-split">
    <div class="left-column">
        <section class="card">
            <h2>Édition de la certification</h2>

            <c:if test="${not empty dbError}">
                <div class="notice warn">${dbError}</div>
            </c:if>

            <c:choose>
                <c:when test="${not empty certification}">
                    <form method="post" action="${pageContext.request.contextPath}/certifications" class="crud-form">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="id" value="${certification.id}">

                        <div class="form-stack">
                            <label>Étudiant
                                <input type="text" name="studentName" value="${certification.studentName}" required>
                            </label>
                            <label>Titre de la certification
                                <input type="text" name="title" value="${certification.title}" required>
                            </label>
                            <label>Organisme
                                <input type="text" name="issuer" value="${certification.issuer}" required>
                            </label>
                            <label>Date d'obtention
                                <input type="date" name="obtainedDate" value="${certification.obtainedDate}" required>
                            </label>
                            <label>Code justificatif
                                <input type="text" name="credentialCode" value="${certification.credentialCode}" required>
                            </label>
                            <button type="submit" class="btn primary">Enregistrer (POST → Redirect)</button>
                        </div>
                    </form>
                </c:when>
                <c:otherwise>
                    <p class="muted">Certification introuvable.</p>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <div class="right-column">
        <%@ include file="/WEB-INF/views/fragments/pipeline-inspector.jspf" %>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/js/inspector.js"></script>
</body>
</html>
