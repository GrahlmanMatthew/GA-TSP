package com.grahlman.gatsp.config;

/** Fixed values that never change at runtime. */
public final class Constants {

  private Constants() {}

  public static final double OX_SUBSET_FRACTION = 0.30;
  public static final int IMAGE_WIDTH = 800;
  public static final int IMAGE_HEIGHT = 800;
  public static final int CHART_WIDTH = 900;
  public static final int CHART_HEIGHT = 500;
  public static final int GIF_FRAME_COUNT = 90;

  /** Delay per animation frame in milliseconds (AnimatedGifEncoder takes centiseconds). */
  public static final int GIF_FRAME_DELAY_MS = 1200;

  /** Delay for the final frame before the loop restarts. */
  public static final int GIF_FINAL_FRAME_DELAY_MS = 4000;

  /** Number of extra still frames appended after the last animation frame. */
  public static final int GIF_END_REPEAT_FRAMES = 4;

  public static final int CITY_NODE_RADIUS = 5;
  public static final int START_NODE_RADIUS = 8;
}
