import java.awt.*;

import javax.swing.*;

import palette.Palette;

import java.io.*;
import java.util.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

/*
 TileViewPanel.java
 (c)1999-2002 SSC Development Team
 Functions: 
 -Rendering the tile viewer.
 Allowed Dependencies: Any
 */

public class TileViewPanel extends JPanel implements MouseListener,
    MouseMotionListener {
  Graphics g;
  int lr;
  public int pf;
  int panelsize = 240;
  public static String gwidth = "8";
  public static String gheight = "8";
  private int[][] copypastebuffer = new int[Buffer.tilesize][Buffer.tilesize];
  Palette palette;

  public int getGridHeight() {
    return Integer.parseInt(gheight);
  }

  public int getGridWidth() {
    return Integer.parseInt(gwidth);
  }

  public static String[] gridlist = { "2", "4", "6", "8", "12", "16", "24",
      "48" };
  TileDialog parent;

  public TileViewPanel(int psize, TileDialog par, Palette p) {
    panelsize = psize;
    parent = par;
    palette = p;
  }

  public void paintComponent(Graphics g) {
    this.removeMouseListener(this);
    this.g = g;

    super.paintComponent(g);

    g.fillRect(0, 0, panelsize, panelsize);
    g.drawImage(getCurTile(), 0, 0, panelsize, panelsize, this);

    this.addMouseListener(this);
    this.addMouseMotionListener(this);
  }

  /* Pixel Bucketfill algorithm */
  public void Fill(Color c, int x, int y, boolean xf, boolean yf) {

    getCurTile().setRGB(x, y, palette.current_color[lr].getRGB());
    Buffer.getCurMap().getTileset()
        .setTile(Buffer.getCurTile(0), new Tile(getCurTile(), Buffer.tilesize));

    if (xf && x < (Buffer.tilesize - 1)
        && getCurTile().getRGB(x + 1, y) == c.getRGB()) {
      Fill(c, x + 1, y, xf, yf);
    }
    if (xf && x > 0 && getCurTile().getRGB(x - 1, y) == c.getRGB()) {
      Fill(c, x - 1, y, xf, yf);
    }
    if (yf && y < (Buffer.tilesize - 1)
        && getCurTile().getRGB(x, y + 1) == c.getRGB()) {
      Fill(c, x, y + 1, xf, yf);
    }
    if (yf && y > 0 && getCurTile().getRGB(x, y - 1) == c.getRGB()) {
      Fill(c, x, y - 1, xf, yf);
    }
  }

  /* TODO: Add actual buttons for this. */
  public void Paint(int lr, int x, int y, int x2, int y2) {
    for (int i = x; i < x2 + 1; i++) {
      for (int j = y; j < y2 + 1; j++) {
        getCurTile().setRGB(i, j, palette.current_color[lr].getRGB());
      }
    }
    Buffer.getCurMap().getTileset()
        .setTile(Buffer.getCurTile(0), new Tile(getCurTile(), Buffer.tilesize));
  }

  public void Paint(int color, int x, int y, boolean xf, boolean yf) {
    int x1, y1, x2, y2;
    if (xf) {
      x1 = 0;
      x2 = Buffer.tilesize - 1;
    } else {
      x1 = x;
      x2 = x;
    }
    if (yf) {
      y1 = 0;
      y2 = Buffer.tilesize - 1;
    } else {
      y1 = x;
      y2 = y;
    }
    Paint(color, x, y, x2, y2);
  }

  public void Clear() {
    Paint(1, 0, 0, true, true);
  }

  private void UpdateTileOnMap() {
    Buffer.getCurMap().getTileset()
        .setTile(Buffer.getCurTile(0), new Tile(getCurTile(), Buffer.tilesize));
  }

  private BufferedImage getCurTile() {
    return Buffer.getTile(Buffer.getCurTile(0));
  }

  public void Dither(double factor) {
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {
        double a = Math.random();
        if (a < factor) {
          Color c = new Color(getCurTile().getRGB(i, j));
          if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) {
            getCurTile().setRGB(i, j, palette.current_color[0].getRGB());
          }
        }
      }
    }
    UpdateTileOnMap();
  }

  public void Grid() {
    for (int i = 0; i < Buffer.tilesize; i += getGridWidth()) {
      Paint(0, i, 0, false, true);
    }
    for (int i = 0; i < Buffer.tilesize; i += getGridHeight()) {
      Paint(0, 0, i, true, false);
    }
  }

  public void Bricks() {
    int offset;
    for (int i = 0; i < Buffer.tilesize; i += getGridHeight()) {
      Paint(0, 0, i, true, false);
      offset = ((i / getGridHeight()) % 2) * getGridWidth() / 2;
      for (int j = 0; j < Buffer.tilesize; j += getGridWidth()) {
        Paint(0, j + offset, i, j + offset, i + getGridHeight() - 1);
      }
    }
  }

  public void Hue(float intensity) {
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {

        Color c = new Color(getCurTile().getRGB(i, j));

        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        int colorHue = Color.HSBtoRGB((float) ((hsb[0] + intensity) % 1.0),
            hsb[1], hsb[2]);
        Color c2 = new Color(colorHue);

        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());

          getCurTile().setRGB(i, j, d.getRGB());
        }
      }
    }
    UpdateTileOnMap();
  }

  public void Quarter(float intensity, boolean lighten) {
    intensity *= 23.5;
    if (!lighten) {
        intensity *= -1.0;
    }
      
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {

        Color c = new Color(getCurTile().getRGB(i, j));

        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        
        float distance = (float) Math.sqrt((0.0-i)*(0.0-i) + (0.0-j)*(0.0-j));
        float strength = 0.0f;
        if (distance < 23.5) {
          strength = (23.5f - distance) / 23.5f; 
        }
        
        float b_local = hsb[2] + strength * intensity;
        
        if(distance < 0.5) {
          System.out.println("Quarter "+distance+" "+strength+" "+intensity+" "+b_local+" "+hsb[2]);
        }
        
        if (b_local < 0.001) {
          b_local = (float) 0.001;
        }
        if (b_local > 0.999) {
          b_local = (float) 0.999;
        }
        int colorHue = Color.HSBtoRGB((float) (hsb[0]), hsb[1], b_local);
        Color c2 = new Color(colorHue);

        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());

          getCurTile().setRGB(i, j, d.getRGB());
        }
      }
    }
    UpdateTileOnMap();
  }
  
  public void ThreeQuarter(float intensity, boolean lighten) {
          intensity *= 23.5;
    if (!lighten) {
        intensity *= -1.0;
    }
      
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {

        Color c = new Color(getCurTile().getRGB(i, j));

        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        
        float distance = Math.min(i,j);
        float strength = 0.0f;
        if (distance < 23.5) {
          strength = (23.5f - distance) / 23.5f; 
        }
        
        float b_local = hsb[2] + strength * intensity;
        
        if(distance < 0.5) {
          System.out.println("Quarter "+distance+" "+strength+" "+intensity+" "+b_local+" "+hsb[2]);
        }
        
        if (b_local < 0.001) {
          b_local = (float) 0.001;
        }
        if (b_local > 0.999) {
          b_local = (float) 0.999;
        }
        int colorHue = Color.HSBtoRGB((float) (hsb[0]), hsb[1], b_local);
        Color c2 = new Color(colorHue);

        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());

          getCurTile().setRGB(i, j, d.getRGB());
        }
      }
    }
    UpdateTileOnMap();
  }
  
  public void Drop(float intensity, boolean top) {
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {

        Color c = new Color(getCurTile().getRGB(i, j));

        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(),
            null);
        float b_local = hsb[2] + (float) (-j + 23.5) * intensity;
        if (top && j > 23) {
          b_local = hsb[2];
        }
        if (!top && j < 24) {
          b_local = hsb[2];
        }
        if (b_local < 0.001) {
          b_local = (float) 0.001;
        }
        if (b_local > 0.999) {
          b_local = (float) 0.999;
        }
        int colorHue = Color.HSBtoRGB((float) (hsb[0]), hsb[1], +b_local);
        Color c2 = new Color(colorHue);

        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());

          getCurTile().setRGB(i, j, d.getRGB());
        }
      }
    }
    UpdateTileOnMap();
  }

  public void Lighten(float intensity) {
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {

        Color c = new Color(getCurTile().getRGB(i, j));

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
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());

          getCurTile().setRGB(i, j, d.getRGB());
        }
      }
    }
    UpdateTileOnMap();
  }

  public void Noise(int intensity) {
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {
        int m1 = (int) ((Math.random() - 0.5) * intensity);
        int m2 = (int) ((Math.random() - 0.5) * intensity);
        int m3 = (int) ((Math.random() - 0.5) * intensity);

        Color c = new Color(getCurTile().getRGB(i, j));
        int r = Math.abs(Math.min(255, c.getRed() + m1));
        int g = Math.abs(Math.min(255, c.getGreen() + m2));
        int b = Math.abs(Math.min(255, c.getBlue() + m3));
        if (g == 0) {
          g = 1;
        } // prevent colors from noising into transparency.
        if (c.getAlpha() != 0) {
          if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                              // this
                                                                              // for
                                                                              // hot
                                                                              // pink!
            Color d = new Color(r, g, b, c.getAlpha());

            getCurTile().setRGB(i, j, d.getRGB());
          }
        }
      }
    }
    UpdateTileOnMap();
  }

  public int PixelBlend(Color[][] c, int i, int j, int intensity, String mode) {
    /*
     * Grabs a pixel color, and does a weighted blend with the surrounding
     * pixels.
     */
    Color d[] = new Color[9];
    int e[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0 };
    double numexcluded = 0.0;

    d[0] = c[Lib_Util.dect(i)][Lib_Util.dect(j)];
    d[1] = c[Lib_Util.dect(i)][j];
    d[2] = c[Lib_Util.dect(i)][Lib_Util.inct(j)];
    d[3] = c[i][Lib_Util.dect(j)];
    d[4] = c[i][j];
    d[5] = c[i][Lib_Util.inct(j)];
    d[6] = c[Lib_Util.inct(i)][Lib_Util.dect(j)];
    d[7] = c[Lib_Util.inct(i)][j];
    d[8] = c[Lib_Util.inct(i)][Lib_Util.inct(j)];

    if (mode.equals("red")) {
      for (int p = 0; p < 9; p++) {
        e[p] = d[p].getRed();
      }
    } else if (mode.equals("green")) {
      for (int p = 0; p < 9; p++) {
        e[p] = d[p].getGreen();
      }
    } else if (mode.equals("blue")) {
      for (int p = 0; p < 9; p++) {
        e[p] = d[p].getBlue();
      }
    }

    for (int p = 0; p < 9; p++) {
      /* This ensures exclusion of transparent (hot pink) colors in the blur. */
      if (d[p].getRed() == 255 && d[p].getGreen() == 0 && d[p].getBlue() == 255) {
        if (p % 2 == 1) {
          e[p] = 0;
          numexcluded += 1.0;
        } else if (p != 4) {
          e[p] = 0;
          numexcluded += 0.5;
        } else {
          return e[4]; // color itself is a transparent, so we return the
                       // existing color.
        }
      }
    }

    int k = 10 * e[4];
    k += intensity * (e[1] + e[3] + e[5] + e[7]);
    k += intensity * (e[0] + e[2] + e[6] + e[8]) / 2;
    k /= 10 + (6.0 - numexcluded) * intensity;

    return k;
  }

  public void Blur(int intensity) {
    Color c[][] = new Color[Buffer.tilesize][Buffer.tilesize];
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {
        c[i][j] = new Color(getCurTile().getRGB(i, j));
      }
    }
    for (int i = 0; i < Buffer.tilesize; i++) {
      for (int j = 0; j < Buffer.tilesize; j++) {

        int r = PixelBlend(c, i, j, intensity, "red");
        int g = PixelBlend(c, i, j, intensity, "green");
        int b = PixelBlend(c, i, j, intensity, "blue");

        if (c[i][j].getRed() != 255 || c[i][j].getGreen() != 0
            || c[i][j].getBlue() != 255) { // ignore
          // this
          // for
          // hot
          // pink!
          Color d = new Color(r, g, b, c[i][j].getAlpha());

          getCurTile().setRGB(i, j, d.getRGB());
        }
      }
    }
    UpdateTileOnMap();
  }

  public void Copy() {
    int s = Buffer.tilesize;
    copypastebuffer = new int[s][s];
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        copypastebuffer[i][j] = getCurTile().getRGB(i, j);
      }
    }
  }

  public void Paste() {
    int s = Buffer.tilesize;
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        Color c = new Color(copypastebuffer[i][j]);
        if (c.getAlpha() != 0) {
          if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) {
            getCurTile().setRGB(i, j, copypastebuffer[i][j]);
          }
        }
      }
    }
    UpdateTileOnMap();
  }

  public void Rotate() {
    int s = Buffer.tilesize;
    int[] rotbuf = new int[s * s];
    getCurTile().getRGB(0, 0, s, s, rotbuf, 0, s);
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        int c = rotbuf[i * s + j];
        getCurTile().setRGB(s - 1 - i, j, c);
      }
    }
    UpdateTileOnMap();
  }

  public void Mirror() {
    int s = Buffer.tilesize;
    int[] mirbuf = new int[s * s];
    getCurTile().getRGB(0, 0, s, s, mirbuf, 0, s);
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        int c = mirbuf[i + j * s];
        getCurTile().setRGB(s - 1 - i, j, c);
      }
    }
    UpdateTileOnMap();
  }

  public void bucketFill(Color c, int x, int y) {
    Fill(c, x, y, true, true);
  }

  public void lineFillX(Color c, int x, int y) {
    Fill(c, x, y, true, false);
  }

  public void lineFillY(Color c, int x, int y) {
    Fill(c, x, y, false, true);
  }

  public void mousePressed(MouseEvent e) {
    int x = (e.getX() / (panelsize / Buffer.tilesize));
    int y = (e.getY() / (panelsize / Buffer.tilesize));

    if (e.getButton() == e.BUTTON3) {
      lr = 1;
    }
    if (e.getButton() == e.BUTTON1) {
      lr = 0;
    }

    if (e.isControlDown()) {
      palette.current_color[lr] = new Color(getCurTile().getRGB(x, y));
      parent.repaintPalette();
    } else if (getCurTile().getRGB(x, y) != palette.current_color[lr].getRGB()) {

      /* Paint action */
      if (this.pf == 0) {

        // Update the tile in the buffer
        getCurTile().setRGB(x, y, palette.current_color[lr].getRGB());

        // Update the tile in the data structure
        Buffer
            .getCurMap()
            .getTileset()
            .setTile(Buffer.getCurTile(0),
                new Tile(getCurTile(), Buffer.tilesize));
      }
      /* Bucketfill action */
      else if (this.pf == 1) {
        Color c = new Color(getCurTile().getRGB(x, y));
        bucketFill(c, x, y);
      }
      /* Xfill action */
      else if (this.pf == 2) {
        Color c = new Color(getCurTile().getRGB(x, y));
        lineFillX(c, x, y);
      }
      /* Yfill action */
      else if (this.pf == 3) {
        Color c = new Color(getCurTile().getRGB(x, y));
        lineFillY(c, x, y);
      }
      this.repaint();
    }
  }

  public void mouseReleased(MouseEvent e) {
  }

  public void mouseEntered(MouseEvent e) {
  }

  public void mouseExited(MouseEvent e) {
  }

  public void mouseClicked(MouseEvent e) {
  }

  public void mouseDragged(MouseEvent e) {
    int x = (e.getX() / (panelsize / Buffer.tilesize));
    int y = (e.getY() / (panelsize / Buffer.tilesize));

    // !e.isControlDown()
    if (x >= 0 && y >= 0 && x < Buffer.tilesize && y < Buffer.tilesize) {
      if (getCurTile().getRGB(x, y) != palette.current_color[lr].getRGB()) {

        /* Paint action */
        if (this.pf == 0) {

          // Update the tile in the buffer
          getCurTile().setRGB(x, y, palette.current_color[lr].getRGB());

          // Update the tile in the data structure
          Buffer
              .getCurMap()
              .getTileset()
              .setTile(Buffer.getCurTile(0),
                  new Tile(getCurTile(), Buffer.tilesize));

          this.repaint();
        }
        /* Bucketfill action */
        else if (this.pf == 1) {
          Color c = new Color(getCurTile().getRGB(x, y));

          bucketFill(c, x, y);

          this.repaint();
        }

      }
    }
  }

  public void mouseMoved(MouseEvent e) {
  }
}