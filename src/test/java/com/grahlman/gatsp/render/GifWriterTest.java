package com.grahlman.gatsp.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.GenerationRecord;
import com.grahlman.gatsp.model.Route;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GifWriterTest {

  @Test
  void writtenBytesStartWithGifHeader() throws Exception {
    List<City> cities = List.of(new City(0, 0), new City(3, 0), new City(3, 4));
    Route route = new Route(cities);
    List<GenerationRecord> records = buildRecords(cities, route, 5);

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    GifWriter.write(cities, records, out);

    byte[] bytes = out.toByteArray();
    assertThat(bytes).hasSizeGreaterThan(6);
    // GIF magic bytes: GIF87a or GIF89a
    assertThat(new String(bytes, 0, 6)).startsWith("GIF");
  }

  @Test
  void writeProducesNonEmptyOutput() throws Exception {
    List<City> cities = List.of(new City(0, 0), new City(3, 0), new City(3, 4));
    Route route = new Route(cities);
    List<GenerationRecord> records = buildRecords(cities, route, 3);

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    GifWriter.write(cities, records, out);

    assertThat(out.size()).isGreaterThan(100);
  }

  private static List<GenerationRecord> buildRecords(List<City> cities, Route route, int count) {
    List<GenerationRecord> records = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      records.add(new GenerationRecord(i, 0.01 + i * 0.001, 0.009 + i * 0.001, 0.001, route));
    }
    return records;
  }
}
