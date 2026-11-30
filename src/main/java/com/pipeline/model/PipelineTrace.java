package com.pipeline.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Trace complète d'une requête HTTP dans le pipeline (et du 1er saut lors d'un Redirect 302).
 */
public class PipelineTrace implements Serializable {
    private static final long serialVersionUID = 1L;

    private String traceId;
    private String scenarioLabel;
    private String httpMethod;
    private String requestUri;
    private String navigationMode; // FORWARD ou REDIRECT
    private String threadName;
    private String servletClassName;
    private String servletIdentityHash;
    private String sessionId;
    private long startNanos;
    private long durationMs;
    private String sqlOperation;

    private final Map<String, String> rawParameters = new LinkedHashMap<>();
    private final Map<String, String> servletConfigParams = new LinkedHashMap<>();
    private final Map<String, String> requestAttributes = new LinkedHashMap<>();
    private final Map<String, String> sessionAttributes = new LinkedHashMap<>();
    private final Map<Integer, PipelineStep> orderedSteps = new TreeMap<>();

    // Référence vers la requête initiale (POST) lorsque la trace courante résulte d'un Redirect (GET)
    private PipelineTrace previousHop;

    public void putStep(PipelineStep step) {
        this.orderedSteps.put(step.getStepNumber(), step);
    }

    public PipelineStep getStep(int stepNumber) {
        return this.orderedSteps.get(stepNumber);
    }

    public List<PipelineStep> getSteps() {
        return new ArrayList<>(this.orderedSteps.values());
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getScenarioLabel() {
        return scenarioLabel;
    }

    public void setScenarioLabel(String scenarioLabel) {
        this.scenarioLabel = scenarioLabel;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public String getRequestUri() {
        return requestUri;
    }

    public void setRequestUri(String requestUri) {
        this.requestUri = requestUri;
    }

    public String getNavigationMode() {
        return navigationMode;
    }

    public void setNavigationMode(String navigationMode) {
        this.navigationMode = navigationMode;
    }

    public String getThreadName() {
        return threadName;
    }

    public void setThreadName(String threadName) {
        this.threadName = threadName;
    }

    public String getServletClassName() {
        return servletClassName;
    }

    public void setServletClassName(String servletClassName) {
        this.servletClassName = servletClassName;
    }

    public String getServletIdentityHash() {
        return servletIdentityHash;
    }

    public void setServletIdentityHash(String servletIdentityHash) {
        this.servletIdentityHash = servletIdentityHash;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public long getStartNanos() {
        return startNanos;
    }

    public void setStartNanos(long startNanos) {
        this.startNanos = startNanos;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    public String getSqlOperation() {
        return sqlOperation;
    }

    public void setSqlOperation(String sqlOperation) {
        this.sqlOperation = sqlOperation;
    }

    public Map<String, String> getRawParameters() {
        return rawParameters;
    }

    public Map<String, String> getServletConfigParams() {
        return servletConfigParams;
    }

    public Map<String, String> getRequestAttributes() {
        return requestAttributes;
    }

    public Map<String, String> getSessionAttributes() {
        return sessionAttributes;
    }

    public PipelineTrace getPreviousHop() {
        return previousHop;
    }

    public void setPreviousHop(PipelineTrace previousHop) {
        this.previousHop = previousHop;
    }
}
