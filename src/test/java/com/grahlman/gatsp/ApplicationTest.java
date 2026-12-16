package com.grahlman.gatsp;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationTest {

  @Test
  void scaffoldSmokeTest() {
    assertThat(true).isTrue();
  }

  @Test
  void mainProducesAllOutputFiles(@TempDir Path tmpDir) throws IOException {
    Path dataFile = Path.of("data/berlin52.tsp").toAbsolutePath();
    Main.run(
        new String[] {
          "--file", dataFile.toString(),
          "--pop", "10",
          "--gens", "5",
          "--runs", "1",
          "--output", tmpDir.toString()
        });

    try (Stream<Path> files = Files.list(tmpDir)) {
      long count = files.count();
      assertThat(count).isGreaterThanOrEqualTo(4);
    }
    assertThat(tmpDir.resolve("tour_map.png")).exists();
    assertThat(tmpDir.resolve("convergence.png")).exists();
    assertThat(tmpDir.resolve("diversity.png")).exists();
    assertThat(tmpDir.resolve("evolution.gif")).exists();
  }
}
