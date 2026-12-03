
package fr.uge.review.service;

import fr.uge.database.CommentOnQueries;
import fr.uge.database.FileQueries;
import fr.uge.database.ModifiedLineQueries;
import fr.uge.database.ReviewQueries;
import fr.uge.git.GitProviderType;
import fr.uge.llm.model.LlmIssue;
import fr.uge.review.model.*;
import jakarta.inject.Singleton;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Singleton
public class ReviewService {
  private final CommentOnQueries commentOnQueries;
  private final FileQueries fileQueries;
  private final ModifiedLineQueries modifiedLineQueries;
  private final ReviewQueries reviewQueries;

  public ReviewService(
          CommentOnQueries commentOnQueries,
          FileQueries fileQueries,
          ModifiedLineQueries modifiedLineQueries,
          ReviewQueries reviewQueries
  ) {
    this.commentOnQueries = Objects.requireNonNull(commentOnQueries);
    this.fileQueries = Objects.requireNonNull(fileQueries);
    this.modifiedLineQueries = Objects.requireNonNull(modifiedLineQueries);
    this.reviewQueries = Objects.requireNonNull(reviewQueries);
    super();
  }

  @Transactional
  public void saveReview(
          int pullRequestId,
          String globalComment,
          List<ParsedFile> files,
          List<LlmIssue> issues
  ) throws SQLException {

    Objects.requireNonNull(globalComment);
    Objects.requireNonNull(files);
    Objects.requireNonNull(issues);

    var reviewId = createReview(pullRequestId, globalComment, issues);
    var fileLineIds = saveFiles(pullRequestId, files);
    saveIssues(reviewId, issues, fileLineIds);
  }

  private int createReview(
          int pullRequestId,
          String globalComment,
          List<LlmIssue> issues
  ) throws SQLException {
    var isBlocking = issues.stream().anyMatch(LlmIssue::blocking);

    return reviewQueries.insertReview(
            globalComment,
            ReviewStatus.DONE,
            isBlocking,
            reviewId
    );
  }

  private Map<String, FileLineIds> saveFiles(
          int pullRequestId,
          List<ParsedFile> files
  ) throws SQLException {
    var fileLineIds = new HashMap<String, FileLineIds>();

    for (var file : files) {
      var savedFile = new FileLineIds(
              file.path(),
              saveFile(pullRequestId, file)
      );

      fileLineIds.put(file.path(), savedFile);
    }

    return fileLineIds;
  }

  private Map<Integer, Integer> saveFile(
          int pullRequestId,
          ParsedFile file
  ) throws SQLException {
    var fileId = fileQueries.insert(
            extractFileName(file.path()),
            file.path(),
            file.status()
    );

    fileQueries.associateWithPullRequest(pullRequestId, fileId);

    return saveLines(fileId, file);
  }

  private Map<Integer, Integer> saveLines(
          int fileId,
          ParsedFile file
  ) throws SQLException {
    var lineIds = new HashMap<Integer, Integer>();

    for (var line : file.lines()) {
      var lineId = insertLine(fileId, line);
      lineIds.put(line.lineNumber(), lineId);
    }

    return lineIds;
  }

  private int insertLine(int fileId, ParsedLine line) throws SQLException {
    return modifiedLineQueries.insert(
            fileId,
            line.lineNumber(),
            line.status(),
            line.oldValue(),
            line.newValue()
    );
  }

  private void saveIssues(
          int reviewId,
          List<LlmIssue> issues,
          Map<String, FileLineIds> fileLineIds
  ) throws SQLException {
    for (var issue : issues) {
      saveIssue(reviewId, issue, fileLineIds);
    }
  }

  private void saveIssue(
          int reviewId,
          LlmIssue issue,
          Map<String, FileLineIds> fileLineIds
  ) throws SQLException {
    var file = fileLineIds.get(issue.file());

    if (file == null) {
      return;
    }

    insertIssueComment(reviewId, issue, file.lineIds());
  }

  private void insertIssueComment(
          int reviewId,
          LlmIssue issue,
          Map<Integer, Integer> lineIds
  ) throws SQLException {
    var lineId = lineIds.get(issue.line());

    if (lineId == null) {
      return;
    }

    commentOnQueries.insert(
            reviewId,
            lineId,
            false,
            issue.description()
    );
  }

  }

  private static String extractFileName(String path) {
    var index = path.lastIndexOf('/');
    return path.substring(index + 1);
  }

  public List<Review> getReviewsForProvider(GitProviderType provider) {
    Objects.requireNonNull(provider);
    return reviewQueries.getReviewsForProvider(provider);
  }

  public Review getReview(int id) {
    return reviewQueries.getReview(id);
  }

  public List<ReviewFile> getReviewFiles(int id) {
    return reviewQueries.getReviewFiles(id);
  }
}
