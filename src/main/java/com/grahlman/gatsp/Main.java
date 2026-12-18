package com.grahlman.gatsp;

import com.grahlman.gatsp.config.Settings;
import com.grahlman.gatsp.io.TspFileReader;
import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.CrossoverType;
import com.grahlman.gatsp.model.GenerationRecord;
import com.grahlman.gatsp.model.GeneticAlgorithm;
import com.grahlman.gatsp.model.Route;
import com.grahlman.gatsp.render.ConvergenceChartRenderer;
import com.grahlman.gatsp.render.DiversityChartRenderer;
import com.grahlman.gatsp.render.GifWriter;
import com.grahlman.gatsp.render.TourMapRenderer;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Entry point. Parses CLI args, runs the GA, and writes output images. */
public class Main {

  private static final Logger LOG = LoggerFactory.getLogger(Main.class);

  public static void main(String[] args) {
    run(args);
  }

  /**
   * Parses args, executes all GA runs, and writes output files.
   *
   * <p>Split from main() so integration tests can call it without spawning a process.
   */
  public static void run(String[] args) {
    LOG.info("GA-TSP 1.0.1 - starting");
    Settings settings = Settings.fromArgs(args);
    LOG.info(
        "Settings loaded: file={} pop={} gens={} runs={}",
        settings.inputFile(),
        settings.populationSize(),
        settings.numGenerations(),
        settings.numRuns());

    TspFileReader.TspFileReaderResult result = TspFileReader.read(settings.inputFile());
    List<City> cities = result.cities();
    LOG.info("Loaded TSP: {} ({} cities)", result.problem().name(), cities.size());

    CrossoverType crossoverType =
        "uox".equalsIgnoreCase(settings.crossoverType()) ? CrossoverType.UOX : CrossoverType.OX;

    List<List<GenerationRecord>> allRuns = new ArrayList<>();
    Route overallBest = null;
    double overallBestFitness = 0.0;
    int bestRunIndex = 0;

    for (int r = 0; r < settings.numRuns(); r++) {
      long runSeed = settings.seed() + (long) r * 100;
      GeneticAlgorithm ga =
          GeneticAlgorithm.builder()
              .populationSize(settings.populationSize())
              .maxGenerations(settings.numGenerations())
              .tournamentSize(settings.tournamentSize())
              .mutationRate(settings.mutationRate())
              .crossoverType(crossoverType)
              .seed(runSeed)
              .build();

      List<GenerationRecord> records = ga.evolve(cities);
      allRuns.add(records);

      Route runBest = records.get(records.size() - 1).bestRoute();
      double runBestFitness = runBest.getFitness();
      if (runBestFitness > overallBestFitness) {
        overallBestFitness = runBestFitness;
        overallBest = runBest;
        bestRunIndex = r;
      }
      LOG.info(
          "Run {}/{} done - best dist: {}",
          r + 1,
          settings.numRuns(),
          String.format("%.1f", 1.0 / runBestFitness));
    }

    writeOutputs(
        settings,
        cities,
        allRuns,
        overallBest,
        resolveGifRun(settings, bestRunIndex, allRuns.size()));
    LOG.info("GA-TSP done - output written to {}", settings.outputDir());
  }

  private static int resolveGifRun(Settings s, int autoIndex, int runCount) {
    return s.gifRunIndex() >= 0 ? Math.min(s.gifRunIndex(), runCount - 1) : autoIndex;
  }

  private static void writeOutputs(
      Settings settings,
      List<City> cities,
      List<List<GenerationRecord>> allRuns,
      Route bestRoute,
      int gifRunIndex) {
    Path outDir = settings.outputDir();
    try {
      Files.createDirectories(outDir);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create output directory: " + outDir, e);
    }

    // Tour map: distance shown top-left; start node labelled in render
    writePng(TourMapRenderer.render(cities, bestRoute, null), outDir.resolve("tour_map.png"));
    writePng(
        ConvergenceChartRenderer.render(allRuns, "Convergence"), outDir.resolve("convergence.png"));
    writePng(
        DiversityChartRenderer.render(allRuns, "Population Diversity (Fitness Std Dev)"),
        outDir.resolve("diversity.png"));

    try (FileOutputStream fos = new FileOutputStream(outDir.resolve("evolution.gif").toFile())) {
      GifWriter.write(cities, allRuns.get(gifRunIndex), fos);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write evolution GIF", e);
    }
  }

  private static void writePng(BufferedImage img, Path path) {
    try {
      ImageIO.write(img, "PNG", path.toFile());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write PNG: " + path, e);
    }
  }
}
