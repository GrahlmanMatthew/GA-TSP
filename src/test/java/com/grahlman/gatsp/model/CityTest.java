package com.grahlman.gatsp.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class CityTest {

  @Test
  void distanceBetweenIdenticalCitiesIsZero() {
    City city = new City(3, 4);
    assertThat(city.distanceTo(city)).isEqualTo(0.0f);
  }

  @Test
  void distanceMatchesPythagorean() {
    City origin = new City(0, 0);
    City other = new City(3, 4);
    assertThat(origin.distanceTo(other)).isCloseTo(5.0f, within(0.0001f));
  }

  @Test
  void cityEqualityIsValueBased() {
    assertThat(new City(1, 2)).isEqualTo(new City(1, 2));
  }
}
