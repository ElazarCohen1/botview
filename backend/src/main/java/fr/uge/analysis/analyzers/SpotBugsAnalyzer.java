package fr.uge.analysis.analyzers;

import fr.uge.analysis.Analyzer;
import fr.uge.analysis.analyzers.parser.DiagnosticParser;
import fr.uge.analysis.model.AnalysisResult;
import fr.uge.analysis.model.AnalysisStatus;
import fr.uge.sandbox.SandboxRunner;
import fr.uge.sandbox.model.CommandResult;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Singleton
public class SpotBugsAnalyzer implements Analyzer {

    private final SandboxRunner sandboxRunner;
    private  final DiagnosticParser parser;
    public SpotBugsAnalyzer(SandboxRunner sandbox, DiagnosticParser parser){
        Objects.requireNonNull(sandbox);
        this.sandboxRunner = sandbox;
        this.parser = parser;
        super();
    }

    @Override
    public AnalysisResult run(Path projectDirectory) {
        try {
            var result = sandboxRunner.run(
                    projectDirectory,
                    List.of("mvn",
                            "compile",
                            "com.github.spotbugs:spotbugs-maven-plugin:4.10.5.0:spotbugs",
                            "-Dspotbugs.sarifOutput=true",
                            "-Dspotbugs.sarifOutputDirectory=/spotbugsReport"
                    )
            );
            return createResult(result);
        } catch (Exception e) {
            return failed(e.getMessage());
        }
    }

    private AnalysisResult createResult(CommandResult result) throws IOException {
        if (result.timeout()) {
            return failed("Spotbugs tests timed out");
        }
        if (result.exitCode() != 0) {
            return failed(result.stdout() + "\n" + result.stderr());
        }
        var report = Files.readString(Path.of("../data/spotbugsReport/spotbugsSarif.json"));
        var diagnostics = parser.parseSarif(report);
        var status = diagnostics.isEmpty() ? AnalysisStatus.SUCCESS:AnalysisStatus.FAILED;
        return new AnalysisResult("Spotbugs", status,diagnostics,"");
    }

    private AnalysisResult failed(String message) {
        return new AnalysisResult(
                "Spotbugs",
                AnalysisStatus.FAILED,
                List.of(),
                message
        );
    }

}
