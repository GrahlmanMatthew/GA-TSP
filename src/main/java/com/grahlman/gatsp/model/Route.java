package com.grahlman.gatsp.model;

import java.util.List;

/** A candidate tour — a full permutation of all cities. */
public final class Route {

  private final List<City> cities;
  private double distance = Double.NaN;
  private double fitness = Double.NaN;

  public Route(List<City> cities) {
    if (cities == null) {
      throw new IllegalArgumentException("cities must not be null");
    }
    for (City c : cities) {
      if (c == null) {
        throw new IllegalArgumentException("cities list must not contain null");
      }
    }
    this.cities = List.copyOf(cities);
  }

  public double getDistance() {
    if (Double.isNaN(distance)) {
      double total = 0.0;
      for (int i = 0; i < cities.size(); i++) {
        City from = cities.get(i);
        City to = cities.get((i + 1) % cities.size());
        total += from.distanceTo(to);
      }
      distance = total;
    }
    return distance;
  }

  public double getFitness() {
    if (Double.isNaN(fitness)) {
      fitness = 1.0 / getDistance();
    }
    return fitness;
  }

  public List<City> cities() {
    return cities;
  }

  public int size() {
    return cities.size();
  }
}
