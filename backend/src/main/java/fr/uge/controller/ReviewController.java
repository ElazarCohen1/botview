package fr.uge.controller;

import fr.uge.git.GitProviderType;
import fr.uge.review.model.Review;
import fr.uge.review.model.ReviewFile;
import fr.uge.review.service.ReviewService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;

import java.util.List;
import java.util.Objects;

@Controller("/api/reviews")
public class ReviewController {
  private final ReviewService service;

  public ReviewController(ReviewService service) {
    this.service = service;
    super();
  }

  @Get
  public List<Review> getReviewsForProvider(@QueryValue GitProviderType provider) {
    Objects.requireNonNull(provider);
    return service.getReviewsForProvider(provider);
  }

  @Get("/{reviewId}")
  public Review getReview(int reviewId){
    return service.getReview(reviewId);
  }

  @Get("/{reviewId}/files")
  public List<ReviewFile> getReviewFiles(int reviewId) {
    return service.getReviewFiles(reviewId);
  }
}
