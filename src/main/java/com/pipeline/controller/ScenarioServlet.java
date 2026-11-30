package com.pipeline.controller;

import com.pipeline.util.PipelineTracker;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Contrôleur du Volet A : scénarios comparatifs GET, POST, Forward et Redirect + Session.
 */
@WebServlet(
        name = "ScenarioServlet",
        urlPatterns = {"/scenarios"},
        initParams = {
                @WebInitParam(name = "defaultDemoStudent", value = "Omar Drira")
        }
)
public class ScenarioServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private String defaultDemoStudent;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.defaultDemoStudent = config.getInitParameter("defaultDemoStudent");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String student = resolveStudent(request);
        PipelineTracker.recordServletDispatch(request, this, "Volet A — Scénario GET (" + action + ")");

        request.setAttribute("demoResult", "Requête GET exécutée pour " + student + " (paramètre visible dans l'URL)");
        PipelineTracker.recordControllerState(request, "Paramètre GET extrait et attribut Request ajouté");
        PipelineTracker.recordDaoSkipped(request, "Scénario Volet A (GET) : aucun accès BDD requis");
        DashboardSupport.populateDashboardData(request, getServletContext(), false);

        PipelineTracker.finishWithForward(request, response, "/WEB-INF/views/dashboard.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String student = resolveStudent(request);
        PipelineTracker.recordServletDispatch(request, this, "Volet A — Scénario POST (" + action + ")");

        if ("redirect".equals(action)) {
            request.setAttribute("tempRequestNote", "Attribut temporaire (perdu au 302)");
            HttpSession session = request.getSession(true);
            session.setAttribute("sessionStudent", student);

            PipelineTracker.recordControllerState(request, "Attribut Request temporaire + Session persistante créés");
            PipelineTracker.recordDaoSkipped(request, "Scénario Redirect : aucune requête SQL exécutée");
            PipelineTracker.finishWithRedirect(request, response, request.getContextPath() + "/app?from=redirect");
            return;
        }

        // Scénarios "post" et "forward"
        request.setAttribute("demoResult", "Scénario POST/" + action + " exécuté pour " + student + " (1 requête HTTP)");
        request.setAttribute("forwardedNote", "Attribut conservé côté serveur via RequestDispatcher.forward()");
        PipelineTracker.recordControllerState(request, "Données POST encapsulées + attributs Forward préparés");
        PipelineTracker.recordDaoSkipped(request, "Scénario Volet A (" + action + ") : aucun accès BDD requis");
        DashboardSupport.populateDashboardData(request, getServletContext(), false);

        PipelineTracker.finishWithForward(request, response, "/WEB-INF/views/dashboard.jsp");
    }

    private String resolveStudent(HttpServletRequest request) {
        String student = request.getParameter("student");
        return (student != null && !student.isBlank()) ? student.trim() : defaultDemoStudent;
    }
}
