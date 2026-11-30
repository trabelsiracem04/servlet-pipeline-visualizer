package com.pipeline.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * JavaBean représentant une certification obtenue par un étudiant (Volet B - CRUD).
 */
public class Certification implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String studentName;
    private String title;
    private String issuer;
    private LocalDate obtainedDate;
    private String credentialCode;

    public Certification() {
    }

    public Certification(int id, String studentName, String title, String issuer,
                         LocalDate obtainedDate, String credentialCode) {
        this.id = id;
        this.studentName = studentName;
        this.title = title;
        this.issuer = issuer;
        this.obtainedDate = obtainedDate;
        this.credentialCode = credentialCode;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public LocalDate getObtainedDate() {
        return obtainedDate;
    }

    public void setObtainedDate(LocalDate obtainedDate) {
        this.obtainedDate = obtainedDate;
    }

    public String getCredentialCode() {
        return credentialCode;
    }

    public void setCredentialCode(String credentialCode) {
        this.credentialCode = credentialCode;
    }
}
