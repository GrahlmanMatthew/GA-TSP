package com.grahlman.gatsp.io;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grahlman.gatsp.io.TspFileReader.TspFileReaderResult;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class TspFileReaderTest {

  private Path fixture() throws URISyntaxException {
    return Path.of(getClass().getClassLoader().getResource("fixtures/test3.tsp").toURI());
  }

  @Test
  void parsesNameFromHeader() throws URISyntaxException {
    TspFileReaderResult result = TspFileReader.read(fixture());
    assertThat(result.problem().name().trim()).isEqualTo("test3");
  }

  @Test
  void parsesDimensionFromHeader() throws URISyntaxException {
    TspFileReaderResult result = TspFileReader.read(fixture());
    assertThat(result.problem().dimension()).isEqualTo(3);
  }

  @Test
  void parsesCorrectNumberOfCities() throws URISyntaxException {
    TspFileReaderResult result = TspFileReader.read(fixture());
    assertThat(result.cities()).hasSize(3);
  }

  @Test
  void firstCityHasCorrectCoordinates() throws URISyntaxException {
    TspFileReaderResult result = TspFileReader.read(fixture());
    assertThat(result.cities().get(0).x()).isEqualTo(0.0f);
    assertThat(result.cities().get(0).y()).isEqualTo(0.0f);
  }

  @Test
  void throwsOnMissingFile() {
    assertThatThrownBy(() -> TspFileReader.read(Path.of("nonexistent.tsp")))
        .isInstanceOf(UncheckedIOException.class);
  }
}
