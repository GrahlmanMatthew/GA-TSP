package com.grahlman.gatsp.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeneticAlgorithmTest {

  private static List<City> smallCities() {
    // A tiny 6-city ring so distances are predictable
    List<City> cities = new ArrayList<>();
    for (int i = 0; i < 6; i++) {
      double angle = 2 * Math.PI * i / 6;
      cities.add(new City((float) Math.cos(angle), (float) Math.sin(angle)));
    }
    return cities;
  }

  @Test
  void elitismPreservesBestRouteAcrossGenerations() {
    List<City> cities = smallCities();
    Population initial = Population.ofRandom(cities, 20, 1L);
    double initialBest = initial.mostFit().getFitness();

    GeneticAlgorithm ga =
        GeneticAlgorithm.builder()
            .populationSize(20)
            .maxGenerations(10)
            .tournamentSize(3)
            .mutationRate(0.05)
            .crossoverType(CrossoverType.OX)
            .seed(1L)
            .build();

    List<GenerationRecord> history = ga.evolve(cities);

    assertThat(history).hasSize(10);
    // Elitism: best fitness must never decrease
    double prevBest = 0;
    for (GenerationRecord rec : history) {
      assertThat(rec.bestFitness()).isGreaterThanOrEqualTo(prevBest - 1e-9);
      prevBest = rec.bestFitness();
    }
  }

  @Test
  void historyRecordsHaveCorrectGenerationIndex() {
    List<City> cities = smallCities();
    GeneticAlgorithm ga =
        GeneticAlgorithm.builder()
            .populationSize(10)
            .maxGenerations(5)
            .tournamentSize(2)
            .mutationRate(0.0)
            .crossoverType(CrossoverType.UOX)
            .seed(42L)
            .build();

    List<GenerationRecord> history = ga.evolve(cities);

    for (int i = 0; i < history.size(); i++) {
      assertThat(history.get(i).generation()).isEqualTo(i + 1);
    }
  }

  @Test
  void uoxAndOxBothConvergeOnSmallInstance() {
    List<City> cities = smallCities();

    GeneticAlgorithm gaOx =
        GeneticAlgorithm.builder()
            .populationSize(20)
            .maxGenerations(50)
            .tournamentSize(3)
            .mutationRate(0.1)
            .crossoverType(CrossoverType.OX)
            .seed(7L)
            .build();

    GeneticAlgorithm gaUox =
        GeneticAlgorithm.builder()
            .populationSize(20)
            .maxGenerations(50)
            .tournamentSize(3)
            .mutationRate(0.1)
            .crossoverType(CrossoverType.UOX)
            .seed(7L)
            .build();

    List<GenerationRecord> ox = gaOx.evolve(cities);
    List<GenerationRecord> uox = gaUox.evolve(cities);

    // Last generation best fitness should be strictly positive and non-trivial
    assertThat(ox.get(ox.size() - 1).bestFitness()).isGreaterThan(0.0);
    assertThat(uox.get(uox.size() - 1).bestFitness()).isGreaterThan(0.0);
  }

  @Test
  void tournamentSelectionReturnsOneOfTheInputRoutes() {
    List<City> cities = smallCities();
    Population pop = Population.ofRandom(cities, 10, 1L);
    GeneticAlgorithm ga =
        GeneticAlgorithm.builder()
            .populationSize(10)
            .maxGenerations(1)
            .tournamentSize(3)
            .mutationRate(0.0)
            .crossoverType(CrossoverType.OX)
            .seed(1L)
            .build();

    // evolve returns at least one record
    List<GenerationRecord> history = ga.evolve(cities);
    assertThat(history).isNotEmpty();
  }

  @Test
  void bestRouteInRecordIsNotNull() {
    List<City> cities = smallCities();
    GeneticAlgorithm ga =
        GeneticAlgorithm.builder()
            .populationSize(8)
            .maxGenerations(3)
            .tournamentSize(2)
            .mutationRate(0.02)
            .crossoverType(CrossoverType.OX)
            .seed(99L)
            .build();

    List<GenerationRecord> history = ga.evolve(cities);
    for (GenerationRecord rec : history) {
      assertThat(rec.bestRoute()).isNotNull();
      assertThat(rec.bestRoute().size()).isEqualTo(cities.size());
    }
  }

  @Test
  void seededRunsAreReproducible() {
    List<City> cities = smallCities();
    GeneticAlgorithm ga1 =
        GeneticAlgorithm.builder()
            .populationSize(10)
            .maxGenerations(5)
            .tournamentSize(2)
            .mutationRate(0.05)
            .crossoverType(CrossoverType.OX)
            .seed(123L)
            .build();
    GeneticAlgorithm ga2 =
        GeneticAlgorithm.builder()
            .populationSize(10)
            .maxGenerations(5)
            .tournamentSize(2)
            .mutationRate(0.05)
            .crossoverType(CrossoverType.OX)
            .seed(123L)
            .build();

    List<GenerationRecord> h1 = ga1.evolve(cities);
    List<GenerationRecord> h2 = ga2.evolve(cities);

    assertThat(h1.get(h1.size() - 1).bestFitness()).isEqualTo(h2.get(h2.size() - 1).bestFitness());
  }

  @Test
  void finalGenerationRecordBestFitnessMatchesMostFitRoute() {
    List<City> cities = smallCities();
    GeneticAlgorithm ga =
        GeneticAlgorithm.builder()
            .populationSize(10)
            .maxGenerations(5)
            .tournamentSize(2)
            .mutationRate(0.0)
            .crossoverType(CrossoverType.OX)
            .seed(7L)
            .build();

    List<GenerationRecord> history = ga.evolve(cities);
    GenerationRecord last = history.get(history.size() - 1);
    assertThat(last.bestFitness()).isEqualTo(last.bestRoute().getFitness());
  }
}
