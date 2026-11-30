package com.pipeline.util;

import com.pipeline.model.DaoResult;
import com.pipeline.model.PipelineStep;
import com.pipeline.model.PipelineTrace;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.UUID;

/**
 * Utilitaire statique sans état (thread-safe) orchestrant la capture des 6 étapes du pipeline.
 */
public final class PipelineTracker {

    public static final String TRACE_ATTR = "pipelineTrace";
    public static final String PENDING_REDIRECT_TRACE_ATTR = "pendingRedirectTrace";
    public static final String GLOBAL_REQUEST_COUNT_ATTR = "globalRequestCount";

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private PipelineTracker() {
    }

    public static PipelineTrace startTrace(HttpServletRequest request) {
        PipelineTrace trace = new PipelineTrace();
        trace.setStartNanos(System.nanoTime());
        trace.setTraceId(UUID.randomUUID().toString().substring(0, 8));
        trace.setHttpMethod(request.getMethod());
        trace.setRequestUri(request.getRequestURI());
        trace.setThreadName(Thread.currentThread().getName());

        HttpSession session = request.getSession(false);
        trace.setSessionId(session != null ? session.getId() : "Aucune session active");

        request.getParameterMap().forEach((key, values) ->
                trace.getRawParameters().put(key, Arrays.toString(values)));

        PipelineStep step1 = new PipelineStep(
                1,
                "Émission",
                "Navigateur Client",
                "Requête " + request.getMethod() + " vers " + request.getRequestURI()
        );
        step1.setTimestamp(now());
        step1.addDetail("Méthode HTTP", request.getMethod());
        step1.addDetail("URI", request.getRequestURI());
        step1.addDetail("QueryString", request.getQueryString() != null ? request.getQueryString() : "(aucune)");
        trace.putStep(step1);

        PipelineStep step2 = new PipelineStep(
                2,
                "Réception & Routage",
                "Conteneur Web (Tomcat)",
                "Thread du pool alloué : " + trace.getThreadName()
        );
        step2.setTimestamp(now());
        step2.addDetail("Thread actif", trace.getThreadName());
        trace.putStep(step2);

        request.setAttribute(TRACE_ATTR, trace);
        return trace;
    }

    public static void recordFilterStep(HttpServletRequest request, int globalRequestNumber) {
        PipelineTrace trace = getTrace(request);
        if (trace == null) {
            return;
        }
        PipelineStep step3 = new PipelineStep(
                3,
                "Pré-traitement",
                "PipelineFilter",
                "Encodage UTF-8 appliqué • Requête globale #" + globalRequestNumber
        );
        step3.setTimestamp(now());
        step3.addDetail("Encodage forcé", "UTF-8");
        step3.addDetail("Compteur Application", String.valueOf(globalRequestNumber));
        trace.putStep(step3);
    }

    public static void recordServletDispatch(HttpServletRequest request, HttpServlet servlet, String scenarioLabel) {
        PipelineTrace trace = getTrace(request);
        if (trace == null) {
            return;
        }
        trace.setScenarioLabel(scenarioLabel);
        trace.setServletClassName(servlet.getClass().getSimpleName());
        trace.setServletIdentityHash("0x" + Integer.toHexString(System.identityHashCode(servlet)));

        ServletConfig config = servlet.getServletConfig();
        if (config != null) {
            Enumeration<String> initNames = config.getInitParameterNames();
            while (initNames.hasMoreElements()) {
                String name = initNames.nextElement();
                trace.getServletConfigParams().put(name, config.getInitParameter(name));
            }
        }

        PipelineStep step2 = trace.getStep(2);
        if (step2 != null) {
            step2.setSummary("Instance Singleton " + trace.getServletClassName() + " (" + trace.getServletIdentityHash()
                    + ") • Thread " + trace.getThreadName());
            step2.addDetail("Servlet cible", trace.getServletClassName());
            step2.addDetail("Hash Singleton", trace.getServletIdentityHash());
        }
    }

    public static void recordControllerState(HttpServletRequest request, String summary) {
        PipelineTrace trace = getTrace(request);
        if (trace == null) {
            return;
        }
        snapshotScopes(request);
        PipelineStep step4 = new PipelineStep(
                4,
                "Contrôle & État",
                trace.getServletClassName() != null ? trace.getServletClassName() : "Servlet",
                summary
        );
        step4.setTimestamp(now());
        step4.addDetail("Paramètres bruts", String.valueOf(trace.getRawParameters().size()));
        step4.addDetail("Attributs Request", String.valueOf(trace.getRequestAttributes().size()));
        step4.addDetail("ID Session", trace.getSessionId());
        trace.putStep(step4);
    }

    public static void recordDaoStep(HttpServletRequest request, DaoResult<?> result) {
        PipelineTrace trace = getTrace(request);
        if (trace == null || result == null) {
            return;
        }
        String opLabel = result.getOperationType() + " (" + result.getRowCount() + " ligne(s))";
        trace.setSqlOperation(opLabel);

        PipelineStep step5 = new PipelineStep(
                5,
                "Accès aux données",
                "CertificationDAO & MySQL",
                opLabel
        );
        step5.setTimestamp(now());
        step5.addDetail("Opération", result.getOperationType());
        step5.addDetail("Requête SQL", result.getSqlPreview());
        step5.addDetail("Lignes affectées / lues", String.valueOf(result.getRowCount()));
        trace.putStep(step5);
    }

    public static void recordDaoSkipped(HttpServletRequest request, String reason) {
        PipelineTrace trace = getTrace(request);
        if (trace == null) {
            return;
        }
        trace.setSqlOperation("Aucune opération SQL");
        PipelineStep step5 = new PipelineStep(
                5,
                "Accès aux données",
                "Couche DAO",
                reason
        );
        step5.setTimestamp(now());
        step5.addDetail("Statut", reason);
        trace.putStep(step5);
    }

    public static void finishWithForward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        PipelineTrace trace = getTrace(request);
        if (trace != null) {
            trace.setNavigationMode("FORWARD");
            PipelineStep step6 = new PipelineStep(
                    6,
                    "Navigation & Rendu",
                    "RequestDispatcher.forward()",
                    "Transfert interne vers " + viewPath + " (1 seule requête HTTP, attributs Request conservés)"
            );
            step6.setTimestamp(now());
            step6.addDetail("Mode", "FORWARD (côté serveur)");
            step6.addDetail("Vue cible", viewPath);
            trace.putStep(step6);

            snapshotScopes(request);
            trace.setDurationMs(elapsedMs(trace));
        }
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    public static void finishWithRedirect(HttpServletRequest request, HttpServletResponse response, String targetUrl)
            throws IOException {
        PipelineTrace trace = getTrace(request);
        if (trace != null) {
            trace.setNavigationMode("REDIRECT");
            PipelineStep step6 = new PipelineStep(
                    6,
                    "Navigation & Rendu",
                    "HttpServletResponse.sendRedirect()",
                    "Réponse 302 vers " + targetUrl + " (2e requête HTTP, attributs Request détruits)"
            );
            step6.setTimestamp(now());
            step6.addDetail("Mode", "REDIRECT 302 (côté client)");
            step6.addDetail("Destination", targetUrl);
            trace.putStep(step6);

            snapshotScopes(request);
            trace.setDurationMs(elapsedMs(trace));

            HttpSession session = request.getSession(true);
            session.setAttribute(PENDING_REDIRECT_TRACE_ATTR, trace);
        }
        response.sendRedirect(targetUrl);
    }

    public static void snapshotScopes(HttpServletRequest request) {
        PipelineTrace trace = getTrace(request);
        if (trace == null) {
            return;
        }
        trace.getRequestAttributes().clear();
        Enumeration<String> reqNames = request.getAttributeNames();
        while (reqNames.hasMoreElements()) {
            String name = reqNames.nextElement();
            if (!TRACE_ATTR.equals(name)) {
                trace.getRequestAttributes().put(name, String.valueOf(request.getAttribute(name)));
            }
        }

        trace.getSessionAttributes().clear();
        HttpSession session = request.getSession(false);
        if (session != null) {
            trace.setSessionId(session.getId());
            Enumeration<String> sesNames = session.getAttributeNames();
            while (sesNames.hasMoreElements()) {
                String name = sesNames.nextElement();
                if (!PENDING_REDIRECT_TRACE_ATTR.equals(name)) {
                    trace.getSessionAttributes().put(name, String.valueOf(session.getAttribute(name)));
                }
            }
        }
    }

    private static PipelineTrace getTrace(HttpServletRequest request) {
        return (PipelineTrace) request.getAttribute(TRACE_ATTR);
    }

    private static long elapsedMs(PipelineTrace trace) {
        return Math.max(0L, (System.nanoTime() - trace.getStartNanos()) / 1_000_000L);
    }

    private static String now() {
        return LocalTime.now().format(TIME_FMT);
    }
}
