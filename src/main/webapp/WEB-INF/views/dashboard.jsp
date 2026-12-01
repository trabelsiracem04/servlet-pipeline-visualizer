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
        <p class="subtitle">2IDSD2 – Groupe 3 • Tomcat 10.1 • Servlets • Filter • Sessions • JSP • MVC • JDBC/DAO</p>
    </div>
    <div class="badge-group">
        <span class="badge">Session ID : <code>${pageContext.session.id}</code></span>
        <span class="badge">Requêtes (Application) : <strong>${applicationScope.globalRequestCount}</strong></span>
        <c:if test="${not empty defaultLimit}">
            <span class="badge">ServletConfig max : <strong>${defaultLimit}</strong></span>
        </c:if>
    </div>
</header>

<div class="flash-container">
    <c:if test="${not empty sessionScope.flashMessage}">
        <div class="notice success">${sessionScope.flashMessage}</div>
        <c:remove var="flashMessage" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="notice warn">${sessionScope.flashError}</div>
        <c:remove var="flashError" scope="session"/>
    </c:if>
</div>

<main class="main-split">
    <div class="left-column">
        <!-- Volet A : Scénarios de démonstration -->
        <section class="card" id="volet-a">
            <h2>Volet A — Scénarios de démonstration</h2>
            <p class="muted">Comparez en un clic GET, POST, Forward et Redirect + Session.</p>

            <div class="scenario-grid">
                <form method="get" action="${pageContext.request.contextPath}/scenarios" class="inline-form">
                    <input type="hidden" name="action" value="get">
                    <input type="text" name="student" value="Omar Drira" placeholder="Nom étudiant" required>
                    <button type="submit" class="btn primary">1. Tester GET</button>
                </form>

                <form method="post" action="${pageContext.request.contextPath}/scenarios" class="inline-form">
                    <input type="hidden" name="action" value="post">
                    <input type="text" name="student" value="Omar Drira" placeholder="Nom étudiant" required>
                    <button type="submit" class="btn primary">2. Tester POST</button>
                </form>

                <form method="post" action="${pageContext.request.contextPath}/scenarios">
                    <input type="hidden" name="action" value="forward">
                    <input type="hidden" name="student" value="Omar Drira">
                    <button type="submit" class="btn secondary">3. Tester Forward (1 req)</button>
                </form>

                <form method="post" action="${pageContext.request.contextPath}/scenarios">
                    <input type="hidden" name="action" value="redirect">
                    <input type="hidden" name="student" value="Omar Drira">
                    <button type="submit" class="btn accent">4. Tester Redirect + Session (2 req)</button>
                </form>
            </div>

            <c:if test="${not empty demoResult}">
                <div class="notice info">${demoResult}</div>
            </c:if>
            <c:if test="${not empty forwardedNote}">
                <div class="notice success">${forwardedNote}</div>
            </c:if>
        </section>

        <!-- Volet B : Gestion CRUD des certifications -->
        <section class="card" id="volet-b">
            <h2>Volet B — Certifications d'un étudiant (CRUD MySQL)</h2>

            <c:if test="${not empty dbError}">
                <div class="notice warn">${dbError}</div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/certifications" class="crud-form">
                <input type="hidden" name="action" value="create">
                <div class="form-grid">
                    <input type="text" name="studentName" placeholder="Étudiant (ex: Omar Drira)" required>
                    <input type="text" name="title" placeholder="Titre de la certification" required>
                    <input type="text" name="issuer" placeholder="Organisme (ex: Oracle, AWS)" required>
                    <input type="date" name="obtainedDate" required>
                    <input type="text" name="credentialCode" placeholder="Code (ex: OCA-2026-01)" required>
                    <button type="submit" class="btn primary">+ Ajouter (POST → Redirect)</button>
                </div>
            </form>

            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Étudiant</th>
                        <th>Certification</th>
                        <th>Organisme</th>
                        <th>Date</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty certifications}">
                            <tr>
                                <td colspan="6" class="muted center">Aucune certification trouvée (vérifiez MySQL / schema.sql).</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="cert" items="${certifications}">
                                <tr>
                                    <td>#${cert.id}</td>
                                    <td>${cert.studentName}</td>
                                    <td>
                                        <strong>${cert.title}</strong><br>
                                        <small class="muted">${cert.credentialCode}</small>
                                    </td>
                                    <td>${cert.issuer}</td>
                                    <td>${cert.obtainedDate}</td>
                                    <td class="actions-cell">
                                        <a class="btn small secondary"
                                           href="${pageContext.request.contextPath}/certifications?action=detail&amp;id=${cert.id}">
                                            Modifier
                                        </a>
                                        <form method="post" action="${pageContext.request.contextPath}/certifications" class="inline">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${cert.id}">
                                            <button type="submit" class="btn small danger">Supprimer</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    </tbody>
                </table>
            </div>
        </section>
    </div>

    <!-- Colonne droite : Inspecteur du Pipeline en 6 étapes -->
    <div class="right-column">
        <%@ include file="/WEB-INF/views/fragments/pipeline-inspector.jspf" %>
    </div>
</main>

<script src="${pageContext.request.contextPath}/assets/js/inspector.js"></script>
</body>
</html>
