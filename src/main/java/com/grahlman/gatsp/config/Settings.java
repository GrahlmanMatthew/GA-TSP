package com.grahlman.gatsp.config;

import java.nio.file.Path;

/**
 * Tunable GA parameters parsed from CLI args.
 *
 * <p>The {@code crossoverType} field uses a String ("ox" or "uox") pending replacement with {@code
 * com.grahlman.gatsp.model.CrossoverType} once Group A is merged.
 */
public record Settings(
    Path inputFile,
    int numRuns,
    int seed,
    int populationSize,
    int numGenerations,
    int tournamentSize,
    String crossoverType,
    double crossoverRate,
    double mutationRate,
    boolean elitism,
    int gifRunIndex,
    Path outputDir) {

  /** Parses {@code --key value} pairs from CLI args. */
  public static Settings fromArgs(String[] args) {
    Path inputFile = null;
    int numRuns = 1;
    int seed = 42;
    int populationSize = 100;
    int numGenerations = 200;
    int tournamentSize = 5;
    String crossoverType = "ox";
    double crossoverRate = 0.95;
    double mutationRate = 0.05;
    boolean elitism = false;
    int gifRunIndex = -1; // -1 = auto-select globally best run
    Path outputDir = Path.of("output");

    for (int i = 0; i < args.length; i++) {
      switch (args[i]) {
        case "--file" -> inputFile = Path.of(nextArg(args, i++, "--file"));
        case "--runs" -> numRuns = parseInt(args, i++, "--runs");
        case "--seed" -> seed = parseInt(args, i++, "--seed");
        case "--pop" -> populationSize = parseInt(args, i++, "--pop");
        case "--gens" -> numGenerations = parseInt(args, i++, "--gens");
        case "--tourn" -> tournamentSize = parseInt(args, i++, "--tourn");
        case "--crossover" -> crossoverType = nextArg(args, i++, "--crossover");
        case "--crossover-rate" ->
            crossoverRate = parseDouble(args, i++, "--crossover-rate") / 100.0;
        case "--mutation-rate" -> mutationRate = parseDouble(args, i++, "--mutation-rate") / 100.0;
        case "--elitism" -> elitism = true;
        case "--gif-run" -> gifRunIndex = parseInt(args, i++, "--gif-run");
        case "--output" -> outputDir = Path.of(nextArg(args, i++, "--output"));
        default -> throw new IllegalArgumentException("Unknown flag: " + args[i]);
      }
    }

    if (inputFile == null) {
      throw new IllegalArgumentException("--file is required");
    }

    return new Settings(
        inputFile,
        numRuns,
        seed,
        populationSize,
        numGenerations,
        tournamentSize,
        crossoverType,
        crossoverRate,
        mutationRate,
        elitism,
        gifRunIndex,
        outputDir);
  }

  private static String nextArg(String[] args, int flagIndex, String flag) {
    int valueIndex = flagIndex + 1;
    if (valueIndex >= args.length) {
      throw new IllegalArgumentException(flag + " requires a value");
    }
    return args[valueIndex];
  }

  private static int parseInt(String[] args, int flagIndex, String flag) {
    String raw = nextArg(args, flagIndex, flag);
    try {
      return Integer.parseInt(raw);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(flag + " must be an integer, got: " + raw);
    }
  }

  private static double parseDouble(String[] args, int flagIndex, String flag) {
    String raw = nextArg(args, flagIndex, flag);
    try {
      return Double.parseDouble(raw);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(flag + " must be a number, got: " + raw);
    }
  }
}
