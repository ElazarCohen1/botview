package fr.uge.review.model;

import fr.uge.analysis.model.Analysis;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Serdeable
public record Review(int id, @NotNull String globalComment ,
                     @NotNull  ReviewStatus status,
                     boolean isBlocking,
                     @NotNull LocalDateTime createdAt,
                     List<Analysis> analyses,
                     int pullRequestId,
                     int repositoryId
                     ) { }
