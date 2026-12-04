package com.pipeline.repository;

import com.pipeline.model.Certification;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Accès simple à MySQL avec JDBC et PreparedStatement. */
public class CertificationRepository {
    private final String url = System.getProperty("db.url", "jdbc:mysql://localhost:3306/servlet_pipeline_db?serverTimezone=UTC&characterEncoding=UTF-8");
    private final String user = System.getProperty("db.user", "root");
    private final String password = System.getProperty("db.password", "");

    private Connection connect() throws SQLException { return DriverManager.getConnection(url, user, password); }

    public List<Certification> findAll() throws SQLException {
        List<Certification> rows = new ArrayList<>();
        String sql = "SELECT id, student_name, title, issuer, obtained_date, credential_code FROM certifications ORDER BY obtained_date DESC, id DESC";
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql); ResultSet r = s.executeQuery()) {
            while (r.next()) rows.add(new Certification(r.getInt("id"), r.getString("student_name"), r.getString("title"),
                    r.getString("issuer"), r.getDate("obtained_date").toLocalDate(), r.getString("credential_code")));
        }
        return rows;
    }

    public void save(Certification value) throws SQLException {
        String sql = value.getId() == 0
                ? "INSERT INTO certifications (student_name,title,issuer,obtained_date,credential_code) VALUES (?,?,?,?,?)"
                : "UPDATE certifications SET student_name=?,title=?,issuer=?,obtained_date=?,credential_code=? WHERE id=?";
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, value.getStudentName()); s.setString(2, value.getTitle()); s.setString(3, value.getIssuer());
            s.setDate(4, Date.valueOf(value.getObtainedDate())); s.setString(5, value.getCredentialCode());
            if (value.getId() != 0) s.setInt(6, value.getId());
            s.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = connect(); PreparedStatement s = c.prepareStatement("DELETE FROM certifications WHERE id=?")) {
            s.setInt(1, id); s.executeUpdate();
        }
    }
}
