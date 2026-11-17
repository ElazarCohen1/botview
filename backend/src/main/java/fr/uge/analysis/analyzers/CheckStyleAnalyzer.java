package fr.uge.analysis.analyzers;

import fr.uge.analysis.Analyzer;
import fr.uge.analysis.model.AnalysisResult;
import fr.uge.analysis.model.AnalysisStatus;
import fr.uge.sandbox.SandboxRunner;
import fr.uge.sandbox.model.CommandResult;
import jakarta.inject.Singleton;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Singleton
public class CheckStyleAnalyzer implements Analyzer {

    private final SandboxRunner sandboxRunner;

    public CheckStyleAnalyzer(SandboxRunner sandbox){
        Objects.requireNonNull(sandbox);
        this.sandboxRunner = sandbox;
        super();
    }

    @Override
    public AnalysisResult run(Path projectDirectory) {
        try {
            var result = sandboxRunner.run(
                    projectDirectory,
                    List.of("java","-jar", "/opt/tools/checkstyle-14.4.0-all.jar", "-c", "/google_checks.xml", ".")
            );
            return createResult(result);
        } catch (Exception e) {
            return failed(e.getMessage());
        }
    }

    private AnalysisResult createResult(CommandResult result) {
        if (result.timeout()) {
            return failed("CheckStyle tests timed out");
        }
        if (result.exitCode() != 0) {
            return failed(result.stderr());
        }
        if(result.stdout().contains("[WARN]")){
            return  failed(result.stdout());
        }
        return new AnalysisResult(
                "CheckStyle",
                AnalysisStatus.SUCCESS,
                List.of(),
                null
        );
    }

    private AnalysisResult failed(String message) {
        return new AnalysisResult(
                "checkStyle",
                AnalysisStatus.FAILED,
                List.of(),
                message
        );
    }
}
