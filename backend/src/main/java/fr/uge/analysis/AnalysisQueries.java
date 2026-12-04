package fr.uge.analysis;

import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Objects;

@Singleton
public class AnalysisQueries {
    private final DataSource dataSource;

    public AnalysisQueries(DataSource dataSource){
        Objects.requireNonNull(dataSource);
        this.dataSource = dataSource;
        super();
    }

    @Transactional
    public int insertAnalysis(String tool, int reviewId) throws SQLException {
        Objects.requireNonNull(tool);
        try(var conn = dataSource.getConnection()){
            var stmt = conn.prepareStatement("""
            INSERT INTO ANALYSIS (tool, status, review_id) VALUES (?, 'RUNNING', ?) RETURNING id
    """);
            stmt.setString(1, tool);
            stmt.setInt(2, reviewId);
            var res = stmt.executeQuery();
            res.next();
            return res.getInt("id");
        }
    }

    @Transactional
    public void updateAnalysis(int id, String status, String result) throws SQLException {
        Objects.requireNonNull(status);
        Objects.requireNonNull(result);

        try( var conn = dataSource.getConnection()){
            var stmt = conn.prepareStatement("""
            UPDATE  ANALYSIS SET status = ?, result = ? WHERE id = ?
        """);
            stmt.setString(1,status);
            stmt.setString(2,result);
            stmt.setInt(3, id);
            stmt.executeUpdate();
        }
    }

}
