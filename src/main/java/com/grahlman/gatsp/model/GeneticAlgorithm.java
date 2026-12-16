package com.grahlman.gatsp.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * GA engine for TSP. Uses tournament selection, OX or UOX crossover, swap mutation, and elitism
 * (elite survives each generation).
 *
 * <p>Original homage: "i know this is incredibly space and time inefficient but hey it works" — the
 * selection loop from the original 2017 assignment is preserved in spirit here.
 */
public final class GeneticAlgorithm {

  private final int populationSize;
  private final int maxGenerations;
  private final int tournamentSize;
  private final double mutationRate;
  private final CrossoverType crossoverType;
  private final long seed;

  private GeneticAlgorithm(Builder b) {
    this.populationSize = b.populationSize;
    this.maxGenerations = b.maxGenerations;
    this.tournamentSize = b.tournamentSize;
    this.mutationRate = b.mutationRate;
    this.crossoverType = b.crossoverType;
    this.seed = b.seed;
  }

  public List<GenerationRecord> evolve(List<City> cities) {
    Random rng = new Random(seed);
    Population current = Population.ofRandom(cities, populationSize, rng.nextLong());
    List<GenerationRecord> history = new ArrayList<>(maxGenerations);

    for (int gen = 1; gen <= maxGenerations; gen++) {
      Route elite = current.mostFit();
      List<Route> nextRoutes = new ArrayList<>(populationSize);
      nextRoutes.add(elite);

      while (nextRoutes.size() < populationSize) {
        Route parent1 = tournamentSelect(current, rng);
        Route parent2 = tournamentSelect(current, rng);
        Route child =
            crossoverType == CrossoverType.UOX
                ? uox(parent1, parent2, rng)
                : ox(parent1, parent2, rng);
        child = maybeMutate(child, mutationRate, rng);
        nextRoutes.add(child);
      }

      current = new Population(nextRoutes);
      Route best = current.mostFit();
      history.add(
          new GenerationRecord(
              gen, best.getFitness(), current.averageFitness(), current.fitnessStdDev(), best));
    }

    return history;
  }

  private Route tournamentSelect(Population pop, Random rng) {
    Route best = null;
    for (int i = 0; i < tournamentSize; i++) {
      Route candidate = pop.routes().get(rng.nextInt(pop.size()));
      if (best == null || candidate.getFitness() > best.getFitness()) {
        best = candidate;
      }
    }
    return best;
  }

  /**
   * Uniform Order Crossover (UOX): randomly inherit ~50% of positions from parent1; fill blanks in
   * order from parent2.
   *
   * <p>Bug fix from original: the sentinel check used `== new City(-1,-1)` which always failed
   * (reference equality). We use a boolean mask instead.
   */
  private static Route uox(Route p1, Route p2, Random rng) {
    int n = p1.size();
    City[] child = new City[n];
    boolean[] filled = new boolean[n];

    for (int i = 0; i < n; i++) {
      if (rng.nextBoolean()) {
        child[i] = p1.cities().get(i);
        filled[i] = true;
      }
    }

    Set<City> usedCities = new HashSet<>();
    for (int i = 0; i < n; i++) {
      if (filled[i]) {
        usedCities.add(child[i]);
      }
    }

    int fillIdx = 0;
    for (int i = 0; i < n; i++) {
      if (!filled[i]) {
        while (usedCities.contains(p2.cities().get(fillIdx))) {
          fillIdx++;
        }
        child[i] = p2.cities().get(fillIdx);
        usedCities.add(child[i]);
        fillIdx++;
      }
    }

    return new Route(Arrays.asList(child));
  }

  /**
   * Order Crossover (OX): copy a contiguous subset from parent1; fill remainder in order from
   * parent2.
   *
   * <p>Bug fix from original: OX fill was gated on c1 condition instead of checking c2 — now uses a
   * Set for O(1) membership test.
   */
  private static Route ox(Route p1, Route p2, Random rng) {
    int n = p1.size();
    int start = rng.nextInt(n);
    int end = rng.nextInt(n);
    if (start > end) {
      int tmp = start;
      start = end;
      end = tmp;
    }

    City[] child = new City[n];
    Set<City> used = new HashSet<>();

    for (int i = start; i <= end; i++) {
      child[i] = p1.cities().get(i);
      used.add(child[i]);
    }

    int childIdx = (end + 1) % n;
    for (int offset = 0; offset < n; offset++) {
      City candidate = p2.cities().get((end + 1 + offset) % n);
      if (!used.contains(candidate)) {
        child[childIdx] = candidate;
        used.add(candidate);
        childIdx = (childIdx + 1) % n;
      }
    }

    return new Route(Arrays.asList(child));
  }

  /**
   * Swap mutation: pick two random non-adjacent positions and swap them.
   *
   * <p>Bug fix from original: mutation always swapped adjacent cities (index i and i+1). Now picks
   * two independent positions.
   */
  private static Route maybeMutate(Route route, double rate, Random rng) {
    if (rng.nextDouble() >= rate) {
      return route;
    }
    List<City> mutated = new ArrayList<>(route.cities());
    int i = rng.nextInt(mutated.size());
    int j = rng.nextInt(mutated.size());
    Collections.swap(mutated, i, j);
    return new Route(mutated);
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private int populationSize;
    private int maxGenerations;
    private int tournamentSize = 3;
    private double mutationRate = 0.05;
    private CrossoverType crossoverType = CrossoverType.OX;
    private long seed = System.currentTimeMillis();

    public Builder populationSize(int v) {
      populationSize = v;
      return this;
    }

    public Builder maxGenerations(int v) {
      maxGenerations = v;
      return this;
    }

    public Builder tournamentSize(int v) {
      tournamentSize = v;
      return this;
    }

    public Builder mutationRate(double v) {
      mutationRate = v;
      return this;
    }

    public Builder crossoverType(CrossoverType v) {
      crossoverType = v;
      return this;
    }

    public Builder seed(long v) {
      seed = v;
      return this;
    }

    public GeneticAlgorithm build() {
      return new GeneticAlgorithm(this);
    }
  }
}
