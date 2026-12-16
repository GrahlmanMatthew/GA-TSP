package com.grahlman.gatsp.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RouteTest {

  private static final City A = new City(0, 0);
  private static final City B = new City(3, 0);
  private static final City C = new City(3, 4);

  // Tour A→B→C→A: 3 + 4 + 5 = 12.0
  private static final Route THREE_CITY_ROUTE = new Route(List.of(A, B, C));

  @Test
  void distanceIsSumOfSegmentsIncludingReturn() {
    assertThat(THREE_CITY_ROUTE.getDistance()).isCloseTo(12.0, within(0.0001));
  }

  @Test
  void fitnessIsInverseOfDistance() {
    assertThat(THREE_CITY_ROUTE.getFitness()).isCloseTo(1.0 / 12.0, within(1e-9));
  }

  @Test
  void distanceIsCached() {
    double first = THREE_CITY_ROUTE.getDistance();
    double second = THREE_CITY_ROUTE.getDistance();
    assertThat(first).isEqualTo(second);
  }

  @Test
  void constructorRejectsNullList() {
    assertThatThrownBy(() -> new Route(null)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void constructorRejectsNullCity() {
    assertThatThrownBy(() -> new Route(Arrays.asList(new City(0, 0), null)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
