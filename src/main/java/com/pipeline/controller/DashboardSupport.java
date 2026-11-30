package com.pipeline.controller;

import com.pipeline.dao.CertificationDAO;
import com.pipeline.listener.AppStartupListener;
import com.pipeline.model.Certification;
import com.pipeline.model.DaoResult;
import com.pipeline.util.PipelineTracker;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Helper partagé entre contrôleurs pour alimenter les vues sans dupliquer les appels DAO.
 */
final class DashboardSupport {

    private DashboardSupport() {
    }

    static CertificationDAO getDao(ServletContext context) {
        Object attr = context.getAttribute(AppStartupListener.CERTIFICATION_DAO_ATTR);
        if (attr instanceof CertificationDAO) {
            return (CertificationDAO) attr;
        }
        return new CertificationDAO(context);
    }

    static void populateDashboardData(HttpServletRequest request, ServletContext context, boolean recordDaoStep) {
        request.setAttribute("appTitle", context.getInitParameter("app.title"));
        CertificationDAO dao = getDao(context);

        try {
            DaoResult<List<Certification>> result = dao.findAll();
            request.setAttribute("certifications", result.getData());
            if (recordDaoStep) {
                PipelineTracker.recordDaoStep(request, result);
            }
        } catch (SQLException e) {
            request.setAttribute("certifications", Collections.emptyList());
            request.setAttribute("dbError", "Connexion MySQL non configurée : " + e.getMessage());
            if (recordDaoStep) {
                PipelineTracker.recordDaoSkipped(request, "Erreur MySQL : " + e.getMessage());
            }
        }
    }
}
