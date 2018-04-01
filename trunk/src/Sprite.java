import static graphics.ConvertImage.cropImage;
import static graphics.ConvertImage.scaleImage;
import java.awt.*;
import java.awt.image.*;
import static java.lang.System.out;
import java.util.*;
import javax.swing.*;

/*
 Sprite.java
 (c)1999-2003 SSC Development Team
 Function: Managing sprite graphics and related statistics.
 Allowed Dependencies: Lib_Image.java
 */

public class Sprite {
  public Vector<BufferedImage> frames;

  /*
   * Constructor: Sprites can be loaded directly from images TODO: Make sprites
   * also _saveable to images!
   */
  public Sprite(String sourcefile) {
    frames = new Vector<>();
    Image sourceimg = new ImageIcon(sourcefile).getImage();
    int height = 4;
    int width = 2;
    int sourcewidth = sourceimg.getWidth(null);
    int sourceheight = sourceimg.getHeight(null);

    if (sourceheight < 50) {
            out
          .println("Error loading spritefile: "+sourcefile+". The sourcefile has height < 50!\n");
    } else if (sourcewidth < 25) {
            out
          .println("Error loading spritefile: "+sourcefile+". The sourcefile has height < 25!\n");
    } else {

      int sx = (sourcewidth - width) / width;
      int sy = (sourceheight - height) / height;

      /* Copying parts of sourceimg to the frames vector */
      
      for (int j = 0; j < height; j++) {
        for (int i = 0; i < width; i++) {
          frames.addElement(scaleImage(cropImage(sourceimg,
              i * (sx + 1), j * (sy + 1), sx, sy), sx, sy, tilesize, tilesize));
        }
      }
    }
  }

  /*
   * direction overview:"n" = north = frame 0-1"e" = east = frame 2-3"s" = south
   * = frame 4-5"w" = west = frame 6-7TODO: Add section for "specials".
   */

  /* Returns a specific frame graphic */
  public BufferedImage getFrame(int number) {
    if (number <= frames.size()) {
      return ((BufferedImage) frames.elementAt(number));
    }

        out.println("Error returning frame #" + number
        + " from Sprite: The frame does not exist.");
    return null;
  }
  
  public void setFrame(int number, BufferedImage b) {
    frames.set(number, b);
  }

}