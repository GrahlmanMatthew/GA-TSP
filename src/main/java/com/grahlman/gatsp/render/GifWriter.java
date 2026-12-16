package com.grahlman.gatsp.render;

import com.grahlman.gatsp.config.Constants;
import com.grahlman.gatsp.model.City;
import com.grahlman.gatsp.model.GenerationRecord;
import com.madgag.gif.fmsware.AnimatedGifEncoder;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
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

    int frameCount = Math.min(Constants.GIF_FRAME_COUNT, records.size());
    double step = (double) records.size() / frameCount;

    AnimatedGifEncoder encoder = new AnimatedGifEncoder();
    try {
      encoder.start(out);
      encoder.setRepeat(0);
      encoder.setQuality(1);

      GenerationRecord lastRec = null;
      for (int i = 0; i < frameCount; i++) {
        int idx = (int) (i * step);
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

  private GifWriter() {}
}
