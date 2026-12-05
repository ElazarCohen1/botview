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

@Singleton
public class JacocoAnalyzer implements Analyzer {
    private final SandboxRunner sandboxRunner;
    private final DiagnosticParser parser;
    public JacocoAnalyzer(SandboxRunner sandbox, DiagnosticParser parser) {
        this.sandboxRunner = sandbox;
        this.parser = parser;
        super();
    }


    @Override
    public AnalysisResult run(Path projectDirectory) {
        try {
            var result = sandboxRunner.runMaven(
                    projectDirectory,
                    List.of(
                            "org.jacoco:jacoco-maven-plugin:0.8.16:prepare-agent",
                            "test",
                            "org.jacoco:jacoco-maven-plugin:0.8.16:report"
                    )
            );
            return createResult(result);
        } catch (Exception e) {
            return failed(e.getMessage());
        }
    }

    private AnalysisResult createResult(CommandResult result) throws IOException {
        if (result.timeout()) {
            return failed("Jacoco tests timed out");
        }
        if (result.exitCode() != 0) {
            return failed(result.stdout() + "\n" + result.stderr());
        }
        var report = Files.readString(Path.of("data/jacocoReport/jacoco.xml"));
        var diagnostics = parser.parseXml(report);
        var status = diagnostics.isEmpty() ? AnalysisStatus.DONE:AnalysisStatus.FAILED;
        return new AnalysisResult("Jacoco", status,diagnostics,"");
    }

    private AnalysisResult failed(String message) {
        return new AnalysisResult(
                "Jacoco",
                AnalysisStatus.FAILED,
                List.of(),
                message
        );
    }
}
