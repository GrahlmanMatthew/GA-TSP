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

  @Test
  void sampleIndicesAreDenseEarlyAndSparseLate() {
    List<Integer> indices = GifWriter.sampleIndices(300, 60);

    assertThat(indices.get(0)).isZero();
    assertThat(indices.get(indices.size() - 1)).isEqualTo(299);
    assertThat(indices).isSorted().doesNotHaveDuplicates();

    int firstGap = indices.get(1) - indices.get(0);
    int lastGap = indices.get(indices.size() - 1) - indices.get(indices.size() - 2);
    assertThat(firstGap).isLessThan(lastGap);
    long inFirstTenPercent = indices.stream().filter(i -> i < 30).count();
    assertThat(inFirstTenPercent).isGreaterThanOrEqualTo(15);
  }

  @Test
  void sampleIndicesNeverExceedRecordCount() {
    assertThat(GifWriter.sampleIndices(5, 60)).containsExactly(0, 1, 2, 3, 4);
  }

  private static List<GenerationRecord> buildRecords(List<City> cities, Route route, int count) {
    List<GenerationRecord> records = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      records.add(new GenerationRecord(i, 0.01 + i * 0.001, 0.009 + i * 0.001, 0.001, route));
    }
    return records;
  }
}
