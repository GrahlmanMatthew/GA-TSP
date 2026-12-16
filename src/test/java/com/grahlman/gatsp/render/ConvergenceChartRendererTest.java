package com.grahlman.gatsp.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.GenerationRecord;
import com.grahlman.gatsp.model.Route;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConvergenceChartRendererTest {

  private static final List<GenerationRecord> RECORDS =
      List.of(
          new GenerationRecord(0, 0.01, 0.009, 0.001, makeRoute()),
          new GenerationRecord(1, 0.011, 0.0095, 0.0005, makeRoute()),
          new GenerationRecord(2, 0.012, 0.011, 0.0003, makeRoute()));

  @Test
  void outputHasCorrectDimensions() {
    BufferedImage img = ConvergenceChartRenderer.render(List.of(RECORDS), "Test");
    assertThat(img.getWidth()).isEqualTo(Constants.CHART_WIDTH);
    assertThat(img.getHeight()).isEqualTo(Constants.CHART_HEIGHT);
  }

  @Test
  void outputTypeIsIntRgb() {
    BufferedImage img = ConvergenceChartRenderer.render(List.of(RECORDS), "Test");
    assertThat(img.getType()).isEqualTo(BufferedImage.TYPE_INT_RGB);
  }

  @Test
  void backgroundIsWhite() {
    BufferedImage img = ConvergenceChartRenderer.render(List.of(RECORDS), "Test");
    assertThat(img.getRGB(0, 0)).isEqualTo(0xFFFFFFFF);
  }

  private static Route makeRoute() {
    return new Route(
        List.of(
            new com.grahlman.gatsp.model.City(0, 0),
            new com.grahlman.gatsp.model.City(3, 0),
            new com.grahlman.gatsp.model.City(3, 4)));
  }
}
