package com.pipeline.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Représente l'état capturé pour l'une des 6 étapes du pipeline d'exécution.
 */
public class PipelineStep implements Serializable {
    private static final long serialVersionUID = 1L;

    private int stepNumber;
    private String stageName;
    private String componentName;
    private String timestamp;
    private String summary;
    private final Map<String, String> details = new LinkedHashMap<>();

    public PipelineStep() {
    }

    public PipelineStep(int stepNumber, String stageName, String componentName, String summary) {
        this.stepNumber = stepNumber;
        this.stageName = stageName;
        this.componentName = componentName;
        this.summary = summary;
    }

    public void addDetail(String key, String value) {
        this.details.put(key, value);
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
