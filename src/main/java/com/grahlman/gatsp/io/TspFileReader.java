package com.grahlman.gatsp.io;

import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.TspProblem;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Parses a TSPLIB .tsp file into a {@link TspFileReaderResult}. */
public final class TspFileReader {

  private TspFileReader() {}

  public record TspFileReaderResult(TspProblem problem, List<City> cities) {}

  /**
   * Reads a TSPLIB .tsp file and returns the parsed problem and city list.
   *
   * @throws UncheckedIOException if the file cannot be read
   */
  public static TspFileReaderResult read(Path file) {
    try (BufferedReader reader = Files.newBufferedReader(file)) {
      return parse(reader);
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to read TSP file: " + file, e);
    }
  }

  private static TspFileReaderResult parse(BufferedReader reader) throws IOException {
    String name = "";
    String comments = "";
    String type = "";
    String edgeWT = "";
    int dimension = 0;

    String line;
    // Determines how to classify information being read in
    while ((line = reader.readLine()) != null) {
      if (line.contains("NAME:")) {
        name = line.substring(line.indexOf(':') + 1);
      } else if (line.contains("COMMENT :")) {
        comments += line.substring(line.indexOf(':') + 1).trim() + " - ";
      } else if (line.contains("COMMENT:")) {
        comments += line.substring(line.indexOf(':') + 1).trim();
      } else if (line.contains("TYPE:") && !line.contains("EDGE_WEIGHT_TYPE:")) {
        type = line.substring(line.indexOf(':') + 1).trim();
      } else if (line.contains("DIMENSION:")) {
        dimension = Integer.parseInt(line.substring(line.indexOf(':') + 1).trim());
      } else if (line.contains("EDGE_WEIGHT_TYPE:")) {
        edgeWT = line.substring(line.indexOf(':') + 1).trim();
      } else if (line.contains("NODE_COORD_SECTION")) {
        break;
      }
    }

    TspProblem problem = new TspProblem(name, dimension, comments, type, edgeWT);

    // Reads in x,y coordinates
    List<City> cities = new ArrayList<>();
    while ((line = reader.readLine()) != null) {
      line = line.trim();
      if (line.isEmpty() || line.equals("EOF")) {
        break;
      }
      String[] parts = line.split("\\s+");
      float x = Float.parseFloat(parts[1]);
      float y = Float.parseFloat(parts[2]);
      cities.add(new City(x, y));
    }

    return new TspFileReaderResult(problem, List.copyOf(cities));
  }
}
