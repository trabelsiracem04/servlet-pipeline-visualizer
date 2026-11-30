package com.pipeline.filter;

import com.pipeline.model.PipelineTrace;
import com.pipeline.util.PipelineTracker;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Filtre transversal mappé uniquement sur les contrôleurs applicatifs (évite /favicon.ico et /assets/).
 * Démontre : encodage UTF-8, chaîne de filtres (chain.doFilter) et compteur en portée Application.
 */
@WebFilter(urlPatterns = {"/app", "/dashboard", "/scenarios", "/certifications"})
public class PipelineFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        ServletContext context = filterConfig.getServletContext();
        if (context.getAttribute(PipelineTracker.GLOBAL_REQUEST_COUNT_ATTR) == null) {
            context.setAttribute(PipelineTracker.GLOBAL_REQUEST_COUNT_ATTR, new AtomicInteger(0));
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        httpReq.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        ServletContext context = httpReq.getServletContext();
        AtomicInteger counter = (AtomicInteger) context.getAttribute(PipelineTracker.GLOBAL_REQUEST_COUNT_ATTR);
        int requestNumber = counter != null ? counter.incrementAndGet() : 0;

        PipelineTrace trace = PipelineTracker.startTrace(httpReq);
        PipelineTracker.recordFilterStep(httpReq, requestNumber);

        // Rattacher le 1er saut (POST avant 302) au 2e saut (GET après Redirect)
        HttpSession session = httpReq.getSession(false);
        if (session != null && session.getAttribute(PipelineTracker.PENDING_REDIRECT_TRACE_ATTR) != null) {
            PipelineTrace previous = (PipelineTrace) session.getAttribute(PipelineTracker.PENDING_REDIRECT_TRACE_ATTR);
            trace.setPreviousHop(previous);
            session.removeAttribute(PipelineTracker.PENDING_REDIRECT_TRACE_ATTR);
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Libération éventuelle des ressources du filtre
    }
}
