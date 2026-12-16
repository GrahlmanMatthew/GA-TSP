package com.grahlman.gatsp.render;

import static org.assertj.core.api.Assertions.assertThat;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.Route;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

class TourMapRendererTest {

  private static final List<City> THREE_CITIES =
      List.of(new City(0, 0), new City(3, 0), new City(3, 4));
  private static final Route ROUTE = new Route(THREE_CITIES);

  @Test
  void outputHasCorrectDimensions() {
    BufferedImage img = TourMapRenderer.render(THREE_CITIES, ROUTE, null);
    assertThat(img.getWidth()).isEqualTo(Constants.IMAGE_WIDTH);
    assertThat(img.getHeight()).isEqualTo(Constants.IMAGE_HEIGHT);
  }

  @Test
  void outputTypeIsIntRgb() {
    BufferedImage img = TourMapRenderer.render(THREE_CITIES, ROUTE, null);
    assertThat(img.getType()).isEqualTo(BufferedImage.TYPE_INT_RGB);
  }

  @Test
  void backgroundIsWhite() {
    BufferedImage img = TourMapRenderer.render(THREE_CITIES, ROUTE, null);
    assertThat(img.getRGB(0, 0)).isEqualTo(0xFFFFFFFF);
    assertThat(img.getRGB(Constants.IMAGE_WIDTH - 1, Constants.IMAGE_HEIGHT - 1))
        .isEqualTo(0xFFFFFFFF);
  }
}
