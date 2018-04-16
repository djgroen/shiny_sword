import graphics.ConvertImage;
import graphics.DrawImage;
import graphics.LoadImage;
import item.Construction;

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

  public static BufferedImage insertTileTextures(BufferedImage source,
      int color, int wall_color) {
    int hot_pink = -65281;
    int yellow = Color.YELLOW.getRGB();
    Color c = new Color(color);
    Color c2 = new Color(wall_color);
    // System.out.println("Inserting texture: "+color+" "+a+" "+r+" "+g+" "+b+
    // ", hot pink = "+hot_pink);
    BufferedImage source2 = (BufferedImage) source;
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

  /* Generic box drawing function */
  public static void drawWindow(Graphics g, int x, int y, int h, int w, Color c) {
    Color old = g.getColor();
    g.setColor(c);// blue fill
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
    g.setColor(old);
  }

  public static void drawWindow(Graphics g, int x, int y, int h, int w) {
    drawWindow(g, x, y, h, w, new Color(0, 36, 128));
  }

  public static void battleBox(Graphics g, String a, String b, String c) {
    TextPanel.textBox(g, a, b, c);
  }

  public static void reportSpoils(Graphics g, String attacker_name,
      int expGained, int goldGained) {
    if (goldGained == 0) {
      Lib_Image.battleBox(g, attacker_name + " gains " + expGained + " exp.",
          "", "");
    } else {
      Lib_Image.battleBox(g, attacker_name + " gains " + expGained + " exp.",
          "and " + goldGained + " gold coins.", "");
    }
  }

  public static void drawPortrait(Graphics g, String text) {
    Entity e = Buffer.findEnt(text);
    if (text.equals("<Player>")) {
      e = Buffer.Player();
    }
    
    if(e == null) {
      //Portrait requested of a character that doesn't exist.
      return;
    }
    if (e.portrait != null) {
      drawWindow(g, 4, Buffer.ScrH() - 235, 100, 130);
      g.drawImage(e.portrait, 9, Buffer.ScrH() - 230, null);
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
    g.setFont(Buffer.smallfixedtxt);
    g.setColor(new Color(255, 255, 192));
    int mbl = Math.max(20, Math.min(100, max));
    mbl = mbl + 30;

    g.drawString(tag, x, y + 16);
    String t1 = "" + cur;
    if (cur > 99) {
      t1 = "??";
    }
    String t2 = "" + max;
    if (max > 99) {
      t2 = "??";
    }
    g.drawString(t1 + "/" + t2, x + 35 + mbl, y + 16);

    int barheight = 16;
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
    g.setFont(Buffer.smallfixedtxt);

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

  public static void drawGoldBox(Graphics g, int x, int y) {
    drawWindow(g, x, y, 100, 50); // gold box
    g.setColor(Color.yellow);
    g.setFont(Buffer.tinyboldtxt);
    g.drawString("Gold: " + Buffer.gold, x + 8, y + 30);
  }

  public static void drawPreviousNext(Graphics g, int x, int y) {
    drawWindow(g, x, y, 100, 50);
    g.setColor(Color.white);
    g.setFont(Buffer.tinyboldtxt);
    g.drawString("<<Prev Next>>", x + 8, y + 30);
  }

  public static void drawBaseInfo(Graphics g, EntityStatsBlock es, int x, int y) {
    g.setFont(Buffer.smallfixedtxt);
    g.setColor(Color.yellow);
    g.drawString(es.name, x + 5, y + 30);
    g.drawString(es.classname, x + 105, y + 30);

    g.drawString(" lv:" + es.level, x + 255, y + 30);
    g.drawString(" exp:" + es.exp, x + 355, y + 30);

    drawBar(g, x + 5, y + 40, es.curhp, es.maxhp, "hp:");
    drawBar(g, x + 265, y + 40, es.curmp, es.maxmp, "mp:");
  }

  public static void drawAttributes(Graphics g, EntityStatsBlock es, int x,
      int y) {
    int yinc = 20;
    g.setFont(Buffer.smallfixedtxt);
    g.setColor(Color.orange);
    g.drawString("Strength", x, y);
    g.drawString("Precision", x, y + yinc);
    g.drawString("Reflexes", x, y + 2 * yinc);
    g.drawString("Endurance", x, y + 3 * yinc);
    g.drawString("Speed", x, y + 4 * yinc);
    g.drawString("Willpower", x, y + 5 * yinc);
    g.drawString("Presence", x, y + 6 * yinc);

    int val_offset = 130;

    g.setColor(Color.yellow);
    g.drawString(es.strength + "", x + val_offset, y);
    g.drawString(es.precision + "", x + val_offset, y + yinc);
    g.drawString(es.reflexes + "", x + val_offset, y + 2 * yinc);
    g.drawString(es.endurance + "", x + val_offset, y + 3 * yinc);
    g.drawString(es.speed + "", x + val_offset, y + 4 * yinc);
    g.drawString(es.willpower + "", x + val_offset, y + 5 * yinc);
    g.drawString(es.presence + "", x + val_offset, y + 6 * yinc);
  }

  public static void drawCombatStats(Graphics g, EntityStatsBlock es, int x,
      int y) {
    int yinc = 20;
    int xinc = 190;
    int num_inc = 60;

    g.setColor(Color.green);
    g.drawString("Atk chance", x, y);
    g.drawString("Dodge chance", x, y + yinc);
    g.drawString(es.att + "%", x + xinc - num_inc, y);
    g.drawString(es.dod + "%", x + xinc - num_inc, y + yinc);

    g.setColor(Color.red);
    g.drawString("Damage", x, y + 2 * yinc);
    g.drawString(es.mindam + "-" + (es.mindam + es.damran), x + xinc - num_inc,
        y + 2 * yinc);

    g.setColor(new Color(196, 196, 196));
    g.drawString("Impact", x, y + 3 * yinc);
    g.drawString(es.impact + "", x + xinc - num_inc, y + 3 * yinc);
    g.drawString("Armor", x, y + 4 * yinc);
    g.drawString(es.armor + "", x + xinc - num_inc, y + 4 * yinc);
    g.drawString("Spell Res.", x, y + 5 * yinc);
    g.drawString(es.spellres + "", x + xinc - num_inc, y + 5 * yinc);

    g.drawString("Movement", x + xinc, y);
    g.drawString(es.move + "", x + 2 * xinc - num_inc, y);
    g.drawString("Backstab", x + xinc, y + yinc);
    g.drawString(es.backstab + "", x + 2 * xinc - num_inc, y + yinc);
    g.drawString("Spot", x + xinc, y + 2 * yinc);
    g.drawString(es.spot + "", x + 2 * xinc - num_inc, y + 2 * yinc);
    g.drawString("Style", x + xinc, y + 3 * yinc);
    g.drawString(es.style + "", x + 2 * xinc - num_inc, y + 3 * yinc);
    g.drawString("Element", x + xinc, y + 4 * yinc);
    g.drawString(es.element + "", x + 2 * xinc - num_inc, y + 4 * yinc);
    g.drawString("Weapon type", x + xinc, y + 5 * yinc);
    g.drawString(es.weptype + "", x + 2 * xinc - num_inc, y + 5 * yinc);
  }

  public static void drawPicAndText(Graphics g, int x, int y, Image pic,
      String[] desc) {
    g.drawImage(pic, x, y, null);

    g.setFont(Buffer.tinyboldtxt);
    for (int i = 0; i < desc.length; i++) {
      g.drawString(desc[i], x + 35, y + 14 * (i + 1));
    }
  }

  public static void drawItems(Graphics g, EntityStatsBlock es, int x, int y,
      int selected) {
    g.setColor(new Color(255, 255, 192));
    g.setFont(Buffer.smallfixedtxt);
    g.drawString("Items:", x, y + 16);

    Image itemImage[] = new Image[es.item.length];
    for (int k = 0; k < es.item.length; k++) {
      int itemx = x;
      int itemy = y + 20 + k * 50;

      if (selected == k) {
        g.setColor(new Color(255, 128, 128));
        g.drawRect(itemx, itemy, 200, 48);
      }

      if (es.item[k] == null) {
        itemImage[k] = LoadImage.getImage("items/empty.gif");
        g.drawImage(itemImage[k], itemx, itemy, null);
        continue;
      } else {
        itemImage[k] = Construction.createItemImage(es.item[k]);
      }

      String[] item_text = { es.item[k].wcallname, es.item[k].wtype,
          item.Describe.MakeOneLiner(es.item[k]) };

      drawPicAndText(g, itemx, itemy, itemImage[k], item_text);
      if (es.equipped[k]) {
        g.setFont(Buffer.tinyboldtxt);
        g.drawString("eq", itemx, itemy + 9);
      }
    }
  }

  public static void drawSpells(Graphics g, Entity e, int x, int y) {
    g.setColor(new Color(255, 255, 192));
    g.setFont(Buffer.smallfixedtxt);
    g.drawString("Talents/Magic:", x, y + 16);

    Image spellImage[] = new Image[e.spell.length];
    for (int k = 0; k < 4; k++) {
      int spellx = x;
      int spelly = y + 20 + k * 50;

      if (e.spell[k] == null) {
        spellImage[k] = LoadImage.getImage("items/empty.gif");
        g.drawImage(spellImage[k], spellx, spelly, null);
        continue;
      } else {
        spellImage[k] = e.spell[k].spellImage.firstElement().getScaledInstance(
            32, 48, 0);
      }

      String[] spell_text = { e.spell[k].name, e.spell[k].effect,
          "MP: " + e.spell[k].mp_cost + ", Power: " + e.spell[k].power };

      drawPicAndText(g, spellx, spelly, spellImage[k], spell_text);
    }
  }

  public static void statsPage(Graphics g, Entity es, int k) {
    EntityStatsBlock e = es.s;

    int margin = 10;
    int portrait_w = 100; // this number is the portrait image width + 10 pixels
                          // for the box around it.
    int portrait_h = 130; // this number is the portrait image height + 10
                          // pixels for the box around it.
    int by = 150;
    int yinc = 20;
    int bx = 190;

    drawWindow(g, margin, margin, portrait_w, portrait_h); // portrait box
    drawWindow(g, margin, margin + portrait_h, portrait_w, portrait_h);
    drawGoldBox(g, margin, Buffer.screeny - 110); // gold box
    drawPreviousNext(g, margin, Buffer.screeny - 60);
    drawWindow(g, margin + portrait_w, margin, Buffer.screenx - 2 * margin
        - portrait_w, Buffer.screeny - 2 * margin); // main stats box
    drawBaseInfo(g, e, 2 * margin + portrait_w, margin);
    drawAttributes(g, e, 2 * margin + portrait_w, margin + 80);
    drawCombatStats(g, e, 2 * margin + portrait_w + 200, margin + 80);

    // draw portrait
    g.drawImage(es.portrait, 15, 15, null);

    drawItems(g, e, 2 * margin + portrait_w + 250, margin + 200, k);
    drawSpells(g, es, 2 * margin + portrait_w, margin + 200);

  }

  /* Stats page without item selected. */
  public static void statsPage(Graphics g, Entity es) {
    statsPage(g, es, -1);
  }

  public static void itemPage(Graphics g, Entity es, int k) {
    statsPage(g, es, k);
  }
  
  public static void terrainStatBox(Graphics g) {
    g.setFont(Buffer.smallfixedtxt);

    g.setColor(new Color(0, 0, 192));
    drawWindow(g, 3, 4, 284, 50);

    g.setColor(new Color(255, 255, 192));

    String temp = Stats.getTileLE(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize);
    int temp2, temp3;
    temp2 = Stats.getTileMeleeMiss(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize);
    temp3 = Stats.getTileMissileMiss(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize);
    g.drawString("Land Type: "+temp, 9, 26);
    g.drawString(" (cover " + temp2 + "%, obscure " + temp3 + "%)", 9, 44);

  }

  public static void drawMenuBox(Graphics g, String maintext) {
    int xpos = 10;
    int ypos = 100;

    drawWindow(g, xpos, ypos, 350, 30);
    g.setColor(new Color(255, 255, 192));
    g.drawString(maintext, xpos + 10, ypos + 20);
  }

  public static void drawOption(Graphics g, int option_number, String maintext,
      int selected) {
    int xpos = 10;
    int ypos = 150;

    if (selected != option_number) {
      drawWindow(g, xpos, ypos + (option_number + 1) * 40, 350, 30);
    } else {
      drawWindow(g, xpos, ypos + (option_number + 1) * 40, 350, 30, new Color(
          192, 192, 128));
    }
    g.setColor(new Color(255, 255, 192));
    g.drawString(maintext, xpos + 10, ypos + 20 + (option_number + 1) * 40);
  }

  public static void renderSprites(Graphics g, JPanel m, int x, int y, int w, int h)
  {
    for (int i = 0; i < Buffer.numEnts(); i++) {
    /* TODO: Be sure to add clipping of off screen entities !!! */
      boolean draw = true;
      
      int xcoor = Buffer.getEnt(i).s.x - x;
      int ycoor = Buffer.getEnt(i).s.y - y;
      
      if(xcoor < 0 || xcoor > w) { draw = false; }
      else if(ycoor < 0 || ycoor > h) { draw = false; }
      
      if(draw) {
      g.drawImage(Buffer.getEnt(i).getSprite().getFrame(Buffer.getEnt(i).s.f),
        Buffer.getEnt(i).s.x - x,
        Buffer.getEnt(i).s.y - y, m);
      }
    }
  }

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
    return ConvertImage.scaleImage(b, w * Buffer.tilesize, h * Buffer.tilesize,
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
          try {
            int p = map.getValue(i, j, 0);
            int heightOffset = map.getValue(i, j, 7);

            tile_v[p] = DrawImage.fastDraw((Graphics2D) g, tile_v[p],
                Buffer.tilesize * i - ini_x, Buffer.tilesize * j - ini_y + heightOffset,
                map.getBlock(i, j, 0));
          } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("ERROR: Tile located at x:" + i + ", y:" + j
                + ", at layer " + layer + " has value " + map.getValue(i, j, 0)
                + ", which is larger than the tileset size.");
          }
        }
      }
    } else if (layer == 0 && vol == 0) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          int heightOffset = map.getValue(i, j, 7);
          int heightDifference = 0;
          int xpos = Buffer.tilesize * i - ini_x;
          int ypos = Buffer.tilesize * j - ini_y  - heightOffset;
          g.drawImage(map.getBlock(i, j, 0), xpos, ypos, m);
          if (j < max_ty) {
            if(heightOffset != 0) {
              g.setColor(new Color(map.getTileColors(i,j,0)[1]));
              g.drawRect(xpos, ypos, Buffer.tilesize-1, Buffer.tilesize-1);
            }
            heightDifference = heightOffset - map.getValue(i, j+1, 7);
            if(heightDifference > 0) {
              System.out.println(i+" "+j+" "+heightDifference+" "+heightOffset+" "+map.getValue(i, j+1, 7));
              
              //g.fillRect(xpos, ypos + Buffer.tilesize, Buffer.tilesize, heightDifference);
              
              Graphics2D g2d = (Graphics2D) g;

              Color startColor = new Color(map.getTileColors(i,j,0)[0]);
              Color endColor = new Color(map.getTileColors(i,j,0)[1]);
             
              int xg = xpos + (Buffer.tilesize/2);
              int ys[] = {ypos + Buffer.tilesize + heightDifference - 24, ypos + Buffer.tilesize + heightDifference};
              
              
              
              GradientPaint gradient = new GradientPaint(xg, ys[0], startColor, xg, ys[1], endColor);
              g2d.setPaint(gradient);

              g2d.fillRect(xpos, ypos + Buffer.tilesize, Buffer.tilesize, heightDifference);
            }
          }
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
                Buffer.tilesize * j - ini_y - map.getValue(i, j, 7), m);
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
                Buffer.tilesize * j - ini_y - map.getValue(i, j, 7), m);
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

    /* OBS layer (3) or spot layer (8) */
    if (layer == 3 || layer == 8) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          if (map.getValue(i, j, layer) == 1) {
            g.drawImage(Buffer.getObsImage(), Buffer.tilesize * i - ini_x,
                Buffer.tilesize * j - ini_y - map.getValue(i, j, 7), m);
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
                Buffer.tilesize * j - ini_y - map.getValue(i, j, 7), m);
            g.setColor(new Color(0, 0, 0));
            g.drawString("" + map.getValue(i, j, 4), Buffer.tilesize * i
                - ini_x + 18, Buffer.tilesize * j - ini_y + 28);
          }
        }
      }
    }

    /* Fourth Layer: Game style */
    if (layer == 6 && map.getValue(ptx, pty, 6) == 0) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          if (map.getValue(i, j, 6) > 0) {
            // tile_v[i][j][1] = Lib_Image.fastDraw((Graphics2D) g,
            // tile_v[i][j][1], Buffer.tilesize*i-ini_x,
            // Buffer.tilesize*j-ini_y, map.getBlock(i,j,1));
            g.drawImage(map.getBlock(i, j, 6), Buffer.tilesize * i - ini_x,
                Buffer.tilesize * j - ini_y - map.getValue(i, j, 7), m);
            // slow drawing because VolatileImages don't seem to support
            // transparency
          }
        }
      }
    }
    
    /* Fourth Layer: SMEE STYLE */
    if (layer == 60) {
      for (int i = ini_x / Buffer.tilesize; i <= max_tx; i++) {
        for (int j = ini_y / Buffer.tilesize; j <= max_ty; j++) {
          if (Buffer.visibleRoofs == true) {
            if (map.getValue(i, j, 6) > 0) {
              // tile_v[i][j][1] = Lib_Image.fastDraw((Graphics2D) g,
              // tile_v[i][j][1], Buffer.tilesize*i-ini_x,
              // Buffer.tilesize*j-ini_y, map.getBlock(i,j,1));
              g.drawImage(map.getBlock(i, j, 6), Buffer.tilesize * i - ini_x,
                  Buffer.tilesize * j - ini_y - map.getValue(i, j, 7), m);
              // slow drawing because VolatileImages don't seem to support
              // transparency
            }
          }
        }
      }
    }

    if (layer == 100) { // Flashing tiles!
      int[][] m_mat = WalkMap.move_matrix;
      int rsx = Buffer.MMorig[0];
      int rsy = Buffer.MMorig[1];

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
                    * (rsy + y2) - ini_y - map.getValue(rsx + x2, rsy + y2, 7)), m);
          }
        }
      }
    }

  }

}
