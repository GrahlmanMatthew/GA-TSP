package com.grahlman.gatsp.render;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.GenerationRecord;
import com.grahlman.gatsp.palette.Palette;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Renders a convergence (fitness-over-generations) chart for one or more GA runs.
 *
 * <p>Each run draws two lines: best fitness (solid) and average fitness (dashed).
 */
public final class ConvergenceChartRenderer {

  private static final int PADDING_LEFT = 70;
  private static final int PADDING_RIGHT = 20;
  private static final int PADDING_TOP = 30;
  private static final int PADDING_BOTTOM = 50;
  private static final int GRID_LINES = 5;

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

    drawGrid(g, plotW, plotH, maxFitness);
    drawAxesLabels(g, plotW, plotH, maxFitness);
    drawTitle(g, title);

    for (int i = 0; i < runs.size(); i++) {
      int color = Palette.RUN_COLORS[i % Palette.RUN_COLORS.length];
      List<GenerationRecord> run = runs.get(i);
      int gens = run.size();
      drawLine(g, run, gens, plotW, plotH, maxFitness, color, true);
      drawLine(g, run, gens, plotW, plotH, maxFitness, color, false);
    }

    g.dispose();
    return img;
  }

  private static void drawGrid(Graphics2D g, int plotW, int plotH, double maxFitness) {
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
    g.setColor(new Color(color));
    g.setStroke(
        best
            ? new BasicStroke(1.8f)
            : new BasicStroke(
                1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {6f, 4f}, 0f));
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
