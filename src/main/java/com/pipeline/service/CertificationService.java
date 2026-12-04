package com.pipeline.service;

import com.pipeline.model.Certification;
import com.pipeline.repository.CertificationRepository;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CertificationService {
    private final CertificationRepository repository = new CertificationRepository();
    public List<Certification> getAll() throws SQLException { return repository.findAll(); }
    public void save(int id, String student, String title, String issuer, LocalDate date, String code) throws SQLException {
        if (student == null || student.isBlank() || title == null || title.isBlank() || issuer == null || issuer.isBlank()
                || date == null || code == null || code.isBlank()) throw new IllegalArgumentException("Remplissez tous les champs.");
        repository.save(new Certification(id, student.trim(), title.trim(), issuer.trim(), date, code.trim()));
    }
    public void delete(int id) throws SQLException { repository.delete(id); }
}
