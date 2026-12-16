package com.grahlman.gatsp.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SettingsTest {

  @Test
  void defaultsAreApplied() {
    Settings s = Settings.fromArgs(new String[] {"--file", "data/berlin52.tsp"});
    assertThat(s.numRuns()).isEqualTo(1);
    assertThat(s.seed()).isEqualTo(42);
    assertThat(s.populationSize()).isEqualTo(100);
    assertThat(s.elitism()).isFalse();
  }

  @Test
  void argOverrideIsApplied() {
    Settings s = Settings.fromArgs(new String[] {"--file", "x.tsp", "--pop", "50", "--elitism"});
    assertThat(s.populationSize()).isEqualTo(50);
    assertThat(s.elitism()).isTrue();
  }

  @Test
  void invalidArgValueThrowsClearly() {
    assertThatThrownBy(() -> Settings.fromArgs(new String[] {"--file", "x.tsp", "--pop", "abc"}))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("--pop");
  }
}
