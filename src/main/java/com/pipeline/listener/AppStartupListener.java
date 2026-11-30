package com.pipeline.listener;

import com.pipeline.dao.CertificationDAO;
import com.pipeline.util.PipelineTracker;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Initialise les ressources partagées en portée Application (ServletContext) au démarrage de Tomcat.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    public static final String CERTIFICATION_DAO_ATTR = "certificationDAO";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        context.setAttribute(PipelineTracker.GLOBAL_REQUEST_COUNT_ATTR, new AtomicInteger(0));
        context.setAttribute(CERTIFICATION_DAO_ATTR, new CertificationDAO(context));
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        context.removeAttribute(CERTIFICATION_DAO_ATTR);
    }
}
