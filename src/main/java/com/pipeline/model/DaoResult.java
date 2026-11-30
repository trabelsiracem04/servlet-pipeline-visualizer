package com.pipeline.model;

/**
 * Enveloppe générique retournée par la couche DAO pour transporter les données métier
 * ainsi que la trace SQL destinée à l'étape 5 de l'inspecteur (sans coupler le DAO à HTTP).
 */
public class DaoResult<T> {

    private final T data;
    private final String operationType; // SELECT, INSERT, UPDATE, DELETE
    private final String sqlPreview;
    private final int rowCount;

    public DaoResult(T data, String operationType, String sqlPreview, int rowCount) {
        this.data = data;
        this.operationType = operationType;
        this.sqlPreview = sqlPreview;
        this.rowCount = rowCount;
    }

    public T getData() {
        return data;
    }

    public String getOperationType() {
        return operationType;
    }

    public String getSqlPreview() {
        return sqlPreview;
    }

    public int getRowCount() {
        return rowCount;
    }
}
