package com.grahlman.gatsp.render;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.Route;
import com.grahlman.gatsp.palette.Palette;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

/** Renders a tour map: city nodes and route lines on a white background. */
public final class TourMapRenderer {

  private static final int PADDING = 40;
  private static final int INNER = Constants.IMAGE_WIDTH - 2 * PADDING;
  private static final Color COLOR_INK = new Color(Palette.INK);
  private static final Color COLOR_START = new Color(0xFFE74C3C, true); // warm red

  /**
   * Renders the given cities and route to an 800x800 RGB image.
   *
   * <p>The start node is always {@code cities.get(0)} (city #1 in the TSPLIB file), so the same
   * physical location is highlighted red in every frame and in the final tour map.
   *
   * @param cities all cities in the problem (determines coordinate bounds and the start node)
   * @param route the tour to draw
   * @param overlay optional text drawn bottom-left; null to omit (used by GifWriter for gen/dist)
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

    // Start node is always city #1 from the problem definition (cities.get(0)), so it stays
    // at the same screen position regardless of which route or run is being rendered.
    City startCity = cities.get(0);

    drawRouteLines(g, route.cities(), minX, rangeX, minY, rangeY);
    drawCityNodes(g, cities, startCity, minX, rangeX, minY, rangeY);
    drawDistanceLabel(g, route);
    drawStartLegend(g);

    if (overlay != null) {
      drawOverlay(g, overlay);
    }

    g.dispose();
    return img;
  }

  private static void drawRouteLines(
      Graphics2D g, List<City> tour, float minX, float rangeX, float minY, float rangeY) {
    g.setColor(COLOR_INK);
    g.setStroke(new BasicStroke(1.5f));
    for (int i = 0; i < tour.size(); i++) {
      City from = tour.get(i);
      City to = tour.get((i + 1) % tour.size());
      g.drawLine(
          toPixelX(from.x(), minX, rangeX), toPixelY(from.y(), minY, rangeY),
          toPixelX(to.x(), minX, rangeX), toPixelY(to.y(), minY, rangeY));
    }
  }

  private static void drawCityNodes(
      Graphics2D g,
      List<City> cities,
      City startCity,
      float minX,
      float rangeX,
      float minY,
      float rangeY) {
    g.setColor(COLOR_INK);
    for (City city : cities) {
      if (city.equals(startCity)) continue;
      int cx = toPixelX(city.x(), minX, rangeX);
      int cy = toPixelY(city.y(), minY, rangeY);
      g.fillOval(
          cx - Constants.CITY_NODE_RADIUS,
          cy - Constants.CITY_NODE_RADIUS,
          Constants.CITY_NODE_RADIUS * 2,
          Constants.CITY_NODE_RADIUS * 2);
    }

    // Start city: larger red dot, drawn on top of the route lines
    int sx = toPixelX(startCity.x(), minX, rangeX);
    int sy = toPixelY(startCity.y(), minY, rangeY);
    g.setColor(COLOR_START);
    g.fillOval(
        sx - Constants.START_NODE_RADIUS,
        sy - Constants.START_NODE_RADIUS,
        Constants.START_NODE_RADIUS * 2,
        Constants.START_NODE_RADIUS * 2);
  }

  /** Small bottom-right legend: red dot = Start. */
  private static void drawStartLegend(Graphics2D g) {
    int margin = 8;
    int dotR = 5;
    g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
    FontMetrics fm = g.getFontMetrics();
    String label = "Start";
    int textW = fm.stringWidth(label);
    int boxW = dotR * 2 + 6 + textW + margin * 2;
    int boxH = fm.getHeight() + margin;
    int boxX = Constants.IMAGE_WIDTH - boxW - margin;
    int boxY = Constants.IMAGE_HEIGHT - boxH - margin;

    g.setColor(new Color(0xCCFFFFFF, true));
    g.fillRect(boxX, boxY, boxW, boxH);

    int dotX = boxX + margin + dotR;
    int dotY = boxY + boxH / 2;
    g.setColor(COLOR_START);
    g.fillOval(dotX - dotR, dotY - dotR, dotR * 2, dotR * 2);

    g.setColor(COLOR_INK);
    g.drawString(label, dotX + dotR + 4, dotY + fm.getAscent() / 2);
  }

  private static void drawDistanceLabel(Graphics2D g, Route route) {
    String text = String.format("Distance: %.1f", route.getDistance());
    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    FontMetrics fm = g.getFontMetrics();
    int margin = 8;
    int textW = fm.stringWidth(text) + margin * 2;
    int textH = fm.getHeight() + margin;
    g.setColor(new Color(0xCCFFFFFF, true));
    g.fillRect(margin, margin, textW, textH);
    g.setColor(COLOR_INK);
    g.drawString(text, margin * 2, margin + fm.getAscent() + margin / 2);
  }

  private static void drawOverlay(Graphics2D g, String text) {
    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    FontMetrics fm = g.getFontMetrics();
    int margin = 8;
    int textW = fm.stringWidth(text) + margin * 2;
    int textH = fm.getHeight() + margin;
    int y = Constants.IMAGE_HEIGHT - textH - margin;
    // Offset right enough to avoid colliding with the start legend
    int x = margin;
    g.setColor(new Color(0xCCFFFFFF, true));
    g.fillRect(x, y, textW, textH);
    g.setColor(COLOR_INK);
    g.drawString(text, x + margin, y + fm.getAscent() + margin / 2);
  }

  private static int toPixelX(float x, float minX, float rangeX) {
    return PADDING + (int) ((x - minX) / rangeX * INNER);
  }

  private static int toPixelY(float y, float minY, float rangeY) {
    return PADDING + (int) ((1f - (y - minY) / rangeY) * INNER);
  }

  private TourMapRenderer() {}
}
