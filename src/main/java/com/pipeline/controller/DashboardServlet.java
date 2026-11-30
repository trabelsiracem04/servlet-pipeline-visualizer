package com.pipeline.controller;

import com.pipeline.util.PipelineTracker;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Contrôleur principal affichant le panneau de contrôle (Volet A + Volet B + Inspecteur).
 * Illustre l'utilisation de ServletConfig (@WebInitParam) et ServletContext.
 */
@WebServlet(
        name = "DashboardServlet",
        urlPatterns = {"/app", "/dashboard"},
        initParams = {
                @WebInitParam(name = "maxRecentTraces", value = "10")
        }
)
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private int maxRecentTraces;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        String limitParam = config.getInitParameter("maxRecentTraces");
        this.maxRecentTraces = limitParam != null ? Integer.parseInt(limitParam) : 10;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PipelineTracker.recordServletDispatch(request, this, "Chargement du tableau de bord");

        request.setAttribute("maxRecentTraces", maxRecentTraces);
        DashboardSupport.populateDashboardData(request, getServletContext(), true);
        PipelineTracker.recordControllerState(request, "Liste des certifications et paramètres préparés pour la vue");

        PipelineTracker.finishWithForward(request, response, "/WEB-INF/views/dashboard.jsp");
    }
}
