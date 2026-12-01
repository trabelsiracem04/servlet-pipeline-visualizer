package com.pipeline.controller;

import com.pipeline.model.PipelineTrace;
import com.pipeline.util.PipelineHelper;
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
 * Contrôleur du Volet A : démontre GET, POST, Forward et Redirect + Session.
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
        String student = resolveStudent(request);
        request.setAttribute("demoResult",
                "Scénario GET : paramètre student='" + student + "' visible directement dans l'URL.");
        DashboardServlet.loadCertifications(request, getServletContext());

        PipelineHelper.recordTrace(
                request,
                this,
                "Volet A — Requête GET",
                "FORWARD",
                "Paramètre GET extrait de l'URL et attribut Request ajouté",
                "Aucune requête SQL (démonstration HTTP GET)",
                "Forward vers dashboard.jsp (URL conservée avec ?action=get&student=...)"
        );

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String student = resolveStudent(request);

        if ("redirect".equals(action)) {
            // Attribut temporaire (sera détruit après le 302)
            request.setAttribute("tempRequestNote", "Attribut Request temporaire (détruit après Redirect 302)");

            // Attribut persistant (conservé dans HttpSession grâce au cookie JSESSIONID)
            HttpSession session = request.getSession(true);
            session.setAttribute("sessionStudent", student);
            session.setAttribute("lastSessionDemo", "Redirect + Session pour " + student);

            PipelineTrace trace = PipelineHelper.recordTrace(
                    request,
                    this,
                    "Volet A — Redirect + Session (Requête #1 POST)",
                    "REDIRECT",
                    "Attribut Request temporaire + attribut HttpSession enregistrés",
                    "Aucune requête SQL (démonstration Redirect + Session)",
                    "sendRedirect(302) vers /app?from=redirect — déclenche une 2e requête GET"
            );
            session.setAttribute(PipelineHelper.REDIRECT_TRACE_ATTR, trace);

            response.sendRedirect(request.getContextPath() + "/app?from=redirect");
            return;
        }

        // Scénarios "post" ou "forward"
        if ("forward".equals(action)) {
            request.setAttribute("demoResult",
                    "Scénario Forward : délégation serveur en 1 seule requête HTTP (URL inchangée : /scenarios).");
            request.setAttribute("forwardedNote",
                    "Cet attribut Request a survécu au transfert interne RequestDispatcher.forward().");
        } else {
            request.setAttribute("demoResult",
                    "Scénario POST : donnée student='" + student + "' envoyée dans le corps HTTP (absente de l'URL).");
        }

        DashboardServlet.loadCertifications(request, getServletContext());

        PipelineHelper.recordTrace(
                request,
                this,
                "Volet A — Scénario " + ("forward".equals(action) ? "Forward" : "POST"),
                "FORWARD",
                "Données POST lues et attributs Request ajoutés pour la vue JSP",
                "Aucune requête SQL (démonstration HTTP POST / Forward)",
                "RequestDispatcher.forward() vers dashboard.jsp (1 requête HTTP)"
        );

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    private String resolveStudent(HttpServletRequest request) {
        String student = request.getParameter("student");
        return (student != null && !student.isBlank()) ? student.trim() : defaultDemoStudent;
    }
}
