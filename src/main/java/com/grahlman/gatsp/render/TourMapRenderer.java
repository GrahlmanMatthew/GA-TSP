package com.grahlman.gatsp.render;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.Route;
import com.grahlman.gatsp.palette.Palette;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

/** Renders a tour map: city nodes and route lines on a white background. */
public final class TourMapRenderer {

  private static final int PADDING = 40;
  private static final int INNER = Constants.IMAGE_WIDTH - 2 * PADDING;

  /**
   * Renders the given cities and route to an 800x800 RGB image.
   *
   * @param cities all cities in the problem (used to determine coordinate bounds)
   * @param route the tour to draw
   * @param overlay optional text overlay drawn in the bottom-left corner; null to omit
   * @return an 800x800 TYPE_INT_RGB BufferedImage
   */
  public static BufferedImage render(List<City> cities, Route route, String overlay) {
    BufferedImage img =
        new BufferedImage(
            Constants.IMAGE_WIDTH, Constants.IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = img.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g.setColor(new Color(Palette.WHITE));
    g.fillRect(0, 0, Constants.IMAGE_WIDTH, Constants.IMAGE_HEIGHT);

    if (cities.isEmpty()) {
      g.dispose();
      return img;
    }

    float minX = cities.stream().map(City::x).min(Float::compare).orElse(0f);
    float maxX = cities.stream().map(City::x).max(Float::compare).orElse(1f);
    float minY = cities.stream().map(City::y).min(Float::compare).orElse(0f);
    float maxY = cities.stream().map(City::y).max(Float::compare).orElse(1f);
    float rangeX = maxX - minX == 0 ? 1 : maxX - minX;
    float rangeY = maxY - minY == 0 ? 1 : maxY - minY;

    g.setColor(new Color(Palette.INK));
    g.setStroke(new BasicStroke(1.5f));

    List<City> tour = route.cities();
    for (int i = 0; i < tour.size(); i++) {
      City from = tour.get(i);
      City to = tour.get((i + 1) % tour.size());
      g.drawLine(
          toPixelX(from.x(), minX, rangeX),
          toPixelY(from.y(), minY, rangeY),
          toPixelX(to.x(), minX, rangeX),
          toPixelY(to.y(), minY, rangeY));
    }

    for (City city : cities) {
      int cx = toPixelX(city.x(), minX, rangeX);
      int cy = toPixelY(city.y(), minY, rangeY);
      g.fillOval(
          cx - Constants.CITY_NODE_RADIUS,
          cy - Constants.CITY_NODE_RADIUS,
          Constants.CITY_NODE_RADIUS * 2,
          Constants.CITY_NODE_RADIUS * 2);
    }

    if (overlay != null) {
      drawOverlay(g, overlay);
    }

    g.dispose();
    return img;
  }

  private static void drawOverlay(Graphics2D g, String text) {
    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    int margin = 8;
    int textWidth = g.getFontMetrics().stringWidth(text) + margin * 2;
    int textHeight = g.getFontMetrics().getHeight() + margin;
    int y = Constants.IMAGE_HEIGHT - textHeight - margin;
    g.setColor(new Color(0xCCFFFFFF, true));
    g.fillRect(margin, y, textWidth, textHeight);
    g.setColor(new Color(Palette.INK));
    g.drawString(text, margin * 2, y + g.getFontMetrics().getAscent() + margin / 2);
  }

  private static int toPixelX(float x, float minX, float rangeX) {
    return PADDING + (int) ((x - minX) / rangeX * INNER);
  }

  private static int toPixelY(float y, float minY, float rangeY) {
    return PADDING + (int) ((1f - (y - minY) / rangeY) * INNER);
  }

  private TourMapRenderer() {}
}
