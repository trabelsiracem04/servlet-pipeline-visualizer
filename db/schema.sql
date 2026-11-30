-- =============================================================================
-- Base de données pour le Volet B : Gestion CRUD des certifications d'un étudiant
-- Visualiseur Interactif du Pipeline des Servlets Java EE (2IDSD2 - Groupe 3)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS servlet_pipeline_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE servlet_pipeline_db;

CREATE TABLE IF NOT EXISTS certifications (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_name    VARCHAR(100) NOT NULL,
    title           VARCHAR(150) NOT NULL,
    issuer          VARCHAR(120) NOT NULL,
    obtained_date   DATE         NOT NULL,
    credential_code VARCHAR(80)  NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Données d'exemple initiales pour la démonstration
INSERT INTO certifications (student_name, title, issuer, obtained_date, credential_code) VALUES
    ('Omar Drira',      'Oracle Certified Associate, Java SE',      'Oracle',    '2026-03-15', 'OCA-JAVA-2026-01'),
    ('Ouissal Sarkouh', 'AWS Certified Cloud Practitioner',         'Amazon',    '2026-04-10', 'AWS-CCP-2026-02'),
    ('Farah Trabelsi',  'Jakarta EE Web Profile Developer',         'Eclipse',   '2026-05-02', 'JEE-WP-2026-03'),
    ('Racem Trabelsi',  'MySQL Implementation Associate',           'Oracle',    '2026-05-20', 'MYSQL-2026-04');
