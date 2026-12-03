package fr.uge.analysis;

import fr.uge.analysis.model.AnalysisResult;
import fr.uge.analysis.model.AnalysisStatus;
import jakarta.inject.Singleton;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;

@Singleton
public class AnalysisRunner {
  private final List<Analyzer> analysers;
  private final AnalysisQueries analysisQueries;
  public AnalysisRunner(List<Analyzer> analyzers, AnalysisQueries analysisQueries) {
    Objects.requireNonNull(analyzers);
    Objects.requireNonNull(analysisQueries);
    for (var analyser : analyzers) {
      if (analyser == null) {
        throw new NullPointerException();
      }
    }
    this.analysisQueries = analysisQueries;
    this.analysers = List.copyOf(analyzers); // safe copy of the list
    super();
  }

  private AnalysisResult runAnalysis(Analyzer analyser, Path projectDirectory, int reviewId) throws SQLException {
    var analysisId = analysisQueries.insertAnalysis(analyser.getClass().getName(), reviewId);

    AnalysisResult res;
    try{
      res = analyser.run(projectDirectory);
    } catch (Exception e){
      res = new AnalysisResult(
              analyser.getClass().getSimpleName(),
              AnalysisStatus.FAILED,
              List.of(),
              e.getMessage()
      );
    }
    var status = res.status() == AnalysisStatus.SUCCESS ? "DONE" : "FAILED";
    analysisQueries.updateAnalysis(analysisId, status, res.toString());
    return  res;
  }

  public List<AnalysisResult> run(Path projectDirectory, int reviewID) {
    Objects.requireNonNull(projectDirectory);
    var results = new ConcurrentLinkedQueue<AnalysisResult>();

    var threads = analysers.stream().map(analyser ->
            Thread.ofPlatform().start(() -> {
              try {

                IO.println("test lancer");
                var analysisResult = runAnalysis(analyser, projectDirectory, reviewID);
                results.add(analysisResult);
              } catch (Exception e) {
                results.add(new AnalysisResult(
                        analyser.getClass().getSimpleName(),
                        AnalysisStatus.FAILED,
                        List.of(),
                        e.getMessage()
                ));
              }
            })
    ).toList();

    // we wait all the tests to finish
    for (var thread : threads) {
      try {
        thread.join();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException("Analysis interrupted", e);
      }
    }

    return List.copyOf(results);
  }
}
