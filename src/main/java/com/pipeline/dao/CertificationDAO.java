package com.pipeline.dao;

import com.pipeline.model.Certification;
import jakarta.servlet.ServletContext;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Couche d'accès aux données (Pattern DAO) pour les certifications d'un étudiant (Volet B).
 */
public class CertificationDAO {

    private final ServletContext context;

    public CertificationDAO(ServletContext context) {
        this.context = context;
    }

    public List<Certification> findAll() throws SQLException {
        String sql = "SELECT id, student_name, title, issuer, obtained_date, credential_code "
                + "FROM certifications ORDER BY obtained_date DESC, id DESC";
        List<Certification> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection(context);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Certification findById(int id) throws SQLException {
        String sql = "SELECT id, student_name, title, issuer, obtained_date, credential_code "
                + "FROM certifications WHERE id = ?";

        try (Connection conn = DBConnection.getConnection(context);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void insert(Certification cert) throws SQLException {
        String sql = "INSERT INTO certifications (student_name, title, issuer, obtained_date, credential_code) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection(context);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindCertification(ps, cert);
            ps.executeUpdate();
        }
    }

    public void update(Certification cert) throws SQLException {
        String sql = "UPDATE certifications SET student_name = ?, title = ?, issuer = ?, "
                + "obtained_date = ?, credential_code = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection(context);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindCertification(ps, cert);
            ps.setInt(6, cert.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM certifications WHERE id = ?";

        try (Connection conn = DBConnection.getConnection(context);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bindCertification(PreparedStatement ps, Certification cert) throws SQLException {
        ps.setString(1, cert.getStudentName());
        ps.setString(2, cert.getTitle());
        ps.setString(3, cert.getIssuer());
        ps.setDate(4, Date.valueOf(cert.getObtainedDate()));
        ps.setString(5, cert.getCredentialCode());
    }

    private Certification mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("obtained_date");
        return new Certification(
                rs.getInt("id"),
                rs.getString("student_name"),
                rs.getString("title"),
                rs.getString("issuer"),
                sqlDate != null ? sqlDate.toLocalDate() : null,
                rs.getString("credential_code")
        );
    }
}
