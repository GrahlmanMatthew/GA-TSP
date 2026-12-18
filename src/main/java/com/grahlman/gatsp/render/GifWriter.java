package com.grahlman.gatsp.render;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.GenerationRecord;
import com.madgag.gif.fmsware.AnimatedGifEncoder;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes an animated GIF showing the best route evolving across generations.
 *
 * <p>Option A: best-route-only morph — each frame renders the best route found up to that
 * generation, so the viewer watches the tour gradually shrink and straighten. The final state is
 * held for several extra frames before looping.
 */
public final class GifWriter {

  /**
   * Encodes a route-evolution GIF and writes it to the given stream.
   *
   * @param cities all cities in the problem (determines coordinate bounds)
   * @param records per-generation records in ascending generation order
   * @param out destination stream; the caller is responsible for closing it
   * @throws UncheckedIOException if writing fails
   */
  public static void write(List<City> cities, List<GenerationRecord> records, OutputStream out) {
    if (records.isEmpty()) return;

    AnimatedGifEncoder encoder = new AnimatedGifEncoder();
    try {
      encoder.start(out);
      encoder.setRepeat(0);
      encoder.setQuality(1);

      GenerationRecord lastRec = null;
      for (int idx : sampleIndices(records.size(), Constants.GIF_FRAME_COUNT)) {
        lastRec = records.get(idx);
        String overlay =
            String.format("gen %d  dist %.1f", lastRec.generation(), 1.0 / lastRec.bestFitness());
        BufferedImage frame = TourMapRenderer.render(cities, lastRec.bestRoute(), overlay);
        encoder.setDelay(Constants.GIF_FRAME_DELAY_MS / 10);
        encoder.addFrame(frame);
      }

      // Hold final frame: GIF_END_REPEAT_FRAMES still frames with long pause
      if (lastRec != null) {
        String overlay =
            String.format("gen %d  dist %.1f", lastRec.generation(), 1.0 / lastRec.bestFitness());
        BufferedImage finalFrame = TourMapRenderer.render(cities, lastRec.bestRoute(), overlay);
        int finalDelay = Constants.GIF_FINAL_FRAME_DELAY_MS / 10;
        for (int e = 0; e < Constants.GIF_END_REPEAT_FRAMES; e++) {
          encoder.setDelay(finalDelay);
          encoder.addFrame(finalFrame);
        }
      }

      encoder.finish();
    } catch (Exception e) {
      throw new UncheckedIOException("Failed to write animated GIF", new IOException(e));
    }
  }

  /**
   * Picks which generations become frames. Quadratic ease-in: the tour untangles within the first
   * few generations, so early generations get nearly one frame each while later (slow) progress is
   * sampled sparsely.
   *
   * @return strictly ascending record indices, always starting at 0 and ending at the last record
   */
  static List<Integer> sampleIndices(int recordCount, int maxFrames) {
    int frameCount = Math.min(maxFrames, recordCount);
    List<Integer> indices = new ArrayList<>();
    if (frameCount == 1) {
      indices.add(recordCount - 1);
      return indices;
    }
    if (recordCount <= maxFrames) {
      for (int i = 0; i < recordCount; i++) {
        indices.add(i);
      }
      return indices;
    }
    int previous = -1;
    for (int i = 0; i < frameCount; i++) {
      double t = (double) i / (frameCount - 1);
      int idx = (int) Math.round(t * t * (recordCount - 1));
      if (idx > previous) {
        indices.add(idx);
        previous = idx;
      }
    }
    return indices;
  }

  private GifWriter() {}
}
