package com.pipeline.controller;

import com.pipeline.dao.CertificationDAO;
import com.pipeline.model.Certification;
import com.pipeline.model.PipelineTrace;
import com.pipeline.util.PipelineHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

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
        CertificationDAO dao = new CertificationDAO(getServletContext());

        if ("detail".equals(action)) {
            String sqlSummary;
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Certification cert = dao.findById(id);
                request.setAttribute("certification", cert);
                sqlSummary = cert != null
                        ? "SELECT * FROM certifications WHERE id = " + id + " (trouvée)"
                        : "SELECT * FROM certifications WHERE id = " + id + " (introuvable)";
            } catch (NumberFormatException | SQLException e) {
                request.setAttribute("dbError", "Impossible de charger la certification : " + e.getMessage());
                sqlSummary = "Erreur SQL : " + e.getMessage();
            }

            PipelineHelper.recordTrace(
                    request,
                    this,
                    "Volet B — Read Détail (GET + Forward)",
                    "FORWARD",
                    "Certification chargée en attribut Request",
                    sqlSummary,
                    "Forward vers certification-detail.jsp"
            );
            request.getRequestDispatcher("/WEB-INF/views/certification-detail.jsp").forward(request, response);
            return;
        }

        String sqlSummary = DashboardServlet.loadCertifications(request, getServletContext());
        PipelineHelper.recordTrace(
                request,
                this,
                "Volet B — Read Liste (GET + Forward)",
                "FORWARD",
                "Liste des certifications placée dans Request scope",
                sqlSummary,
                "Forward vers dashboard.jsp"
        );
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        CertificationDAO dao = new CertificationDAO(getServletContext());
        HttpSession session = request.getSession(true);

        String sqlSummary;
        try {
            if ("create".equals(action)) {
                Certification cert = readFromRequest(request, false);
                dao.insert(cert);
                session.setAttribute("flashMessage", "Certification ajoutée pour " + cert.getStudentName() + ".");
                sqlSummary = "INSERT INTO certifications (student='" + cert.getStudentName()
                        + "', title='" + cert.getTitle() + "')";
            } else if ("update".equals(action)) {
                Certification cert = readFromRequest(request, true);
                dao.update(cert);
                session.setAttribute("flashMessage", "Certification #" + cert.getId() + " mise à jour.");
                sqlSummary = "UPDATE certifications SET ... WHERE id = " + cert.getId();
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                dao.delete(id);
                session.setAttribute("flashMessage", "Certification #" + id + " supprimée.");
                sqlSummary = "DELETE FROM certifications WHERE id = " + id;
            } else {
                sqlSummary = "Action inconnue : " + action;
            }
        } catch (SQLException | IllegalArgumentException e) {
            session.setAttribute("flashError", "Erreur CRUD (" + action + ") : " + e.getMessage());
            sqlSummary = "Erreur lors de l'opération " + action + " : " + e.getMessage();
        }

        // Post/Redirect/Get : mémorise la trace du POST en session avant la redirection 302
        PipelineTrace trace = PipelineHelper.recordTrace(
                request,
                this,
                "Volet B — " + action + " (Requête #1 POST)",
                "REDIRECT",
                "Action CRUD exécutée puis message flash stocké en HttpSession",
                sqlSummary,
                "Post/Redirect/Get (302) vers /app?crud=" + action
        );
        session.setAttribute(PipelineHelper.REDIRECT_TRACE_ATTR, trace);

        response.sendRedirect(request.getContextPath() + "/app?crud=" + action);
    }

    private Certification readFromRequest(HttpServletRequest request, boolean includeId) {
        Certification cert = new Certification();
        if (includeId) {
            cert.setId(Integer.parseInt(request.getParameter("id")));
        }
        cert.setStudentName(requireParam(request, "studentName"));
        cert.setTitle(requireParam(request, "title"));
        cert.setIssuer(requireParam(request, "issuer"));
        cert.setObtainedDate(LocalDate.parse(requireParam(request, "obtainedDate")));
        cert.setCredentialCode(requireParam(request, "credentialCode"));
        return cert;
    }

    private String requireParam(HttpServletRequest request, String name) {
        String val = request.getParameter(name);
        if (val == null || val.isBlank()) {
            throw new IllegalArgumentException("Champ requis manquant : " + name);
        }
        return val.trim();
    }
}
