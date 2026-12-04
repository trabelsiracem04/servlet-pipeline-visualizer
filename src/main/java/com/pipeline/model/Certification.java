package com.pipeline.model;

import java.time.LocalDate;

/** Données d'une certification. Niveau débutant : attributs privés et getters. */
public class Certification {
    private final int id;
    private final String studentName;
    private final String title;
    private final String issuer;
    private final LocalDate obtainedDate;
    private final String credentialCode;

    public Certification(int id, String studentName, String title, String issuer, LocalDate obtainedDate, String credentialCode) {
        this.id = id; this.studentName = studentName; this.title = title; this.issuer = issuer;
        this.obtainedDate = obtainedDate; this.credentialCode = credentialCode;
    }
    public int getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getTitle() { return title; }
    public String getIssuer() { return issuer; }
    public LocalDate getObtainedDate() { return obtainedDate; }
    public String getCredentialCode() { return credentialCode; }
}
