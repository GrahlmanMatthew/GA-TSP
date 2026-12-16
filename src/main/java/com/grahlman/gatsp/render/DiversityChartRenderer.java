package com.grahlman.gatsp.render;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.GenerationRecord;
import com.grahlman.gatsp.palette.Palette;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Renders a population-diversity chart: fitness standard deviation over generations.
 *
 * <p>High standard deviation = diverse population; near-zero = converged. A legend in the top-right
 * maps each colour to its run number.
 */
public final class DiversityChartRenderer {

  private static final int PADDING_LEFT = 70;
  private static final int PADDING_RIGHT = 20;
  private static final int PADDING_TOP = 30;
  private static final int PADDING_BOTTOM = 50;
  private static final int GRID_LINES = 5;
  private static final int LEGEND_ROW_H = 18;
  private static final int LEGEND_SWATCH_W = 28;
  private static final int LEGEND_PADDING = 8;

  /**
   * Renders the diversity chart.
   *
   * @param runs one entry per run; each entry is a list of GenerationRecords in order
   * @param title chart title
   * @return a CHART_WIDTH x CHART_HEIGHT TYPE_INT_RGB image
   */
  public static BufferedImage render(List<List<GenerationRecord>> runs, String title) {
    BufferedImage img =
        new BufferedImage(
            Constants.CHART_WIDTH, Constants.CHART_HEIGHT, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = img.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(Palette.WHITE));
    g.fillRect(0, 0, Constants.CHART_WIDTH, Constants.CHART_HEIGHT);

    if (runs.isEmpty() || runs.stream().allMatch(List::isEmpty)) {
      g.dispose();
      return img;
    }

    int plotW = Constants.CHART_WIDTH - PADDING_LEFT - PADDING_RIGHT;
    int plotH = Constants.CHART_HEIGHT - PADDING_TOP - PADDING_BOTTOM;

    double maxStdDev =
        runs.stream()
            .flatMap(List::stream)
            .mapToDouble(GenerationRecord::fitnessStdDev)
            .max()
            .orElse(1.0);
    if (maxStdDev == 0.0) maxStdDev = 1.0;

    drawGrid(g, plotW, plotH);
    drawAxesLabels(g, plotW, plotH, maxStdDev);
    drawTitle(g, title);

    for (int i = 0; i < runs.size(); i++) {
      int color = Palette.RUN_COLORS[i % Palette.RUN_COLORS.length];
      List<GenerationRecord> run = runs.get(i);
      int gens = run.size();
      if (gens < 2) continue;
      g.setColor(new Color(color));
      g.setStroke(new BasicStroke(1.8f));
      for (int j = 0; j < gens - 1; j++) {
        double v0 = run.get(j).fitnessStdDev();
        double v1 = run.get(j + 1).fitnessStdDev();
        int x0 = PADDING_LEFT + (int) ((double) j / (gens - 1) * plotW);
        int x1 = PADDING_LEFT + (int) ((double) (j + 1) / (gens - 1) * plotW);
        int y0 = PADDING_TOP + plotH - (int) (v0 / maxStdDev * plotH);
        int y1 = PADDING_TOP + plotH - (int) (v1 / maxStdDev * plotH);
        g.drawLine(x0, y0, x1, y1);
      }
    }

    drawLegend(g, runs.size());
    g.dispose();
    return img;
  }

  private static void drawLegend(Graphics2D g, int runCount) {
    g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
    FontMetrics fm = g.getFontMetrics();

    int labelMaxW = fm.stringWidth("Run 5");
    int boxW = LEGEND_SWATCH_W + LEGEND_PADDING + labelMaxW + LEGEND_PADDING;
    int boxH = runCount * LEGEND_ROW_H + LEGEND_PADDING * 2;
    int boxX = PADDING_LEFT + (Constants.CHART_WIDTH - PADDING_LEFT - PADDING_RIGHT) - boxW - 10;
    int boxY = PADDING_TOP + 10;

    g.setColor(new Color(0xEEFFFFFF, true));
    g.fillRoundRect(boxX, boxY, boxW, boxH, 6, 6);
    g.setColor(new Color(Palette.GRID));
    g.setStroke(new BasicStroke(1f));
    g.drawRoundRect(boxX, boxY, boxW, boxH, 6, 6);

    for (int i = 0; i < runCount; i++) {
      int color = Palette.RUN_COLORS[i % Palette.RUN_COLORS.length];
      int rowY = boxY + LEGEND_PADDING + i * LEGEND_ROW_H + LEGEND_ROW_H / 2;
      g.setColor(new Color(color));
      g.setStroke(new BasicStroke(1.8f));
      g.drawLine(boxX + LEGEND_PADDING, rowY, boxX + LEGEND_PADDING + LEGEND_SWATCH_W, rowY);
      g.setColor(new Color(Palette.INK));
      g.drawString(
          "Run " + (i + 1), boxX + LEGEND_PADDING + LEGEND_SWATCH_W + 4, rowY + fm.getAscent() / 2);
    }
  }

  private static void drawGrid(Graphics2D g, int plotW, int plotH) {
    g.setColor(new Color(Palette.GRID));
    g.setStroke(new BasicStroke(1f));
    for (int i = 0; i <= GRID_LINES; i++) {
      int y = PADDING_TOP + plotH - (int) ((double) i / GRID_LINES * plotH);
      g.drawLine(PADDING_LEFT, y, PADDING_LEFT + plotW, y);
    }
  }

  private static void drawAxesLabels(Graphics2D g, int plotW, int plotH, double maxStdDev) {
    g.setColor(new Color(Palette.INK));
    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
    for (int i = 0; i <= GRID_LINES; i++) {
      double val = maxStdDev * i / GRID_LINES;
      String label = String.format("%.5f", val);
      int y = PADDING_TOP + plotH - (int) ((double) i / GRID_LINES * plotH);
      g.drawString(label, 2, y + 4);
    }
    String xLabel = "Generation";
    int xLabelW = g.getFontMetrics().stringWidth(xLabel);
    g.drawString(
        xLabel, PADDING_LEFT + plotW / 2 - xLabelW / 2, PADDING_TOP + plotH + PADDING_BOTTOM - 5);
    String yLabel = "Fitness StdDev";
    int yLabelW = g.getFontMetrics().stringWidth(yLabel);
    int yLabelX = PADDING_LEFT / 2 - 5;
    int yLabelY = PADDING_TOP + plotH / 2 + yLabelW / 2;
    java.awt.geom.AffineTransform orig = g.getTransform();
    g.translate(yLabelX, yLabelY);
    g.rotate(-Math.PI / 2);
    g.drawString(yLabel, 0, 0);
    g.setTransform(orig);
  }

  private static void drawTitle(Graphics2D g, String title) {
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
    int titleW = g.getFontMetrics().stringWidth(title);
    g.drawString(title, (Constants.CHART_WIDTH - titleW) / 2, PADDING_TOP - 8);
  }

  private DiversityChartRenderer() {}
}
