package com.pipeline.controller;

import com.pipeline.dao.CertificationDAO;
import com.pipeline.model.Certification;
import com.pipeline.util.PipelineHelper;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Contrôleur principal affichant le panneau (Volet A + Volet B + Inspecteur 6 étapes).
 */
@WebServlet(
        name = "DashboardServlet",
        urlPatterns = {"/app", "/dashboard"},
        initParams = {
                @WebInitParam(name = "defaultLimit", value = "20")
        }
)
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private String defaultLimit;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.defaultLimit = config.getInitParameter("defaultLimit");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("appTitle", getServletContext().getInitParameter("app.title"));
        request.setAttribute("defaultLimit", defaultLimit);

        String sqlSummary = loadCertifications(request, getServletContext());
        String from = request.getParameter("from");
        String crud = request.getParameter("crud");
        String label = from != null
                ? "Requête #2 (GET après Redirect)"
                : (crud != null ? "Requête #2 (GET après CRUD " + crud + ")" : "Affichage du tableau de bord");

        PipelineHelper.recordTrace(
                request,
                this,
                label,
                "FORWARD",
                "Certifications chargées et préparées pour la vue",
                sqlSummary,
                "Transfert interne vers dashboard.jsp (RequestDispatcher.forward)"
        );

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    /**
     * Charge la liste des certifications pour la vue sans bloquer Volet A si MySQL est arrêté.
     */
    public static String loadCertifications(HttpServletRequest request, ServletContext context) {
        try {
            List<Certification> list = new CertificationDAO(context).findAll();
            request.setAttribute("certifications", list);
            return "SELECT * FROM certifications (" + list.size() + " ligne(s))";
        } catch (SQLException e) {
            request.setAttribute("certifications", Collections.emptyList());
            request.setAttribute("dbError", "MySQL non joignable : " + e.getMessage());
            return "Erreur MySQL : " + e.getMessage();
        }
    }
}
