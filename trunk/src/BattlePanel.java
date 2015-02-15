import graphics.LoadImage;

import java.awt.*;

import javax.swing.*;

import java.io.*;
import java.util.*;

/*
 BattlePanel.java
 (c)1999-2008 SSC Development Team
 Functions:
 -Rendering the map and associated functions.
 Allowed Dependencies: Shiny_Sword.java
 */

public class BattlePanel extends JPanel {
  private WalkMap cur_map;
  private Image[] battle_menu;

  public BattlePanel(WalkMap cur_map, int x, int y) {

    battle_menu = new Image[4];
    battle_menu[0] = LoadImage.getImage("interface/new/attack.png");
    battle_menu[2] = LoadImage.getImage("interface/new/item.png");
    battle_menu[3] = LoadImage.getImage("interface/new/stay.png");
    battle_menu[1] = LoadImage.getImage("interface/new/spells.png");

    // X and Y are left in so that a initial camerapoint can be picked!
    this.cur_map = cur_map;

    this.setBackground(new Color((float) 0.0, (float) 0.0, (float) 0.0));

    // Camerawork code.
    if (x < (Buffer.screenx / 2)) {
      Buffer.setCX(0);
    } else if (x < cur_map.getWidth() - (Buffer.screenx / 2)) {
      Buffer.setCX(cur_map.getWidth() - Buffer.screenx);
    } else {
      Buffer.setCX(x - (Buffer.screenx / 2));
    }
    if (y < (Buffer.screeny / 2)) {
      Buffer.setCY(0);
    } else if (y < cur_map.getHeight() - (Buffer.screeny / 2)) {
      Buffer.setCY(cur_map.getHeight() - Buffer.screeny);
    } else {
      Buffer.setCY(y - (Buffer.screeny / 2));
    }

    // Don't forget to set the entity itself ;).
    Buffer.Player().s.x = x;
    Buffer.Player().s.y = y;
  }

  public void Update(int x, int y) {
    this.cur_map = Buffer.getCurMap(); // necessary?

    // Camerawork code.
    if (x < (Buffer.screenx / 2)) {
      Buffer.setCX(0);
    } else if (x < (cur_map.getWidth() * Buffer.tilesize)
        - (Buffer.screenx / 2)) {
      Buffer.setCX(x - (Buffer.screenx / 2));
    } else {
      Buffer.setCX((cur_map.getWidth() * Buffer.tilesize) - Buffer.screenx);
    }
    if (y < (Buffer.screeny / 2)) {
      Buffer.setCY(0);
    } else if (y < (cur_map.getHeight() * Buffer.tilesize)
        - (Buffer.screeny / 2)) {
      Buffer.setCY(y - (Buffer.screeny / 2));
    } else {
      Buffer.setCY((cur_map.getHeight() * Buffer.tilesize) - Buffer.screeny);
    }

    // Minor detail: Don't forget to move the entity itself ;).
    Buffer.Player().s.x = x;
    Buffer.Player().s.y = y;
  }

  public void Draw4BattleOptions(Graphics g) {
    g.drawImage(battle_menu[0], (Buffer.screenx / 2) - 25,
        Buffer.screeny - 120, this);
    g.drawImage(battle_menu[3], (Buffer.screenx / 2) - 25, Buffer.screeny - 70,
        this);
    g.drawImage(battle_menu[1], (Buffer.screenx / 2) - 75, Buffer.screeny - 95,
        this);
    g.drawImage(battle_menu[2], (Buffer.screenx / 2) + 25, Buffer.screeny - 95,
        this);
  }

  public void DrawBattleMenu(Graphics g, int option_number) {
    if (option_number < 8) {
      Draw4BattleOptions(g);

      int rx = 0;
      int ry = 0;

      g.setColor(new Color(0, 0, 0, 128));
      if (option_number != 0) {
        rx = (Buffer.screenx / 2) - 25;
        ry = Buffer.screeny - 120;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }
      if (option_number != 3) {
        rx = (Buffer.screenx / 2) - 25;
        ry = Buffer.screeny - 70;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }
      if (option_number != 1) {
        rx = (Buffer.screenx / 2) - 75;
        ry = Buffer.screeny - 95;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }
      if (option_number != 2) {
        rx = (Buffer.screenx / 2) + 25;
        ry = Buffer.screeny - 95;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }

    } else if (option_number > 9 && option_number < 14) {
      Lib_Image.spellMenu(g, Buffer.Player(), option_number - 10,
          BattleFrame.SL_choice());
    }
  }

  public void paintComponent(Graphics g) {

    super.paintComponent(g);

    g.setFont(Buffer.normaltxt);

    if (Buffer.ScaleRatio != 1.0) {
      ((Graphics2D) g).scale(Buffer.ScaleRatio, Buffer.ScaleRatio);
    }
    Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
        Buffer.screenx, Buffer.screeny, 0, 1);
    Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
        Buffer.screenx, Buffer.screeny, 1, 1);

    if (BattleFrame.Mode() < 2) {
      Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
          Buffer.screenx, Buffer.screeny, 100, 1);
      // flashing tiles
    }

    if (BattleFrame.Mode() == 2) {
      int playx = Buffer.Player().s.x - Buffer.getCX();
      int playy = Buffer.Player().s.y - Buffer.getCY();
      int maxran = Buffer.Player().s.range;
      int minran = (Buffer.Player().s.range + 3) / 3;
      int atk_type = BattleFrame.Atk_type();

      // TODO: add spell chooser!
      if (atk_type > 1 && atk_type < 6) // spell 0 is cast
      {
        Spell tempS = new Spell(Buffer.Player().spell[atk_type - 2].shortname,
            BattleFrame.SL_choice());
        maxran = tempS.range;
        minran = 0;
        if (Buffer.Player().spell[atk_type - 2].offensive == false) {
          g.drawImage(Buffer.getAtkRangeImage(), playx, playy, this);
        }
      }

      // Place targeting markers!
      for (int i = minran; i < maxran + 1; i++) {
        for (int j = 0; j < i; j++) {
          g.drawImage(Buffer.getAtkRangeImage(), playx - Buffer.tilesize * j,
              playy - Buffer.tilesize * (i - j), this);
          g.drawImage(Buffer.getAtkRangeImage(), playx + Buffer.tilesize * j,
              playy + Buffer.tilesize * (i - j), this);
          g.drawImage(Buffer.getAtkRangeImage(), playx + Buffer.tilesize
              * (i - j), playy - Buffer.tilesize * j, this);
          g.drawImage(Buffer.getAtkRangeImage(), playx - Buffer.tilesize
              * (i - j), playy + Buffer.tilesize * j, this);
        }
      }

    }

    /* TODO: Move this to Lib_Image */
    for (int i = 0; i < Buffer.numEnts(); i++) {
      /* TODO: Be sure to add clipping of off screen entities !!! */
      g.drawImage(Buffer.getEnt(i).getSprite().getFrame(Buffer.getEnt(i).s.f),
          Buffer.getEnt(i).s.x - Buffer.getCX(),
          Buffer.getEnt(i).s.y - Buffer.getCY(), this);
    }

    Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
        Buffer.screenx, Buffer.screeny, 2, 1);

    /* Layer 4!!! */
    Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
        Buffer.screenx, Buffer.screeny, 6, 1);

    /* Layer 3 */
    // Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
    // Buffer.screenx, Buffer.screeny, 3, 1);

    /* Menu Draw */
    if (BattleFrame.Mode() == 1) {
      if (BattleFrame.Bm_option() >= 0) {
        DrawBattleMenu(g, BattleFrame.Bm_option());
      } else {
        TextPanel.textBox(g, BattleFrame.TempResp());
      }
    } else if (BattleFrame.Mode() == 2) {
      // TextPanel.textBox(g,"Pick the target of your attack","Choose wisely.","Lest you make large mistakes");
      int area_size = 1;
      if (BattleFrame.Atk_type() > 1 && BattleFrame.Atk_type() < 6) {
        Spell tempS = new Spell(
            Buffer.Player().spell[BattleFrame.Atk_type() - 2].shortname,
            BattleFrame.SL_choice());
        area_size = tempS.area_size;
      }

      g.setColor(new Color(255, 255, 192));

      g.drawRect(Buffer.getEnt(BattleFrame.getTarget()).s.x - Buffer.getCX(),
          Buffer.getEnt(BattleFrame.getTarget()).s.y - Buffer.getCY(),
          Buffer.tilesize, Buffer.tilesize);

      if (area_size > 1) {
        int x = Buffer.getEnt(BattleFrame.getTarget()).s.x - Buffer.getCX();
        int y = Buffer.getEnt(BattleFrame.getTarget()).s.y - Buffer.getCY();

        // Place targeting markers!
        for (int i = 1; i < area_size; i++) {
          for (int j = 0; j < i; j++) {
            g.drawRect(x - Buffer.tilesize * j, y - Buffer.tilesize * (i - j),
                Buffer.tilesize, Buffer.tilesize);
            g.drawRect(x + Buffer.tilesize * j, y + Buffer.tilesize * (i - j),
                Buffer.tilesize, Buffer.tilesize);
            g.drawRect(x + Buffer.tilesize * (i - j), y - Buffer.tilesize * j,
                Buffer.tilesize, Buffer.tilesize);
            g.drawRect(x - Buffer.tilesize * (i - j), y + Buffer.tilesize * j,
                Buffer.tilesize, Buffer.tilesize);
          }
        }
      }
      // System.out.println("target = "+BattleFrame.getTarget());
      Lib_Image.statBox(g, 3, Buffer.screeny - 80,
          Buffer.getEnt(BattleFrame.getTarget()), false);
    } else if (BattleFrame.Mode() == 7) {
      if (Buffer.DetectTalk() > 0) {
        TextPanel.textBox(g, Buffer.getEnt(Buffer.DetectTalk()).s.resptext);
      }
    }

    if (BattleFrame.Mode() != 6) {
      /* Statistics box in top right corner! */
      Lib_Image.playerStatBox(g);
      Lib_Image.terrainStatBox(g);
    } else {
      Lib_Image.statsPage(g, Buffer.Player());
    }
  }
}
