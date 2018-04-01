import static graphics.ConvertImage.ChangeHue;
import java.awt.*;
import java.awt.event.*;
import static java.awt.event.MouseEvent.BUTTON1;
import static java.awt.event.MouseEvent.BUTTON3;
import java.awt.image.BufferedImage;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import static java.lang.Integer.parseInt;
import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.Math.random;
import static java.lang.System.out;
import javax.swing.*;
import palette.Palette;

/*
 SpriteViewPanel.java
 (c)1999-2014 SSC Development Team
 Functions: 
 -Rendering the sprite viewer.
 Allowed Dependencies: Any
 */

public class SpriteViewPanel extends JPanel implements MouseListener,
    MouseMotionListener {
  Graphics g;
  int lr;
  public int pf;
  int panelsize = 240;
  public static String gwidth = "8";
  public static String gheight = "8";
  private int[] copypastebuffer = new int[tilesize * tilesize];
  public BufferedImage[] SpriteImage = new BufferedImage[8];
  public int frame_number = 0;
  Palette palette;
  private Color bgcolor;

  public int getGridHeight() {
    return parseInt(gheight);
  }

  public int getGridWidth() {
    return parseInt(gwidth);
  }

  public static String[] gridlist = { "2", "4", "6", "8", "12", "16", "24",
      "48" };
  SpriteDialog parent;

  public SpriteViewPanel(int psize, SpriteDialog par, Palette p) {
    panelsize = psize;
    parent = par;
    palette = p;

    for (int i = 0; i < 8; i++) {
      SpriteImage[i] = new BufferedImage(48, 48, TYPE_INT_ARGB);
    }
    bgcolor = new Color(24, 128, 24);
  }

  public void paintComponent(Graphics g) {
    this.removeMouseListener(this);
    this.g = g;

    super.paintComponent(g);

    g.setColor(bgcolor);
    g.fillRect(0, 0, panelsize, panelsize);
    g.drawImage(getCurFrame(), 0, 0, panelsize, panelsize, this);

    this.addMouseListener(this);
    this.addMouseMotionListener(this);
  }

  /* Pixel Bucketfill algorithm */
  public void Fill(Color c, int x, int y, boolean xf, boolean yf) {

    getCurFrame().setRGB(x, y, palette.current_color[lr].getRGB());
    SpriteImage[frame_number] = getCurFrame();

    if (xf && x < (tilesize - 1)
        && getCurFrame().getRGB(x + 1, y) == c.getRGB()) {
      Fill(c, x + 1, y, xf, yf);
    }
    if (xf && x > 0 && getCurFrame().getRGB(x - 1, y) == c.getRGB()) {
      Fill(c, x - 1, y, xf, yf);
    }
    if (yf && y < (tilesize - 1)
        && getCurFrame().getRGB(x, y + 1) == c.getRGB()) {
      Fill(c, x, y + 1, xf, yf);
    }
    if (yf && y > 0 && getCurFrame().getRGB(x, y - 1) == c.getRGB()) {
      Fill(c, x, y - 1, xf, yf);
    }
  }

  /* TODO: Add actual buttons for this. */
  public void Paint(int lr, int x, int y, int x2, int y2) {
    for (int i = x; i < x2 + 1; i++) {
      for (int j = y; j < y2 + 1; j++) {
        getCurFrame().setRGB(i, j, palette.current_color[lr].getRGB());
      }
    }
  }

  public void Paint(int color, int x, int y, boolean xf, boolean yf) {
    int x1, y1, x2, y2;
    if (xf) {
      x1 = 0;
      x2 =  tilesize - 1;
    } else {
      x1 = x;
      x2 = x;
    }
    if (yf) {
      y1 = 0;
      y2 =  tilesize - 1;
    } else {
      y1 = x;
      y2 = y;
    }
    Paint(color, x1, y1, x2, y2);
  }

  public void Clear() {
    Paint(1, 0, 0, true, true);
  }

  private BufferedImage getCurFrame() {
    return SpriteImage[frame_number];
  }

  public void Dither(double factor) {
    for (int i = 0; i < tilesize; i++) {
      for (int j = 0; j < tilesize; j++) {
        double a = random();
        if (a < factor) {
          Color c = new Color(getCurFrame().getRGB(i, j), true);
          if (c.getAlpha() == 0)
            continue;
          // ignore transparent colors
          if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) {
            getCurFrame().setRGB(i, j, palette.current_color[0].getRGB());
          }
        }
      }
    }
  }

  boolean set_grid = false;
  int gridWidth = 2;
  int gridHeight = 2;

  public void Grid() {

    gridWidth = getGridWidth();
    gridHeight = getGridHeight();

    if (set_grid == false) {
      set_grid = true;
    } else {
      set_grid = false;
    }

  }

  public void Hue(float intensity) {
        ChangeHue(intensity, getCurFrame());
  }

  public void HueAll(float intensity) {
        for (BufferedImage SpriteImage1 : SpriteImage) {
            ChangeHue(intensity, SpriteImage1);
        }
  }

  public int PixelBlend(Color[][] c, int i, int j, int intensity, String mode) {
    /*
     * Grabs a pixel color, and does a weighted blend with the surrounding
     * pixels.
     */
    Color d[] = new Color[9];
    int e[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0 };
    double numexcluded = 0.0;

    d[0] = c[dect(i)][dect(j)];
    d[1] = c[dect(i)][j];
    d[2] = c[dect(i)][inct(j)];
    d[3] = c[i][dect(j)];
    d[4] = c[i][j];
    d[5] = c[i][inct(j)];
    d[6] = c[inct(i)][dect(j)];
    d[7] = c[inct(i)][j];
    d[8] = c[inct(i)][inct(j)];

        switch (mode) {
            case "red":
                for (int p = 0; p < 9; p++) {
                    e[p] = d[p].getRed();
                }         break;
            case "green":
                for (int p = 0; p < 9; p++) {
                    e[p] = d[p].getGreen();
                }         break;
            case "blue":
                for (int p = 0; p < 9; p++) {
                    e[p] = d[p].getBlue();
                }         break;
            default:
                break;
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

  public void Blur(int intensity, BufferedImage bi) {
        out.println("Blur");
    Color c[][] = new Color[tilesize][tilesize];
    for (int i = 0; i < tilesize; i++) {
      for (int j = 0; j < tilesize; j++) {
        c[i][j] = new Color(bi.getRGB(i, j), true);
      }
    }
    for (int i = 0; i < tilesize; i++) {
      for (int j = 0; j < tilesize; j++) {

        int r = PixelBlend(c, i, j, intensity, "red");
        int g = PixelBlend(c, i, j, intensity, "green");
        int b = PixelBlend(c, i, j, intensity, "blue");

                out.println(c[i][j].getRed() + " " + c[i][j].getGreen() + " "
            + c[i][j].getBlue() + " " + c[i][j].getAlpha());

        if (c[i][j].getRed() == 255 && c[i][j].getGreen() == 0
            && c[i][j].getBlue() == 255) {
          continue;
        }// ignore this for hot pink
        if (c[i][j].getAlpha() == 0)
          continue;
        // ignore transparent colors

        Color d = new Color(r, g, b, c[i][j].getAlpha());

        bi.setRGB(i, j, d.getRGB());

      }
    }
  }

  public void Blur(int intensity) {
    Blur(intensity, getCurFrame());
  }

  public void BlurAll(int intensity) {
        for (BufferedImage SpriteImage1 : SpriteImage) {
            Blur(intensity, SpriteImage1);
        }
  }

  public void Noise(int intensity) {
    for (int i = 0; i < tilesize; i++) {
      for (int j = 0; j < tilesize; j++) {
        int m1 = (int) ((random() - 0.5) * intensity);
        int m2 = (int) ((random() - 0.5) * intensity);
        int m3 = (int) ((random() - 0.5) * intensity);

        Color c = new Color(getCurFrame().getRGB(i, j), true);
        int r = abs(min(255, c.getRed() + m1));
        int g = abs(min(255, c.getGreen() + m2));
        int b = abs(min(255, c.getBlue() + m3));
        if (g == 0) {
          g = 1;
        } // prevent colors from noising into transparency.
        if (c.getAlpha() == 0)
          continue;
        // ignore transparent colors
        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          Color d = new Color(r, g, b, c.getAlpha());

          getCurFrame().setRGB(i, j, d.getRGB());
        }
      }
    }
  }

  private void ColorReplace(Color c_old, Color c_new, int frame_num) {
    // System.out.println(c_old.getRGB()+" "+c_new.getRGB()+" "+frame_num);
    for (int i = 0; i < tilesize; i++) {
      for (int j = 0; j < tilesize; j++) {
        Color c = new Color(SpriteImage[frame_num].getRGB(i, j));
        if (c.getRGB() == c_old.getRGB()) {
          SpriteImage[frame_num].setRGB(i, j, c_new.getRGB());
        }
      }
    }
  }

  public void ColorReplace(Color c_old, Color c_new) {
    ColorReplace(c_old, c_new, frame_number);
  }

  public void ColorReplaceAll(Color c_old, Color c_new) {
    for (int f = 0; f < SpriteImage.length; f++) {
      ColorReplace(c_old, c_new, f);
    }
  }

  public void Copy() {
    int s = tilesize;
    getCurFrame().getRGB(0, 0, s, s, copypastebuffer, 0, s);
  }

  public void Paste() {
    int s = tilesize;
    getCurFrame().setRGB(0, 0, s, s, copypastebuffer, 0, s);
  }

  public void Rotate() {
    int s = tilesize;
    int[] rotbuf = new int[s * s];
    getCurFrame().getRGB(0, 0, s, s, rotbuf, 0, s);
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        int c = rotbuf[i * s + j];
        getCurFrame().setRGB(s - 1 - i, j, c);
      }
    }
  }

  public void Move(int x, int y) {
    int s = tilesize;
    int[] rotbuf = new int[s * s];
    getCurFrame().getRGB(0, 0, s, s, rotbuf, 0, s);
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        int x_new = max(0, min(s - 1, i + x));
        int y_new = max(0, min(s - 1, j + y));
        int c = rotbuf[j * s + i];
        getCurFrame().setRGB(x_new, y_new, c);
      }
    }
  }

  public void Widen(int x) {
    int s = tilesize;
    int[] rotbuf = new int[s * s];
    getCurFrame().getRGB(0, 0, s, s, rotbuf, 0, s);

      for (int j = 0; j < s; j++) {
        for (int i = 1; i < s / 2; i++) {
          int i1 = (s/2) - i;
          int x_new = max(0, min(s - 1, i1 + x));
          int c = rotbuf[j * s + x_new];
          getCurFrame().setRGB(i1, j, c);

          int i2 = i + (s / 2);
          int x2_new = max(0, min(s - 1, i2 - x));
          int c2 = rotbuf[j * s + x2_new];
          getCurFrame().setRGB(i2, j, c2);
        }
      }
  }

  public void Mirror() {
    int s = tilesize;
    int[] mirbuf = new int[s * s];
    getCurFrame().getRGB(0, 0, s, s, mirbuf, 0, s);
    for (int i = 0; i < s; i++) {
      for (int j = 0; j < s; j++) {
        int c = mirbuf[i + j * s];
        getCurFrame().setRGB(s - 1 - i, j, c);
      }
    }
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
    int x = (e.getX() / (panelsize / tilesize));
    int y = (e.getY() / (panelsize / tilesize));

    if (e.getButton() == BUTTON3) {
      lr = 1;
    }
    if (e.getButton() == BUTTON1) {
      lr = 0;
    }

    if (e.isControlDown()) {
      palette.current_color[lr] = new Color(getCurFrame().getRGB(x, y));
      if (palette.current_color[lr].getRed() == 255
          && palette.current_color[lr].getGreen() == 0
          && palette.current_color[lr].getBlue() == 255) {
        palette.current_color[lr] = new Color(255, 0, 255, 0);
      } else {
        palette.UpdateCustomRamp();
      }
      parent.repaintPalette();
    } else if (getCurFrame().getRGB(x, y) != palette.current_color[lr].getRGB()) {

      /* Paint action */
      if (this.pf == 0) {

        // Update the tile in the buffer
        getCurFrame().setRGB(x, y, palette.current_color[lr].getRGB());
      }
      /* Bucketfill action */
      else if (this.pf == 1) {
        Color c = new Color(getCurFrame().getRGB(x, y));
        bucketFill(c, x, y);
      }
      /* Xfill action */
      else if (this.pf == 2) {
        Color c = new Color(getCurFrame().getRGB(x, y));
        lineFillX(c, x, y);
      }
      /* Yfill action */
      else if (this.pf == 3) {
        Color c = new Color(getCurFrame().getRGB(x, y));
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
    int x = (e.getX() / (panelsize / tilesize));
    int y = (e.getY() / (panelsize / tilesize));

    // !e.isControlDown()
    if (x >= 0 && y >= 0 && x < tilesize && y < tilesize) {
      if (getCurFrame().getRGB(x, y) != palette.current_color[lr].getRGB()) {

        /* Paint action */
        if (this.pf == 0) {

          // Update the tile in the buffer
          getCurFrame().setRGB(x, y, palette.current_color[lr].getRGB());

          this.repaint();
        }
        /* Bucketfill action */
        else if (this.pf == 1) {
          Color c = new Color(getCurFrame().getRGB(x, y));

          bucketFill(c, x, y);

          this.repaint();
        }

      }
    }
  }

  public void mouseMoved(MouseEvent e) {
  }
}