package graphics;

import static java.awt.AlphaComposite.SRC_OVER;
import static java.awt.AlphaComposite.getInstance;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.VolatileImage;
import static java.awt.image.VolatileImage.IMAGE_INCOMPATIBLE;
import static java.awt.image.VolatileImage.IMAGE_OK;
import static java.awt.image.VolatileImage.IMAGE_RESTORED;

public class DrawImage {

  public static VolatileImage fastDraw(Graphics2D g, VolatileImage img, int x,
      int y, Image orig) {
    final int MAX_TRIES = 100;
    for (int i = 0; i < MAX_TRIES; i++) {
      if (img != null) {
        // Draw the volatile image
        g.drawImage(img, x, y, null);
  
        // Check if it is still valid
        if (!img.contentsLost()) {
          return img;
        }
      } else {
        // Create the volatile image
        img = g.getDeviceConfiguration().createCompatibleVolatileImage(
            orig.getWidth(null), orig.getHeight(null));
      }
  
      // Determine how to fix the volatile image
      switch (img.validate(g.getDeviceConfiguration())) {
      case  IMAGE_OK:
        // This should not happen
        break;
      case  IMAGE_INCOMPATIBLE:
        // Create a new volatile image object;
        // this could happen if the component was moved to another device
        img.flush();
        img = g.getDeviceConfiguration().createCompatibleVolatileImage(
            orig.getWidth(null), orig.getHeight(null));
      case  IMAGE_RESTORED:
        // Copy the original image to accelerated image memory
        Graphics2D gc = (Graphics2D) img.createGraphics();
        gc.drawImage(orig, 0, 0, null);
        gc.dispose();
        break;
      }
    }
  
    // The image failed to be drawn after MAX_TRIES;
    // draw with the non-accelerated image
    g.drawImage(orig, x, y, null);
    return img;
  }

  public static VolatileImage fastADraw(Graphics2D g, VolatileImage img, int x,
      int y, float alpha, Image orig) {
    final int MAX_TRIES = 100;
    for (int i = 0; i < MAX_TRIES; i++) {
      if (img != null) {
        // Draw the volatile image
  
        Graphics2D g2d = (Graphics2D) g;
  
        g2d.setComposite(getInstance(SRC_OVER,
            alpha));
  
        g.drawImage(img, x, y, null);
  
        g2d.setComposite(getInstance(SRC_OVER,
            1.0f));
  
        // Check if it is still valid
        if (!img.contentsLost()) {
          return img;
        }
      } else {
        // Create the volatile image
        img = g.getDeviceConfiguration().createCompatibleVolatileImage(
            orig.getWidth(null), orig.getHeight(null));
      }
  
      // Determine how to fix the volatile image
      switch (img.validate(g.getDeviceConfiguration())) {
      case  IMAGE_OK:
        // This should not happen
        break;
      case  IMAGE_INCOMPATIBLE:
        // Create a new volatile image object;
        // this could happen if the component was moved to another device
        img.flush();
        img = g.getDeviceConfiguration().createCompatibleVolatileImage(
            orig.getWidth(null), orig.getHeight(null));
      case  IMAGE_RESTORED:
        // Copy the original image to accelerated image memory
        Graphics2D gc = (Graphics2D) img.createGraphics();
        gc.drawImage(orig, 0, 0, null);
        gc.dispose();
        break;
      }
    }
  
    // The image failed to be drawn after MAX_TRIES;
    // draw with the non-accelerated image
    g.drawImage(orig, x, y, null);
    return img;
  }

}
