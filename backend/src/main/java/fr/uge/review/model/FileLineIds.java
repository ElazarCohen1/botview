
package fr.uge.review.model;

import java.util.Map;
import java.util.Objects;

public record FileLineIds(
        String path,
        Map<Integer, Integer> lineIds
) {
  public FileLineIds {
    Objects.requireNonNull(path);
    Objects.requireNonNull(lineIds);
    lineIds = Map.copyOf(lineIds);
  }
}
