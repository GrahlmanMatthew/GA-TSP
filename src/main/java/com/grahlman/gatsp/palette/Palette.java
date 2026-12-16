package com.grahlman.gatsp.palette;

/** Named ARGB colour constants for all rendered output. */
public final class Palette {

  public static final int WHITE = 0xFFFFFFFF;
  public static final int INK = 0xFF2C3E50;
  public static final int GRID = 0xFFECF0F1;

  /** Per-run colours for convergence and diversity charts (up to 5 runs). */
  public static final int[] RUN_COLORS = {
    0xFF3498DB, // run 0 — sky blue
    0xFFE74C3C, // run 1 — warm red
    0xFF2ECC71, // run 2 — emerald green
    0xFFF39C12, // run 3 — amber
    0xFF9B59B6, // run 4 — purple
  };

  private Palette() {}
}
