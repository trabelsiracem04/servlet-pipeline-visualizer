package com.pipeline.util;

import com.pipeline.model.PipelineStep;
import com.pipeline.model.PipelineTrace;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Set;

/**
 * Helper simple construisant dans l'ordre (1 à 6) la trace d'exécution d'une requête.
 */
public final class PipelineHelper {

    public static final String TRACE_ATTR = "pipelineTrace";
    public static final String REDIRECT_TRACE_ATTR = "redirectTrace";
    public static final String PREVIOUS_TRACE_ATTR = "previousTrace";
    public static final String FILTER_TIME_ATTR = "filterTimestamp";
    public static final String REQUEST_COUNT_ATTR = "globalRequestCount";

    private static final Set<String> INTERNAL_REQ_ATTRS = Set.of(
            TRACE_ATTR, PREVIOUS_TRACE_ATTR, FILTER_TIME_ATTR
    );
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private PipelineHelper() {
    }

    public static String now() {
        return LocalTime.now().format(TIME_FMT);
    }

    /**
     * Construit les 6 étapes du pipeline dans l'ordre chronologique et place la trace dans request.
     */
    public static PipelineTrace recordTrace(
            HttpServletRequest request,
            HttpServlet servlet,
            String scenarioLabel,
            String navigationMode,
            String controllerSummary,
            String sqlSummary,
            String navigationSummary) {

        PipelineTrace trace = new PipelineTrace();
        trace.setScenarioLabel(scenarioLabel);
        trace.setHttpMethod(request.getMethod());
        trace.setRequestUri(request.getRequestURI());
        trace.setNavigationMode(navigationMode);
        trace.setThreadName(Thread.currentThread().getName());
        trace.setServletClassName(servlet.getClass().getSimpleName());
        trace.setServletIdentityHash("0x" + Integer.toHexString(System.identityHashCode(servlet)));
        trace.setSqlOperation(sqlSummary);

        // Rattacher la requête #1 si on arrive juste après un Redirect 302
        Object prev = request.getAttribute(PREVIOUS_TRACE_ATTR);
        if (prev instanceof PipelineTrace) {
            trace.setPreviousTrace((PipelineTrace) prev);
        }

        request.getParameterMap().forEach((k, v) -> trace.getRawParameters().put(k, Arrays.toString(v)));
        copyServletConfig(servlet.getServletConfig(), trace);
        copyRequestAttributes(request, trace);
        copySessionAttributes(request, trace);

        String filterTime = (String) request.getAttribute(FILTER_TIME_ATTR);
        Object globalCount = request.getServletContext().getAttribute(REQUEST_COUNT_ATTR);

        // Étape 1 : Navigateur Client
        PipelineStep step1 = new PipelineStep(1, "Émission", "Navigateur Client",
                "Requête " + trace.getHttpMethod() + " vers " + trace.getRequestUri());
        step1.setTimestamp(filterTime != null ? filterTime : now());
        step1.addDetail("Méthode HTTP", trace.getHttpMethod());
        step1.addDetail("QueryString", request.getQueryString() != null ? request.getQueryString() : "(aucune)");
        trace.addStep(step1);

        // Étape 2 : Conteneur Tomcat (Singleton + Thread)
        PipelineStep step2 = new PipelineStep(2, "Réception & Routage", "Conteneur Web (Tomcat)",
                "Instance Singleton " + trace.getServletClassName() + " (" + trace.getServletIdentityHash()
                        + ") sur Thread " + trace.getThreadName());
        step2.setTimestamp(now());
        step2.addDetail("Instance Servlet (hash)", trace.getServletIdentityHash());
        step2.addDetail("Thread Tomcat", trace.getThreadName());
        trace.addStep(step2);

        // Étape 3 : Filtre
        PipelineStep step3 = new PipelineStep(3, "Pré-traitement", "PipelineFilter",
                "Encodage UTF-8 configuré • Requête globale #" + (globalCount != null ? globalCount : 1));
        step3.setTimestamp(filterTime != null ? filterTime : now());
        step3.addDetail("Encodage", "UTF-8");
        step3.addDetail("Compteur Application", String.valueOf(globalCount));
        trace.addStep(step3);

        // Étape 4 : Servlet & Session HTTP
        PipelineStep step4 = new PipelineStep(4, "Contrôle & État", trace.getServletClassName(), controllerSummary);
        step4.setTimestamp(now());
        step4.addDetail("Paramètres bruts", String.valueOf(trace.getRawParameters().size()));
        step4.addDetail("Attributs Request", String.valueOf(trace.getRequestAttributes().size()));
        step4.addDetail("Session ID", trace.getSessionId());
        trace.addStep(step4);

        // Étape 5 : DAO & Base de données
        PipelineStep step5 = new PipelineStep(5, "Accès aux données", "CertificationDAO & MySQL", sqlSummary);
        step5.setTimestamp(now());
        step5.addDetail("Opération SQL", sqlSummary);
        trace.addStep(step5);

        // Étape 6 : Navigation & Rendu
        PipelineStep step6 = new PipelineStep(6, "Navigation & Rendu",
                "REDIRECT".equals(navigationMode) ? "sendRedirect (302)" : "RequestDispatcher.forward()",
                navigationSummary);
        step6.setTimestamp(now());
        step6.addDetail("Mode", navigationMode);
        trace.addStep(step6);

        request.setAttribute(TRACE_ATTR, trace);
        return trace;
    }

    private static void copyServletConfig(ServletConfig config, PipelineTrace trace) {
        if (config == null) return;
        Enumeration<String> names = config.getInitParameterNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            trace.getServletConfigParams().put(name, config.getInitParameter(name));
        }
    }

    private static void copyRequestAttributes(HttpServletRequest request, PipelineTrace trace) {
        Enumeration<String> names = request.getAttributeNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (!INTERNAL_REQ_ATTRS.contains(name) && !name.startsWith("jakarta.")) {
                trace.getRequestAttributes().put(name, String.valueOf(request.getAttribute(name)));
            }
        }
    }

    private static void copySessionAttributes(HttpServletRequest request, PipelineTrace trace) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            trace.setSessionId("Aucune session active");
            return;
        }
        trace.setSessionId(session.getId());
        Enumeration<String> names = session.getAttributeNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (!REDIRECT_TRACE_ATTR.equals(name)) {
                trace.getSessionAttributes().put(name, String.valueOf(session.getAttribute(name)));
            }
        }
    }
}
