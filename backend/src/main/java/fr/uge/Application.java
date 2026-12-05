package fr.uge;

import io.micronaut.runtime.Micronaut;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Application {

  static void main(String[] args) throws IOException, URISyntaxException {
    var databasePath = databasePath();
    Files.createDirectories(databasePath.getParent());
    System.setProperty("db.path", databasePath.toString());
    Micronaut.run(Application.class, args);
  }

  private static Path databasePath() throws URISyntaxException {
    var configured = System.getProperty("db.path", System.getProperty("db.default-path"));
    if (configured != null) {
      return Path.of(configured).toAbsolutePath().normalize();
    }
    return baseDirectory().resolve("data/botview.duckdb");
  }

  private static Path baseDirectory() throws URISyntaxException {
    var location = Path.of(Application.class.getProtectionDomain().
            getCodeSource().getLocation().toURI());
    if (Files.isRegularFile(location)) {
      return location.toAbsolutePath().getParent();
    }
    return Path.of("").toAbsolutePath();
  }
}