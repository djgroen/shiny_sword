package graphics;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Shapes {
  public static BufferedImage Oval(BufferedImage b, int x, int y, int w, int h, Color c) {
    Graphics g = b.getGraphics();
    g.setColor(c);
    g.fillOval(x,y,w,h);
    return b;
  }
  
  public static BufferedImage DOval(BufferedImage b, int x, int y, int w, int h, Color c) {
    Graphics g = b.getGraphics();
    g.setColor(c);
    g.drawOval(x,y,w,h);
    return b;
  }
  
  public static BufferedImage Rect(BufferedImage b, int x, int y, int w, int h, Color c) {
    Graphics g = b.getGraphics();
    g.setColor(c);
    g.fillRect(x,y,w,h);
    return b;
  }
  
  public static BufferedImage DRect(BufferedImage b, int x, int y, int w, int h, Color c) {
    Graphics g = b.getGraphics();
    g.setColor(c);
    g.drawRect(x,y,w,h);
    return b;
  }
}
