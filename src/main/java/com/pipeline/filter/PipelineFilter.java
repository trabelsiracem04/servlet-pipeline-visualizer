package com.pipeline.filter;

import com.pipeline.util.PipelineHelper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtre transversal : configure l'encodage UTF-8, incrémente le compteur global
 * (portée Application) et transmet la trace du saut #1 après une redirection 302.
 */
@WebFilter(urlPatterns = {"/app", "/dashboard", "/scenarios", "/certifications"})
public class PipelineFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        httpReq.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        httpReq.setAttribute(PipelineHelper.FILTER_TIME_ATTR, PipelineHelper.now());

        // Compteur global en portée Application (synchronisé pour la sûreté des threads)
        ServletContext context = httpReq.getServletContext();
        synchronized (context) {
            Integer current = (Integer) context.getAttribute(PipelineHelper.REQUEST_COUNT_ATTR);
            context.setAttribute(PipelineHelper.REQUEST_COUNT_ATTR, (current == null ? 0 : current) + 1);
        }

        // Récupérer la trace précédente si cette requête fait suite à un sendRedirect (302)
        HttpSession session = httpReq.getSession(false);
        if (session != null && session.getAttribute(PipelineHelper.REDIRECT_TRACE_ATTR) != null) {
            httpReq.setAttribute(
                    PipelineHelper.PREVIOUS_TRACE_ATTR,
                    session.getAttribute(PipelineHelper.REDIRECT_TRACE_ATTR)
            );
            session.removeAttribute(PipelineHelper.REDIRECT_TRACE_ATTR);
        }

        chain.doFilter(request, response);
    }
}
