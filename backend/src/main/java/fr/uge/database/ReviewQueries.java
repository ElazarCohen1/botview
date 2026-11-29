package fr.uge.database;

import fr.uge.analysis.model.Analysis;
import fr.uge.analysis.model.AnalysisStatus;
import fr.uge.git.GitProviderType;
import fr.uge.review.model.Review;
import fr.uge.review.model.ReviewStatus;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Singleton
public class ReviewQueries {
  private final DataSource dataSource;


  public ReviewQueries(DataSource datasource) {
    Objects.requireNonNull(datasource);
    this.dataSource = datasource;
    super();
  }

  @Transactional
  public int insertReview(String globalComment, ReviewStatus status, boolean isBlocking, int prId) throws SQLException {
    Objects.requireNonNull(globalComment);
    Objects.requireNonNull(status);
    try (var conn = dataSource.getConnection()) {
      var stmt = conn.prepareStatement("""
              INSERT INTO REVIEW (
                  global_comment,
                  status,
                  is_blocking,
                  pull_request_id
              )
              VALUES (?, ?, ?, ?)
              RETURNING id
              """);
      stmt.setString(1, globalComment);
      stmt.setString(2, status.name());
      stmt.setBoolean(3, isBlocking);
      stmt.setInt(4, prId);
      try (var rs = stmt.executeQuery()) {
        if (!rs.next()) {
          throw new SQLException("Failed to insert review");
        }
        return rs.getInt("id");
      }
    }
  }

  @Transactional
  public List<Review> getReviewsForProvider(GitProviderType provider) {
    Objects.requireNonNull(provider);
    var request = """
            SELECT r.id, r.global_comment, r.status, r.is_blocking,
                   r.created_at, r.pull_request_id,repo.id as repoId
            FROM REVIEW AS r
            JOIN PULL_REQUEST AS p ON r.pull_request_id = p.id
            JOIN REPOSITORY AS repo ON p.repository_id = repo.id
            WHERE repo.origin = ?
            ORDER BY r.created_at DESC
            """;
    try (var conn = dataSource.getConnection();
         var ps = conn.prepareStatement(request)) {

      ps.setString(1, provider.name());

      try (var rs = ps.executeQuery()) {
        var reviews = new ArrayList<Review>();

        while (rs.next()) {
          var analysis = getAnalysisForReview(rs.getInt("id"));

          reviews.add(new Review(
                  rs.getInt("id"),
                  rs.getString("global_comment"),
                  ReviewStatus.valueOf(rs.getString("status")),
                  rs.getBoolean("is_blocking"),
                  rs.getTimestamp("created_at").toLocalDateTime(),
                  analysis,
                  rs.getInt("pull_request_id"),
                  rs.getInt("repoId")
          ));
        }

        return List.copyOf(reviews);
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Cannot retrieve reviews for provider " + provider, e);
    }
  }

  private List<Analysis> getAnalysisForReview(int reviewId) {
    var request = """
            SELECT id, tool, result, status, created_at, review_id
            FROM ANALYSIS
            WHERE review_id = ?
            ORDER BY created_at DESC
            """;

    try (var conn = dataSource.getConnection();
         var ps = conn.prepareStatement(request)) {

      ps.setInt(1, reviewId);

      try (var rs = ps.executeQuery()) {
        var analyses = new ArrayList<Analysis>();

        while (rs.next()) {
          analyses.add(new Analysis(
                  rs.getInt("id"),
                  rs.getString("tool"),
                  rs.getString("result"),
                  AnalysisStatus.valueOf(rs.getString("status"))
          ));
        }

        return List.copyOf(analyses);
      }
    } catch (SQLException e) {
      throw new IllegalStateException(
              "Cannot retrieve analyses for review " + reviewId, e);
    }
  }
}

