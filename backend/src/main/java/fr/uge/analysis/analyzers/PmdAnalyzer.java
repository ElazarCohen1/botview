package fr.uge.analysis.analyzers;

import fr.uge.analysis.Analyzer;
import fr.uge.analysis.analyzers.parser.SarifParser;
import fr.uge.analysis.model.AnalysisResult;
import fr.uge.analysis.model.AnalysisStatus;
import fr.uge.sandbox.SandboxRunner;
import fr.uge.sandbox.model.CommandResult;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

@Singleton
public class PmdAnalyzer implements Analyzer {

    private final SandboxRunner sandboxRunner;
    private  final SarifParser parser;
    public PmdAnalyzer(SandboxRunner sandbox, SarifParser parser){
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
                    List.of("/bin/sh", "/opt/tools/pmd-bin-7.29.0/bin/pmd","check", "-f","sarif", "-R", "rulesets/java/quickstart.xml","-d", ".")
            );
            return createResult(result);
        } catch (Exception e) {
            return failed(e.getMessage());
        }
    }

    private AnalysisResult createResult(CommandResult result) throws IOException {
        if (result.timeout()) {
            return failed("Pmd tests timed out");
        }
        if(result.exitCode() == 4){
            return new AnalysisResult(
                    "Pmd",
                    AnalysisStatus.FAILED,
                    parser.parseSarif(result.stdout()),
                    ""
            );
        }
        if (result.exitCode() != 0) {
            return failed(result.stderr());
        }
    return new AnalysisResult("Pmd", AnalysisStatus.DONE,List.of(),"");
    }

    private AnalysisResult failed(String message) {
        return new AnalysisResult(
                "Pmd",
                AnalysisStatus.FAILED,
                List.of(),
                message
        );
    }

}
