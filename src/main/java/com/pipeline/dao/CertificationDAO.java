package com.pipeline.dao;

import com.pipeline.model.Certification;
import com.pipeline.model.DaoResult;
import jakarta.servlet.ServletContext;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Couche d'accès aux données (Pattern DAO) pour les certifications d'un étudiant (Volet B).
 * Retourne des DaoResult<T> afin de garder le DAO indépendant de l'API HTTP tout en alimentant l'étape 5.
 */
public class CertificationDAO {

    private final ServletContext context;

    public CertificationDAO(ServletContext context) {
        this.context = context;
    }

    public DaoResult<List<Certification>> findAll() throws SQLException {
        String sql = "SELECT id, student_name, title, issuer, obtained_date, credential_code "
                + "FROM certifications ORDER BY obtained_date DESC";
        // TODO (Membre 6) : ouvrir Connection via DBConnection.getConnection(context) et exécuter le PreparedStatement
        return new DaoResult<>(Collections.emptyList(), "SELECT", sql, 0);
    }

    public DaoResult<Optional<Certification>> findById(int id) throws SQLException {
        String sql = "SELECT id, student_name, title, issuer, obtained_date, credential_code "
                + "FROM certifications WHERE id = ?";
        // TODO (Membre 6) : exécuter SELECT avec PreparedStatement (setInt(1, id))
        return new DaoResult<>(Optional.empty(), "SELECT", sql + " [id=" + id + "]", 0);
    }

    public DaoResult<Integer> insert(Certification certification) throws SQLException {
        String sql = "INSERT INTO certifications (student_name, title, issuer, obtained_date, credential_code) "
                + "VALUES (?, ?, ?, ?, ?)";
        // TODO (Membre 6) : exécuter INSERT avec Statement.RETURN_GENERATED_KEYS
        return new DaoResult<>(0, "INSERT", sql, 0);
    }

    public DaoResult<Boolean> update(Certification certification) throws SQLException {
        String sql = "UPDATE certifications SET student_name = ?, title = ?, issuer = ?, "
                + "obtained_date = ?, credential_code = ? WHERE id = ?";
        // TODO (Membre 6) : exécuter UPDATE avec PreparedStatement
        return new DaoResult<>(false, "UPDATE", sql, 0);
    }

    public DaoResult<Boolean> delete(int id) throws SQLException {
        String sql = "DELETE FROM certifications WHERE id = ?";
        // TODO (Membre 6) : exécuter DELETE avec PreparedStatement
        return new DaoResult<>(false, "DELETE", sql + " [id=" + id + "]", 0);
    }

    protected ServletContext getContext() {
        return context;
    }
}
