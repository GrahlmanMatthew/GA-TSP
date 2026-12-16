package com.grahlman.gatsp.model;

import java.util.List;

/** A candidate tour — a full permutation of all cities. */
public final class Route {

  private final List<City> cities;

  public Route(List<City> cities) {
    this.cities = List.copyOf(cities);
  }

  public List<City> cities() {
    return cities;
  }

  public int size() {
    return cities.size();
  }

  public double getDistance() {
    return 0;
  }

  public double getFitness() {
    return 0;
  }
}
