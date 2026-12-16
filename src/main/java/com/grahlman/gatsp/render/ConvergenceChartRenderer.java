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
 * Renders a convergence (fitness-over-generations) chart for one or more GA runs.
 *
 * <p>Each run draws two lines: best fitness (solid, full colour) and average fitness (dashed,
 * lightened colour). A legend in the top-right explains each run's colour and line style.
 */
public final class ConvergenceChartRenderer {

  private static final int PADDING_LEFT = 70;
  private static final int PADDING_RIGHT = 20;
  private static final int PADDING_TOP = 30;
  private static final int PADDING_BOTTOM = 50;
  private static final int GRID_LINES = 5;
  private static final int LEGEND_ROW_H = 18;
  private static final int LEGEND_SWATCH_W = 32;
  private static final int LEGEND_PADDING = 8;

  /** Blend factor toward white for avg lines: 0 = no change, 1 = pure white. */
  private static final float AVG_LIGHTEN = 0.55f;

  /**
   * Renders a convergence chart for the given runs.
   *
   * @param runs one entry per run; each entry is a list of GenerationRecords in order
   * @param title chart title drawn at the top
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

    double maxFitness =
        runs.stream()
            .flatMap(List::stream)
            .mapToDouble(r -> Math.max(r.bestFitness(), r.averageFitness()))
            .max()
            .orElse(1.0);

    drawGrid(g, plotW, plotH);
    drawAxesLabels(g, plotW, plotH, maxFitness);
    drawTitle(g, title);

    for (int i = 0; i < runs.size(); i++) {
      int color = Palette.RUN_COLORS[i % Palette.RUN_COLORS.length];
      List<GenerationRecord> run = runs.get(i);
      int gens = run.size();
      drawLine(g, run, gens, plotW, plotH, maxFitness, color, true);
      drawLine(g, run, gens, plotW, plotH, maxFitness, color, false);
    }

    drawLegend(g, runs.size());
    g.dispose();
    return img;
  }

  /** Blend {@code color} toward white by {@code AVG_LIGHTEN} to produce the avg-line colour. */
  private static Color lighten(int color) {
    Color c = new Color(color);
    int r = (int) (c.getRed() + (255 - c.getRed()) * AVG_LIGHTEN);
    int gv = (int) (c.getGreen() + (255 - c.getGreen()) * AVG_LIGHTEN);
    int b = (int) (c.getBlue() + (255 - c.getBlue()) * AVG_LIGHTEN);
    return new Color(r, gv, b);
  }

  private static void drawLegend(Graphics2D g, int runCount) {
    g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
    FontMetrics fm = g.getFontMetrics();

    // Two rows per run: "Run N — best" (solid) and "Run N — avg" (dashed)
    int rows = runCount * 2;
    int labelMaxW = fm.stringWidth("Run 5 — avg");
    int boxW = LEGEND_SWATCH_W + LEGEND_PADDING + labelMaxW + LEGEND_PADDING;
    int boxH = rows * LEGEND_ROW_H + LEGEND_PADDING * 2;
    int boxX = PADDING_LEFT + (Constants.CHART_WIDTH - PADDING_LEFT - PADDING_RIGHT) - boxW - 10;
    int boxY = PADDING_TOP + 10;

    g.setColor(new Color(0xEEFFFFFF, true));
    g.fillRoundRect(boxX, boxY, boxW, boxH, 6, 6);
    g.setColor(new Color(Palette.GRID));
    g.setStroke(new BasicStroke(1f));
    g.drawRoundRect(boxX, boxY, boxW, boxH, 6, 6);

    for (int i = 0; i < runCount; i++) {
      int color = Palette.RUN_COLORS[i % Palette.RUN_COLORS.length];

      // Best row (solid, full colour)
      int rowY = boxY + LEGEND_PADDING + i * 2 * LEGEND_ROW_H + LEGEND_ROW_H / 2;
      g.setColor(new Color(color));
      g.setStroke(new BasicStroke(2f));
      g.drawLine(boxX + LEGEND_PADDING, rowY, boxX + LEGEND_PADDING + LEGEND_SWATCH_W, rowY);
      g.setColor(new Color(Palette.INK));
      g.drawString(
          "Run " + (i + 1) + " — best",
          boxX + LEGEND_PADDING + LEGEND_SWATCH_W + 4,
          rowY + fm.getAscent() / 2);

      // Avg row (thin solid, lightened colour)
      int rowY2 = rowY + LEGEND_ROW_H;
      g.setColor(lighten(color));
      g.setStroke(new BasicStroke(1f));
      g.drawLine(boxX + LEGEND_PADDING, rowY2, boxX + LEGEND_PADDING + LEGEND_SWATCH_W, rowY2);
      g.setColor(new Color(Palette.INK));
      g.drawString(
          "Run " + (i + 1) + " — avg",
          boxX + LEGEND_PADDING + LEGEND_SWATCH_W + 4,
          rowY2 + fm.getAscent() / 2);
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

  private static void drawAxesLabels(Graphics2D g, int plotW, int plotH, double maxFitness) {
    g.setColor(new Color(Palette.INK));
    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
    for (int i = 0; i <= GRID_LINES; i++) {
      double val = maxFitness * i / GRID_LINES;
      String label = String.format("%.4f", val);
      int y = PADDING_TOP + plotH - (int) ((double) i / GRID_LINES * plotH);
      g.drawString(label, 2, y + 4);
    }
    String xLabel = "Generation";
    int xLabelW = g.getFontMetrics().stringWidth(xLabel);
    g.drawString(
        xLabel, PADDING_LEFT + plotW / 2 - xLabelW / 2, PADDING_TOP + plotH + PADDING_BOTTOM - 5);
  }

  private static void drawTitle(Graphics2D g, String title) {
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
    int titleW = g.getFontMetrics().stringWidth(title);
    g.drawString(title, (Constants.CHART_WIDTH - titleW) / 2, PADDING_TOP - 8);
  }

  private static void drawLine(
      Graphics2D g,
      List<GenerationRecord> run,
      int gens,
      int plotW,
      int plotH,
      double maxFitness,
      int color,
      boolean best) {
    if (gens < 2) return;
    if (best) {
      g.setColor(new Color(color));
      g.setStroke(new BasicStroke(2f));
    } else {
      g.setColor(lighten(color));
      g.setStroke(new BasicStroke(1f));
    }
    for (int i = 0; i < gens - 1; i++) {
      double v0 = best ? run.get(i).bestFitness() : run.get(i).averageFitness();
      double v1 = best ? run.get(i + 1).bestFitness() : run.get(i + 1).averageFitness();
      int x0 = PADDING_LEFT + (int) ((double) i / (gens - 1) * plotW);
      int x1 = PADDING_LEFT + (int) ((double) (i + 1) / (gens - 1) * plotW);
      int y0 = PADDING_TOP + plotH - (int) (v0 / maxFitness * plotH);
      int y1 = PADDING_TOP + plotH - (int) (v1 / maxFitness * plotH);
      g.drawLine(x0, y0, x1, y1);
    }
  }

  private ConvergenceChartRenderer() {}
}
