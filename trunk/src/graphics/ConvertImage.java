package graphics;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.PixelGrabber;

import javax.swing.ImageIcon;

public class ConvertImage {

  public static BufferedImage ChangeHue(float intensity, BufferedImage b) {
    for (int i = 0; i < b.getWidth(); i++) {
      for (int j = 0; j < b.getHeight(); j++) {
  
        Color c = new Color(b.getRGB(i, j), true);
  
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        int colorHue = Color.HSBtoRGB((float) ((hsb[0] + intensity) % 1.0),
            hsb[1], hsb[2]);
        Color c2 = new Color(colorHue);
        if (c.getAlpha() == 0)
          continue;
        // ignore transparent colors
  
        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { 
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());
  
          b.setRGB(i, j, d.getRGB());
        }
      }
    }
    return b;
  }

  public static BufferedImage SetHue(float hue, BufferedImage b) {
    for (int i = 0; i < b.getWidth(); i++) {
      for (int j = 0; j < b.getHeight(); j++) {
  
        Color c = new Color(b.getRGB(i, j), true);
  
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        int colorHue = Color.HSBtoRGB((float) (hue),
            hsb[1], hsb[2]);
        Color c2 = new Color(colorHue);
        if (c.getAlpha() == 0)
          continue;
        // ignore transparent colors
  
        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { 
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());
  
          b.setRGB(i, j, d.getRGB());
        }
      }
    }
    return b;
  }
  
  public static BufferedImage Lighten(float intensity, BufferedImage b) {
    for (int i = 0; i < b.getWidth(); i++) {
      for (int j = 0; j < b.getHeight(); j++) {
  
        Color c = new Color(b.getRGB(i, j));
  
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        float b_local = hsb[2] + intensity;
  
        if (b_local < 0.001) {
          b_local = (float) 0.001;
        }
        if (b_local > 0.999) {
          b_local = (float) 0.999;
        }
        int colorHue = Color.HSBtoRGB(hsb[0], hsb[1], b_local);
        Color c2 = new Color(colorHue);
  
        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          if (!isTransparent(b, i, j)) {
            Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
                c2.getAlpha());
  
            b.setRGB(i, j, d.getRGB());
          }
        }
      }
    }
    return b;
  }

  public static BufferedImage cropImage(Image source, int x, int y, int w, int h) {
    // I commented out the deprecated version. Code might still be handy for
    // other stuff though
    // ImageFilter filter = new CropImageFilter(x, y, w, h);
    // FilteredImageSource fis = new
    // FilteredImageSource(source.getSource(),filter);
    // return getImage(fis);
    // /System.out.println(x + " " + y + " " + w + " " + h);
    BufferedImage source2 = toBufferedImage(source);
    return (source2.getSubimage(x, y, w, h));
  }

  public static BufferedImage scaleImage(BufferedImage source, int wold,
      int hold, int w, int h) {
    // Create new (blank) image of required (scaled) size
  
    BufferedImage scaledImage = new BufferedImage(w, h,
        BufferedImage.TYPE_INT_ARGB);
  
    // Paint scaled version of image to new image
  
    Graphics2D graphics2D = scaledImage.createGraphics();
    graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    graphics2D.drawImage(source, 0, 0, w, h, null);
  
    // clean up
  
    graphics2D.dispose();
    return scaledImage;
  }

  // Converts Image to BufferedImage
  public static BufferedImage toBufferedImage(Image image) {
    if (image instanceof BufferedImage) {
      return (BufferedImage) image;
    }
  
    // This code ensures that all the pixels in the image are loaded
    image = new ImageIcon(image).getImage();
  
    // Determine if the image has transparent pixels; for this method's
    // implementation, see e665 Determining If an Image Has Transparent Pixels
    boolean hasAlpha = hasAlpha(image);
  
    // Create a buffered image with a format that's compatible with the screen
    BufferedImage bimage = null;
    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
    try {
      // Determine the type of transparency of the new buffered image
      int transparency = Transparency.OPAQUE;
      if (hasAlpha) {
        transparency = Transparency.BITMASK;
      }
  
      // Create the buffered image
      GraphicsDevice gs = ge.getDefaultScreenDevice();
      GraphicsConfiguration gc = gs.getDefaultConfiguration();
      bimage = gc.createCompatibleImage(image.getWidth(null),
          image.getHeight(null), transparency);
    } catch (HeadlessException e) {
      // The system does not have a screen
    }
  
    if (bimage == null) {
      // Create a buffered image using the default color model
      int type = BufferedImage.TYPE_INT_RGB;
      if (hasAlpha) {
        type = BufferedImage.TYPE_INT_ARGB;
      }
      bimage = new BufferedImage(image.getWidth(null), image.getHeight(null),
          type);
    }
  
    // Copy image to buffered image
    Graphics g = bimage.createGraphics();
  
    // Paint the image onto the buffered image
    g.drawImage(image, 0, 0, null);
    g.dispose();
  
    return bimage;
  }

  // This method returns true if the specified image has transparent pixels
  public static boolean hasAlpha(Image image) {
    // If buffered image, the color model is readily available
    if (image instanceof BufferedImage) {
      BufferedImage bimage = (BufferedImage) image;
      return bimage.getColorModel().hasAlpha();
    }
  
    // Use a pixel grabber to retrieve the image's color model;
    // grabbing a single pixel is usually sufficient
    PixelGrabber pg = new PixelGrabber(image, 0, 0, 1, 1, false);
    try {
      pg.grabPixels();
    } catch (InterruptedException e) {
      System.out.println("Interrupted.");
    }
  
    // Get the image's color model
    ColorModel cm = pg.getColorModel();
    return cm.hasAlpha();
  }

  public static boolean isTransparent(BufferedImage b, int x, int y) {
    int pixel = b.getRGB(x, y);
    if ((pixel >> 24) == 0x00) {
      return true;
    }
    return false;
  }
  
  public static BufferedImage Paste(BufferedImage top, BufferedImage bottom) {
    int x = top.getWidth();
    int y = top.getHeight();
    BufferedImage b = new BufferedImage(x, y,  BufferedImage.TYPE_INT_ARGB);  
    
    for (int i = 0; i < x; i++) {
      for (int j = 0; j < y; j++) {

        Color c = new Color(top.getRGB(i, j));
        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) {
          b.setRGB(i, j, top.getRGB(i, j));
        } else {
          b.setRGB(i, j, bottom.getRGB(i, j));
        }
      }
    }
    
    return b;
  }

}
