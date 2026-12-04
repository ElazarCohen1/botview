package fr.uge.database;

import fr.uge.analysis.model.Analysis;
import fr.uge.analysis.model.AnalysisStatus;
import fr.uge.git.GitProviderType;
import fr.uge.review.model.*;
import io.micronaut.transaction.annotation.Transactional;
import jakarta.inject.Singleton;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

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

  @Transactional
  public Review getReview(int id) {
    var query = """
          SELECT id, global_comment, status, is_blocking,
                 created_at, pull_request_id
          FROM REVIEW
          WHERE id = ?
          """;

    try (var conn = dataSource.getConnection();
         var ps = conn.prepareStatement(query)) {

      ps.setInt(1, id);

      try (var rs = ps.executeQuery()) {
        if (!rs.next()) {
          throw new IllegalArgumentException("Review not found with id: " + id);
        }

        var analysis = getAnalysisForReview(id);

        return new Review(
                rs.getInt("id"),
                rs.getString("global_comment"),
                ReviewStatus.valueOf(rs.getString("status")),
                rs.getBoolean("is_blocking"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                analysis,
                rs.getInt("pull_request_id"),
                // À récupérer uniquement si le constructeur attend le repoId
                getRepositoryIdForPullRequest(rs.getInt("pull_request_id"))
        );

      }
    } catch (SQLException e) {
      throw new IllegalStateException("Cannot retrieve review " + id, e);
    }
  }

  private int getRepositoryIdForPullRequest(int pullRequestId) {
    var query = """
          SELECT repository_id
          FROM PULL_REQUEST
          WHERE id = ?
          """;

    try (var conn = dataSource.getConnection();
         var ps = conn.prepareStatement(query)) {

      ps.setInt(1, pullRequestId);

      try (var rs = ps.executeQuery()) {
        if (!rs.next()) {
          throw new IllegalArgumentException(
                  "Pull request not found with id: " + pullRequestId);
        }
        return rs.getInt("repository_id");
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Cannot retrieve repository id", e);
    }
  }

  @Transactional
  public List<ReviewFile> getReviewFiles(int reviewId) {
    var request = """
            SELECT f.id AS file_id, f.relative_path, f.status AS file_status,
                   l.id AS line_id, l.line_number, l.status AS line_status,
                   l.old_value, l.new_value,
                   c.id AS comment_id, c.message, c.human_flag
            FROM COMMENTS_ON AS c
            JOIN MODIFIED_LINE AS l ON l.id = c.modified_line_id
            JOIN FILE AS f ON f.id = l.file_id
            WHERE c.review_id = ?
            ORDER BY f.relative_path, f.id, l.line_number, l.id, c.id
            """;

    try (var conn = dataSource.getConnection();
         var ps = conn.prepareStatement(request)) {
      ps.setInt(1, reviewId);
      try (var rs = ps.executeQuery()) {
        return readFiles(rs);
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Cannot retrieve files for review " + reviewId, e);
    }
  }
  private static List<ReviewFile> readFiles(ResultSet rs) throws SQLException {
    var files = new LinkedHashMap<Integer, ReviewFile>();
    var lines = new HashMap<Integer, ReviewLine>();

    while (rs.next()) {
      var fileId = rs.getInt("file_id");
      var file = files.get(fileId);
      if (file == null) {
        file = toFile(rs);
        files.put(fileId, file);
      }

      var lineId = rs.getInt("line_id");
      var line = lines.get(lineId);
      if (line == null) {
        line = toLine(rs);
        lines.put(lineId, line);
        file.lines().add(line);
      }

      line.comments().add(toComment(rs));
    }

    return List.copyOf(files.values());
  }

  private static ReviewFile toFile(ResultSet rs) throws SQLException {
    return new ReviewFile(
            rs.getInt("file_id"),
            rs.getString("relative_path"),
            ChangeStatus.valueOf(rs.getString("file_status")),
            new ArrayList<>()
    );
  }

  private static ReviewLine toLine(ResultSet rs) throws SQLException {
    return new ReviewLine(
            rs.getInt("line_id"),
            rs.getInt("line_number"),
            ChangeStatus.valueOf(rs.getString("line_status")),
            rs.getString("old_value"),
            rs.getString("new_value"),
            new ArrayList<>()
    );
  }

  private static ReviewComment toComment(ResultSet rs) throws SQLException {
    return new ReviewComment(
            rs.getInt("comment_id"),
            rs.getString("message"),
            rs.getBoolean("human_flag")
    );


  }

  public void updateReview(String globalComment, ReviewStatus status, boolean isBlocking, int prId) throws SQLException{
    Objects.requireNonNull(globalComment);
    Objects.requireNonNull(status);
    try (var conn = dataSource.getConnection()) {
      var stmt = conn.prepareStatement("""
        UPDATE REVIEW SET global_comment = ?, status = ?, is_blocking = ? WHERE id = ?
        """);
      stmt.setString(1, globalComment);
      stmt.setString(2, status.name());
      stmt.setBoolean(3, isBlocking);
      stmt.setInt(4, prId);
      stmt.executeUpdate();
    }
  }
}

