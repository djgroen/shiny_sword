package graphics;

import static graphics.ConvertImage.toBufferedImage;
import java.awt.Image;
import static java.awt.Toolkit.getDefaultToolkit;
import java.awt.image.BufferedImage;
import java.awt.image.ImageProducer;
import static java.lang.System.out;
import javax.swing.ImageIcon;

public class LoadImage {

  public static BufferedImage loadBufferedImage(String source) {
    ImageIcon i = new ImageIcon(source);
    if(i.getIconWidth() < 0) {
            out.println("Could not find image from source: "+source);
      return null;
    }
    return toBufferedImage(i.getImage());
  }

  public static Image getImage(ImageProducer fis) {
    return getDefaultToolkit().createImage(fis);
  }

  public static Image getImage(String filename) {
    if(filename.equals("") || filename.endsWith("/")) {
      return null;
    }
    /*
     * try { return ImageIO.read(new File(filename)); } catch (IOException e) {
     * } return(null);
     */
    return new ImageIcon(filename).getImage();
    // return Toolkit.getDefaultToolkit().createImage(file name);
  }

  /* Creates an ImageIcon. */
  protected static ImageIcon getIcon(String path) {
    return new ImageIcon(path);
  }

}
