import java.awt.*;

import javax.swing.*;

import state.EntityStatsBlock;

import java.awt.image.*;

/*
 Lib_Image.java
 (c)1999-2008 SSC Development Team
 Function: Managing basic image manipulation and retrieval functions.
 Allowed Dependencies: None
 */

public class Lib_Image {
  public static Image getImage(String filename) {
    /*
     * try { return ImageIO.read(new File(filename)); } catch (IOException e) {
     * } return(null);
     */
    return new ImageIcon(filename).getImage();
    // return Toolkit.getDefaultToolkit().createImage(file name);
  }

  public static Image getImage(ImageProducer fis) {
    return Toolkit.getDefaultToolkit().createImage(fis);
  }

  public static BufferedImage loadBufferedImage(String source) {
    return toBufferedImage(new ImageIcon(source).getImage());
  }

  public static BufferedImage[] AddSprites(BufferedImage[] a, BufferedImage[] b)
  // Adds the contents of sprite b to sprite a, respecting transparencies.
  {
    BufferedImage[] c = new BufferedImage[8];
    for (int p = 0; p < 8; p++) {
      c[p] = a[p];
      Graphics g = c[p].getGraphics();
      g.drawImage(b[p], 0, 0, null);
    }
    return c;
  }

  public static BufferedImage insertTileTextures(Image source, int color,
      int wall_color) {
    int hot_pink = -65281;
    int yellow = Color.YELLOW.getRGB();
    Color c = new Color(color);
    Color c2 = new Color(wall_color);
    // System.out.println("Inserting texture: "+color+" "+a+" "+r+" "+g+" "+b+
    // ", hot pink = "+hot_pink);
    BufferedImage source2 = toBufferedImage(source);
    for (int x = 0; x < 720; x++) {
      for (int y = 0; y < 314; y++) {
        // System.out.println("Inserting texture? "+source2.getRGB(x,y));
        if (source2.getRGB(x, y) == hot_pink) {
          // System.out.println("Inserting");
          source2.setRGB(x, y, distortColor(c, 20).getRGB());
        } else if (source2.getRGB(x, y) == yellow) {

          source2.setRGB(x, y, distortColor(c2, 40).getRGB());
        }
      }
    }
    return source2;
  }

  public static Color distortColor(Color c, int intensity) {
    int m1 = (int) ((Math.random() - 0.5) * intensity);
    int m2 = (int) ((Math.random() - 0.5) * intensity);
    int m3 = (int) ((Math.random() - 0.5) * intensity);

    int r2 = Math.abs(Math.min(255, c.getRed() + m1));
    int g2 = Math.abs(Math.min(255, c.getGreen() + m2));
    int b2 = Math.abs(Math.min(255, c.getBlue() + m3));
    return new Color(r2, g2, b2, c.getAlpha());
  }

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

        if (c.getRed() != 255 || c.getGreen() != 0 || c.getBlue() != 255) { // ignore
                                                                            // this
                                                                            // for
                                                                            // hot
                                                                            // pink!
          Color d = new Color(c2.getRed(), c2.getGreen(), c2.getBlue(),
              c2.getAlpha());

          b.setRGB(i, j, d.getRGB());
        }
      }
    }
    return b;
  }

  public static boolean isTransparent(BufferedImage b, int x, int y) {
    int pixel = b.getRGB(x, y);
    if ((pixel >> 24) == 0x00) {
      return true;
    }
    return false;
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
  private static boolean hasAlpha(Image image) {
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
      case VolatileImage.IMAGE_OK:
        // This should not happen
        break;
      case VolatileImage.IMAGE_INCOMPATIBLE:
        // Create a new volatile image object;
        // this could happen if the component was moved to another device
        img.flush();
        img = g.getDeviceConfiguration().createCompatibleVolatileImage(
            orig.getWidth(null), orig.getHeight(null));
      case VolatileImage.IMAGE_RESTORED:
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

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
            alpha));

        g.drawImage(img, x, y, null);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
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
      case VolatileImage.IMAGE_OK:
        // This should not happen
        break;
      case VolatileImage.IMAGE_INCOMPATIBLE:
        // Create a new volatile image object;
        // this could happen if the component was moved to another device
        img.flush();
        img = g.getDeviceConfiguration().createCompatibleVolatileImage(
            orig.getWidth(null), orig.getHeight(null));
      case VolatileImage.IMAGE_RESTORED:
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

  /* Creates an ImageIcon. */
  protected static ImageIcon getIcon(String path) {
    return new ImageIcon(path);
  }

  /* Generic box drawing function */
  public static void drawWindow(Graphics g, int x, int y, int h, int w) {
    g.setColor(new Color(0, 36, 128));// blue fill
    g.fillRoundRect(x, y, h, w, 4, 4);
    g.setColor(Color.black);// black outerborder
    g.drawRoundRect(x, y, h, w, 4, 4);
    g.setColor(new Color(144, 72, 16));// brown
    g.drawRoundRect(x + 1, y + 1, h - 2, w - 2, 4, 4);
    g.setColor(new Color(248, 216, 88));// yellow
    g.drawRoundRect(x + 2, y + 2, h - 4, w - 4, 4, 4);
    g.setColor(Color.white);// white
    g.drawRoundRect(x + 3, y + 3, h - 6, w - 6, 4, 4);
    g.setColor(new Color(144, 72, 16)); // brown again
    g.drawRoundRect(x + 4, y + 4, h - 8, w - 8, 4, 4);
  }

  public static void battleBox(Graphics g, String a, String b, String c) {
    TextPanel.textBox(g, a, b, c);
  }
  
  public static void reportSpoils(Graphics g, String attacker_name, int expGained, int goldGained) {
    if(goldGained == 0) {
      Lib_Image.battleBox(g, attacker_name+" gains "+expGained+" exp.","","");
    } else {
      Lib_Image.battleBox(g, attacker_name+" gains "+expGained+" exp.","and "+goldGained+" gold coins.","");
    }
  }

  public static void textBox(Graphics g, String text) {
    TextPanel.textBox(g, text);
  }

  public static void spellMenu(Graphics g, Entity e, int choice, int levelchoice) {
    g.setFont(Buffer.italictxt);
    drawWindow(g, 86, 90, 200, 100);

    // level boxes
    g.setColor(new Color(96, 255, 96));
    for (int h = 0; h < 4; h++) {
      if (e.spell[h] != null) {
        int limit;

        limit = e.spell[h].level;

        for (int i = 0; i < limit; i++) {
          g.fillRect(212 + (i * 11), 105 + (h * 20), 10, 10);
        }

        if (h == choice) {
          g.setColor(new Color(255, 96, 96));
          for (int i = levelchoice; i < limit; i++) {
            g.fillRect(212 + (i * 11), 105 + (h * 20), 10, 10);
          }
          g.setColor(new Color(96, 255, 96));
        }
      }
    }

    g.setColor(new Color(255, 255, 192));
    g.drawString(e.spell[0].shortname, 102, 120);
    if (e.spell[1] != null) {
      g.drawString(e.spell[1].shortname, 102, 140);
    }
    if (e.spell[2] != null) {
      g.drawString(e.spell[2].shortname, 102, 160);
    }
    if (e.spell[3] != null) {
      g.drawString(e.spell[3].shortname, 102, 180);
    }
    g.fillRect(92, 108 + (choice * 20), 5, 5);
  }

  public static void drawBar(Graphics g, int x, int y, int cur, int max,
      String tag) {
    g.setFont(Buffer.smalltxt);
    g.setColor(new Color(255, 255, 192));
    int mbl = Math.max(20, Math.min(100, max));
    mbl = mbl + 30;

    g.drawString(tag, x, y + 14);
    String t1 = "" + cur;
    if (cur > 99) {
      t1 = "??";
    }
    String t2 = "" + max;
    if (max > 99) {
      t2 = "??";
    }
    g.drawString(t1 + "/" + t2, x + 35 + mbl, y + 14);

    int barheight = 14;
    if (max > 0) {
      int len = Math.min(cur, 100);
      g.setColor(new Color(192, 0, 0));
      g.fillRect(x + 30, y + 2, Math.min(max, 100), barheight);
      g.setColor(new Color(255, 255, 128));
      g.fillRect(x + 30, y + 2, len, barheight);
      g.setColor(new Color(64, 64, 0));
      g.drawRect(x + 29, y + 1, Math.min(max, 100) + 2, barheight + 2);
    }
  }

  public static void statBox(Graphics g, int x, int y, Entity es,
      boolean rightedge) {
    EntityStatsBlock e = es.s;
    int mbl = Math.max(20, Math.min(100, Math.max(e.maxhp, e.maxmp)));
    mbl = mbl + 30; // new change (10/01/06) Elvenfyre
    g.setFont(Buffer.smalltxt);

    if (rightedge) {
      x = x - mbl - 97;
    }

    // x=3
    // y=screeny-70

    g.setColor(new Color(0, 0, 192));
    drawWindow(g, x, y, 97 + mbl, 68);

    g.setColor(new Color(255, 255, 192));
    g.drawString(e.name + " lv:" + e.level, x + 5, y + 20);

    drawBar(g, x + 5, y + 25, e.curhp, e.maxhp, "hp:");
    drawBar(g, x + 5, y + 44, e.curmp, e.maxmp, "mp:");
  }

  public static void targetStatBox(Graphics g, Entity e) {
    statBox(g, 3, 3, e, false);
  }

  public static void playerStatBox(Graphics g) {
    statBox(g, Buffer.screenx - 3, 3, Buffer.Player(), true);
  }

  public static void statsPage(Graphics g, Entity es) {
    EntityStatsBlock e = es.s;
    g.setFont(Buffer.normaltxt);

    int by = 150;
    int yinc = 20;
    int bx = 190;
    int xinc = 180;

    g.setColor(new Color(0, 0, 192));
    drawWindow(g, 10, 10, 170, 120); // portrait box
    drawWindow(g, 10, 135, 170, 170); // sprite and kills/deaths box
    drawWindow(g, 10, 315, 170, 70); // gold box
    drawWindow(g, 10, 400, 170, 50); // scroll box
    drawWindow(g, 185, 10, 500, 440); // main stats box

    g.setColor(new Color(255, 255, 192));
    g.drawString(e.name, bx, 35);
    g.drawString(" lv:" + e.level, bx + xinc, 35);
    g.drawString(" exp:" + e.exp, bx + 2 * xinc, 35);

    g.drawString("Gold: " + Buffer.gold, 20, 350);

    g.drawString("«Previous  Next»", 20, 435);

    drawBar(g, bx, 50, e.curhp, e.maxhp, "hp:");
    drawBar(g, bx, 80, e.curmp, e.maxmp, "mp:");
    // draw portrait
    g.drawImage(es.portrait, 15, 15, null);

    g.setColor(new Color(255, 255, 128));
    g.drawString("Strength", bx, by);
    g.drawString("Precision", bx, by + yinc);
    g.drawString("Reflexes", bx, by + 2 * yinc);
    g.drawString("Endurance", bx, by + 3 * yinc);
    g.drawString("Speed", bx, by + 4 * yinc);
    g.drawString("Willpower", bx, by + 5 * yinc);

    g.setColor(new Color(128, 255, 145));
    g.drawString("Attack chance", bx + xinc, by);
    g.drawString("Dodge chance", bx + xinc, by + yinc);

    g.setColor(new Color(255, 128, 128));
    g.drawString("Damage", bx + xinc, by + 2 * yinc);

    g.setColor(new Color(196, 196, 196));
    g.drawString("Armor", bx + xinc, by + 3 * yinc);
    g.drawString("Movement", bx + xinc, by + 4 * yinc);
    g.drawString("Spell Resistance", bx + xinc, by + 5 * yinc);
    g.drawString("Spot", bx + xinc, by + 6 * yinc);

    g.setColor(new Color(255, 255, 128));
    g.drawString(e.strength + "", bx - 40 + xinc, by);
    g.drawString(e.precision + "", bx - 40 + xinc, by + yinc);
    g.drawString(e.reflexes + "", bx - 40 + xinc, by + 2 * yinc);
    g.drawString(e.endurance + "", bx - 40 + xinc, by + 3 * yinc);
    g.drawString(e.speed + "", bx - 40 + xinc, by + 4 * yinc);
    g.drawString(e.willpower + "", bx - 40 + xinc, by + 5 * yinc);

    g.setColor(new Color(128, 255, 145));
    g.drawString(e.att + "%", bx + 2 * xinc - 40, by);
    g.drawString(e.dod + "%", bx + 2 * xinc - 40, by + yinc);

    g.setColor(new Color(255, 128, 128));
    g.drawString(e.mindam + "-" + (e.mindam + e.damran), bx + 2 * xinc - 40, by
        + 2 * yinc);

    g.setColor(new Color(196, 196, 185));
    g.drawString(e.armor + "", bx + 2 * xinc - 40, by + 3 * yinc);
    g.drawString(e.move + "", bx + 2 * xinc - 40, by + 4 * yinc);
    g.drawString(e.spellres + "", bx + 2 * xinc - 40, by + 5 * yinc);
    g.drawString(e.spot + "", bx + 2 * xinc - 40, by + 6 * yinc);

    // do magic
    g.setColor(new Color(255, 255, 192));
    g.drawString("Talents/Magic:", bx, by + 7 * yinc);
    if (es.spell[0] != null) {
      g.drawString(es.spell[0].name, bx, by + 8 * yinc);
    }
    if (es.spell[1] != null) {
      g.drawString(es.spell[1].name, bx, by + 9 * yinc);
    }
    if (es.spell[2] != null) {
      g.drawString(es.spell[2].name, bx, by + 10 * yinc);
    }
    if (es.spell[3] != null) {
      g.drawString(es.spell[3].name, bx, by + 11 * yinc);
    }

    // do items
    g.setColor(new Color(255, 255, 192));
    g.drawString("Items:", bx + (3 * xinc / 2), by + 7 * yinc);
    Image itemImage[] = new Image[e.item.length];
    for (int k = 0; k < e.item.length; k++) {
      if (e.item[k] == null) {
        itemImage[k] = Lib_Image.getImage("items/empty.gif");
      } else {
        itemImage[k] = Lib_Image.getImage(e.item[k].wimage);
      }
      g.drawImage(itemImage[k], bx + (3 * xinc / 2) + (k % 4) * 40, by + 5 + 7
          * yinc + (k / 4) * 50, null);
      if (e.equipped[k]) {
        g.setFont(Buffer.tinyboldtxt);
        g.drawString("eq", bx + (3 * xinc / 2) + (k % 4) * 40, by + 16 + 7
            * yinc + (k / 4) * 50);
      }
    }

  }

  public static void itemPage(Graphics g, Entity es, int k) {
    statsPage(g, es);

    /* temp: copied from statsPage */
    int by = 200;
    int yinc = 20;
    int bx = 200;
    int xinc = 180;

    g.setColor(new Color(255, 128, 128));
    g.drawRect(bx + (3 * xinc / 2) + (k % 4) * 40, by + 5 + 7 * yinc + (k / 4)
        * 50, 32, 48);
  }

  public static void terrainStatBox(Graphics g) {
    g.setFont(Buffer.smalltxt);

    g.setColor(new Color(0, 0, 192));
    drawWindow(g, 3, 4, 284, 60);

    g.setColor(new Color(255, 255, 192));
    g.drawString("Land Type: ", 9, 26);
    String temp = Stats.getTileLE(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize);
    int temp2, temp3;
    temp2 = Stats.getTileMeleeMiss(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize);
    temp3 = Stats.getTileMissileMiss(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize);

    g.drawString(temp, 9, 52);
    g.drawString(" (cover " + temp2 + "%, obscure " + temp3 + "%)", 89, 52);

  }

  public static void drawMenuBox(Graphics g, String maintext) {
    int xpos = 10;
    int ypos = 100;

    drawWindow(g, xpos, ypos, 350, 30);
    g.setColor(new Color(255, 255, 192));
    g.drawString(maintext, xpos + 10, ypos + 20);
  }

  // TODO: Implement!
  // public static void renderSprites(Entities ent, Graphics g, JPanel m, int x,
  // int y, int w, int h)

  private static VolatileImage[] tile_v;

  // private static VolatileImage[] flash_tile_v;

  public static void initMap(WalkMap map) {
    tile_v = new VolatileImage[map.getTileset().getLength()];
    // flash_tile_v = new VolatileImage[2];
  }

  public static BufferedImage renderTileGroupFromMap(WalkMap map,
      int[][][] tilegroup_tiles, int x, int y, int w, int h, int layers) {
    /* This function extracts a tile group from a map and renders it. */
    BufferedImage b = new BufferedImage(w * Buffer.tilesize, h
        * Buffer.tilesize, BufferedImage.TYPE_INT_ARGB);
    Graphics g = b.getGraphics();
    for (int i = x; i < x + w; i++) {
      for (int j = y; j < y + h; j++) {

        System.out.println(i + " " + j + " " + w + " " + h + " "
            + tilegroup_tiles.length + " " + tilegroup_tiles[0].length);

        System.out.println(tilegroup_tiles[i][j][0]);

        // always paint layer 0
        g.drawImage(map.getTileset().getTileContents(tilegroup_tiles[i][j][0]),
            Buffer.tilesize * (i - x), Buffer.tilesize * (j - y), null);

        for (int l = 1; l < layers; l++) {
          if (l != 3 && l != 5 && tilegroup_tiles[i][j][l] > 0) {
            g.drawImage(
                map.getTileset().getTileContents(tilegroup_tiles[i][j][l]),
                Buffer.tilesize * (i - x), Buffer.tilesize * (j - y), null);
          }
        }
      }
    }
    return scaleImage(b, w * Buffer.tilesize, h * Buffer.tilesize,
        2 * Buffer.tilesize, 2 * Buffer.tilesize);
  }

  public static BufferedImage renderTileGroup(WalkMap map,
      int[][][] tilegroup_tiles, int w, int h, int layers) {
    /* This function renders normal tile groups. */
    System.out.println(tilegroup_tiles.length + " " + tilegroup_tiles[0].length
        + " " + tilegroup_tiles[0][0].length);
    return renderTileGroupFromMap(map, tilegroup_tiles, 0, 0, w, h, layers);
  }

  public static void renderMap(WalkMap map, Graphics g, JPanel m, int x, int y,
      int w, int h, int layer, int vol) {
    int ini_x = x;
    int ini_y = y;

    int width = map.getWidth(); // in tiles!
    int height = map.getHeight();

    if (ini_x < 0)
      ini_x = 0;
    if (ini_y < 0)
      ini_y = 0;

    int max_x = x + w;
    int max_y = y + h;

    int max_tx = (ini_x + w) / Buffer.tilesize;
    int max_ty = (ini_y + h) / Buffer.tilesize;

    int ptx = 0;
    int pty = 0;
    if (Buffer.numEnts() > 0) {
      ptx = Buffer.Player().s.x / Buffer.tilesize;
      pty = Buffer.Player().s.y / Buffer.tilesize;
    }

    if (max_tx >= width) {
      max_tx = width - 1;
      max_x = width * Buffer.tilesize - 1;
      ini_x = max_x - w;
      if (ini_x < 0) {
        ini_x = 0;
      }
    }
    if (max_ty >= height) {
      max_ty = height - 1;
      max_y = height * Buffer.tilesize - 1;
      ini_y = max_y - h;
      if (ini_y < 0) {
        ini_y = 0;
      }
    }

    if (layer == 0 && vol == 1) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          int p = map.getValue(i, j, 0);
          tile_v[p] = Lib_Image.fastDraw((Graphics2D) g, tile_v[p],
              Buffer.tilesize * i - ini_x, Buffer.tilesize * j - ini_y,
              map.getBlock(i, j, 0));
          // g.drawImage(map.getBlock(i,j,0), Buffer.tilesize*i-ini_x,
          // Buffer.tilesize*j-ini_y, m);
        }
      }
    } else if (layer == 0 && vol == 0) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {

          // tile_v[i][j] = Lib_Image.fastDraw((Graphics2D) g, tile_v[i][j],
          // Buffer.tilesize*i-ini_x, Buffer.tilesize*j-ini_y,
          // map.getBlock(i,j,0));
          g.drawImage(map.getBlock(i, j, 0), Buffer.tilesize * i - ini_x,
              Buffer.tilesize * j - ini_y, m);
        }
      }
    }

    if (layer == 1) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          int p = map.getValue(i, j, 1);
          if (p > 0) {
            // tile_v[p] = Lib_Image.fastDraw((Graphics2D) g,
            // tile_v[p], Buffer.tilesize*i-ini_x,
            // Buffer.tilesize*j-ini_y, map.getBlock(i,j,1));
            g.drawImage(map.getBlock(i, j, 1), Buffer.tilesize * i - ini_x,
                Buffer.tilesize * j - ini_y, m);
            // slow drawing because VolatileImages don't seem to support
            // transparency
          }
        }
      }
    }

    if (layer == 2) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          // if (Buffer.visibleRoofs == true) {
          if (map.getValue(i, j, 2) > 0) {
            // tile_v[i][j][2] = Lib_Image.fastDraw((Graphics2D) g,
            // tile_v[i][j][2], Buffer.tilesize*i-ini_x,
            // Buffer.tilesize*j-ini_y, map.getBlock(i,j,2));
            g.drawImage(map.getBlock(i, j, 2), Buffer.tilesize * i - ini_x,
                Buffer.tilesize * j - ini_y, m);
            // slow drawing because VolatileImages don't seem to support
            // transparency
          }
          /*
           * } else { if (map.getValue(i, j, 2) > 0 && map.detectRoof(i, j) ==
           * false) { g.drawImage(map.getBlock(i, j, 2), Buffer.tilesize * i -
           * ini_x, Buffer.tilesize * j - ini_y, m); } }
           */
        }
      }
    }

    /* OBS layer (3) or spot layer (7) */
    if (layer == 3 || layer == 7) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          if (map.getValue(i, j, layer) == 1) {
            g.drawImage(Buffer.getObsImage(), Buffer.tilesize * i - ini_x,
                Buffer.tilesize * j - ini_y, m);
          }
        }
      }
    }

    if (layer == 4) {
      g.setFont(Buffer.tinytxt);
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          if (map.getValue(i, j, 4) > 0) {
            g.drawImage(Buffer.getZoneImage(), Buffer.tilesize * i - ini_x,
                Buffer.tilesize * j - ini_y, m);
            g.setColor(new Color(0, 0, 0));
            g.drawString("" + map.getValue(i, j, 4), Buffer.tilesize * i
                - ini_x + 18, Buffer.tilesize * j - ini_y + 28);
          }
        }
      }
    }

    /* Fourth Layer */
    if (layer == 6 && map.getValue(ptx, pty, 6) == 0) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          if (Buffer.visibleRoofs == true) {
            if (map.getValue(i, j, 6) > 0) {
              // tile_v[i][j][1] = Lib_Image.fastDraw((Graphics2D) g,
              // tile_v[i][j][1], Buffer.tilesize*i-ini_x,
              // Buffer.tilesize*j-ini_y, map.getBlock(i,j,1));
              g.drawImage(map.getBlock(i, j, 6), Buffer.tilesize * i - ini_x,
                  Buffer.tilesize * j - ini_y, m);
              // slow drawing because VolatileImages don't seem to support
              // transparency
            }
          }
        }
      }
    }

    if (layer == 100) { // Flashing tiles!
      int[][] m_mat = WalkMap.move_matrix;
      int rsx = Buffer.MMorigX;
      int rsy = Buffer.MMorigY;

      int mm_len = (Buffer.Player().s.move * 2) + 2;

      for (int x2 = 1; x2 < mm_len; x2++) {
        for (int y2 = 1; y2 < mm_len; y2++) {

          if (Buffer.getCurMap().getValue(rsx + x2, rsy + y2, 3) != 1
              && m_mat[x2][y2] > 0 && rsx + x2 >= 0 && rsy + y2 >= 0
              && rsx + x2 < map.getWidth() && rsy + y2 < map.getHeight()) {

            // flash_tile_v[Buffer.anim_toggle] =
            // Lib_Image.fastADraw((Graphics2D) g,
            // flash_tile_v[Buffer.anim_toggle],
            // (Buffer.tilesize*(rsx+x2)-ini_x),
            // (Buffer.tilesize*(rsy+y2)-ini_y), Buffer.getFlashImage());

            g.drawImage(Buffer.getFlashImage(),
                (Buffer.tilesize * (rsx + x2) - ini_x), (Buffer.tilesize
                    * (rsy + y2) - ini_y), m);
          }
        }
      }
    }

  }

}
