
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
    Objects.requireNonNull(commentOnQueries);
    Objects.requireNonNull(fileQueries);
    Objects.requireNonNull(modifiedLineQueries);
    Objects.requireNonNull(reviewQueries);
    this.commentOnQueries = commentOnQueries;
    this.fileQueries = fileQueries;
    this.modifiedLineQueries = modifiedLineQueries;
    this.reviewQueries = reviewQueries;
    super();
  }

  public void saveReview(int pullRequestId, String globalComment, List<ParsedFile> files, List<LlmIssue> issues) throws SQLException {
    Objects.requireNonNull(globalComment);
    Objects.requireNonNull(files);
    Objects.requireNonNull(issues);

    var reviewId = createReview(pullRequestId, globalComment, issues);
    var lineIds = saveFiles(pullRequestId, files);
    saveIssues(reviewId, issues, lineIds);
  }

  private int createReview(int pullRequestId, String globalComment, List<LlmIssue> issues) throws SQLException {
    var isBlocking = issues.stream().anyMatch(LlmIssue::blocking);
    return reviewQueries.insertReview(
            globalComment, ReviewStatus.DONE, isBlocking, pullRequestId
    );
  }

  private Map<String, Map<Integer, Integer>> saveFiles(int pullRequestId, List<ParsedFile> files) throws SQLException {
    var lineIds = new HashMap<String, Map<Integer, Integer>>();
    for (var file : files) {
      lineIds.put(file.path(), saveFile(pullRequestId, file));
    }
    return lineIds;
  }

  private Map<Integer, Integer> saveFile(int pullRequestId, ParsedFile file) throws SQLException {
    var fileId = fileQueries.insert(
            extractFileName(file.path()), file.path(), file.status()
    );
    fileQueries.associateWithPullRequest(pullRequestId, fileId);
    return saveLines(fileId, file);
  }

  private Map<Integer, Integer> saveLines(int fileId, ParsedFile file) throws SQLException {
    var fileLines = new HashMap<Integer, Integer>();
    for (var line : file.lines()) {
      var lineId = insertLine(fileId, line);
      fileLines.put(line.lineNumber(), lineId);
    }
    return fileLines;
  }

  private int insertLine(int fileId, ParsedLine line) throws SQLException {
    return modifiedLineQueries.insert(
            fileId, line.lineNumber(), line.status(),
            line.oldValue(), line.newValue()
    );
  }

  private void saveIssues(int reviewId, List<LlmIssue> issues, Map<String, Map<Integer, Integer>> lineIds) throws SQLException {
    for (var issue : issues) {
      saveIssue(reviewId, issue, lineIds);
    }
  }

  private void saveIssue(
          int reviewId,
          LlmIssue issue,
          Map<String, Map<Integer, Integer>> lineIds
  ) throws SQLException {
    var fileLines = lineIds.get(issue.file());
    if (fileLines == null) {
      return;
    }
    insertIssueComment(reviewId, issue, fileLines);
  }

  private void insertIssueComment(
          int reviewId,
          LlmIssue issue,
          Map<Integer, Integer> fileLines
  ) throws SQLException {
    var lineId = fileLines.get(issue.line());
    if (lineId == null) {
      return;
    }
    commentOnQueries.insert(reviewId, lineId, false, issue.description());
  }

  private static String extractFileName(String path) {
    var index = path.lastIndexOf('/');
    return path.substring(index + 1);
  }

  public List<Review> getReviewsForProvider(GitProviderType provider){
      Objects.requireNonNull(provider);
      return reviewQueries.getReviewsForProvider(provider);
  }

  public Review getReview(int id){
      return reviewQueries.getReview(id);
  }

  public List<ReviewFile> getReviewFiles(int id){
    return reviewQueries.getReviewFiles(id);
  }
}
