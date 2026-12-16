package com.grahlman.gatsp.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class PopulationTest {

  // Three routes with known distances: 12, 24, 6
  private static final City A = new City(0, 0);
  private static final City B = new City(3, 0);
  private static final City C = new City(3, 4);

  private static final Route SHORT = new Route(List.of(A, B, C)); // distance 12 → fitness 1/12
  private static final Route MEDIUM =
      new Route(List.of(new City(0, 0), new City(6, 0), new City(6, 8))); // distance 24 → 1/24
  private static final Route LONG =
      new Route(List.of(new City(0, 0), new City(1, 0), new City(1, 2))); // distance 2+2+√5 ≈ 6.236

  private static final Population THREE_POP = new Population(List.of(SHORT, MEDIUM, LONG));

  @Test
  void mostFitReturnsRouteWithHighestFitness() {
    // SHORT has the smallest distance (12) only if LONG is longer — but LONG ≈ 6.24, so LONG is
    // most fit
    Route best = THREE_POP.mostFit();
    assertThat(best.getFitness())
        .isEqualTo(THREE_POP.routes().stream().mapToDouble(Route::getFitness).max().orElseThrow());
  }

  @Test
  void averageFitnessIsCorrect() {
    double expected = (SHORT.getFitness() + MEDIUM.getFitness() + LONG.getFitness()) / 3.0;
    assertThat(THREE_POP.averageFitness()).isCloseTo(expected, within(1e-9));
  }

  @Test
  void fitnessStdDevIsZeroForIdenticalRoutes() {
    Population uniform = new Population(List.of(SHORT, SHORT));
    assertThat(uniform.fitnessStdDev()).isCloseTo(0.0, within(1e-9));
  }

  @Test
  void ofRandomProducesDiverseRoutes() {
    List<City> cities =
        List.of(
            new City(0, 0),
            new City(1, 0),
            new City(2, 0),
            new City(3, 0),
            new City(4, 0),
            new City(5, 0));
    Population pop = Population.ofRandom(cities, 10, 42L);
    assertThat(pop.size()).isEqualTo(10);
    // Different seeds → different shuffles → first two routes differ
    assertThat(pop.routes().get(0).cities()).isNotEqualTo(pop.routes().get(1).cities());
  }
}
