package com.pipeline.controller;

import com.pipeline.dao.CertificationDAO;
import com.pipeline.model.Certification;
import com.pipeline.model.DaoResult;
import com.pipeline.util.PipelineTracker;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Contrôleur du Volet B : opérations CRUD sur les certifications d'un étudiant.
 */
@WebServlet(name = "CertificationServlet", urlPatterns = {"/certifications"})
public class CertificationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        PipelineTracker.recordServletDispatch(request, this, "Volet B — Read (" + action + ")");

        CertificationDAO dao = DashboardSupport.getDao(getServletContext());

        if ("detail".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                DaoResult<Optional<Certification>> result = dao.findById(id);
                result.getData().ifPresent(cert -> request.setAttribute("certification", cert));
                PipelineTracker.recordDaoStep(request, result);
                PipelineTracker.recordControllerState(request, "Certification #" + id + " chargée pour la vue détail");
            } catch (NumberFormatException | SQLException e) {
                request.setAttribute("dbError", "Impossible de charger le détail : " + e.getMessage());
                PipelineTracker.recordDaoSkipped(request, "Échec lecture détail : " + e.getMessage());
            }
            PipelineTracker.finishWithForward(request, response, "/WEB-INF/views/certification-detail.jsp");
            return;
        }

        DashboardSupport.populateDashboardData(request, getServletContext(), true);
        PipelineTracker.recordControllerState(request, "Liste CRUD complète transmise par Forward");
        PipelineTracker.finishWithForward(request, response, "/WEB-INF/views/dashboard.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        PipelineTracker.recordServletDispatch(request, this, "Volet B — Write (" + action + ")");

        // TODO (Membre 6) : appeler dao.insert / dao.update / dao.delete selon action et enregistrer PipelineTracker.recordDaoStep
        PipelineTracker.recordControllerState(request, "Opération CRUD '" + action + "' prête pour persistance");
        PipelineTracker.recordDaoSkipped(request, "Stub CRUD (" + action + ") — à relier aux requêtes SQL MySQL");

        // Post/Redirect/Get en conservant la trace du saut POST en session
        PipelineTracker.finishWithRedirect(request, response, request.getContextPath() + "/app?crud=" + action);
    }
}
