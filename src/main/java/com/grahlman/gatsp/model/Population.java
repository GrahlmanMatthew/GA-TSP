package com.grahlman.gatsp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** An immutable collection of candidate tours for one GA generation. */
public final class Population {

  private final List<Route> routes;

  public Population(List<Route> routes) {
    this.routes = List.copyOf(routes);
  }

  /** Creates a population of randomly shuffled routes, one distinct shuffle per slot. */
  public static Population ofRandom(List<City> cities, int size, long seed) {
    List<Route> routes = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      List<City> shuffled = new ArrayList<>(cities);
      Collections.shuffle(shuffled, new Random(seed + i));
      routes.add(new Route(shuffled));
    }
    return new Population(routes);
  }

  public Route mostFit() {
    Route best = routes.get(0);
    for (Route r : routes) {
      if (r.getFitness() > best.getFitness()) {
        best = r;
      }
    }
    return best;
  }

  public double averageFitness() {
    double sum = 0.0;
    for (Route r : routes) {
      sum += r.getFitness();
    }
    return sum / routes.size();
  }

  public double fitnessStdDev() {
    double mean = averageFitness();
    double variance = 0.0;
    for (Route r : routes) {
      double diff = r.getFitness() - mean;
      variance += diff * diff;
    }
    return Math.sqrt(variance / routes.size());
  }

  public List<Route> routes() {
    return routes;
  }

  public int size() {
    return routes.size();
  }
}
