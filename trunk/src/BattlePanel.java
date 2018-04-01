import static graphics.LoadImage.getImage;
import java.awt.*;
import javax.swing.*;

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
    battle_menu[0] = getImage("interface/new/attack.png");
    battle_menu[2] = getImage("interface/new/item.png");
    battle_menu[3] = getImage("interface/new/stay.png");
    battle_menu[1] = getImage("interface/new/spells.png");

    // X and Y are left in so that a initial camerapoint can be picked!
    this.cur_map = cur_map;

    this.setBackground(new Color((float) 0.0, (float) 0.0, (float) 0.0));

    // Don't forget to set the entity itself ;).
        Player().s.x = x;
        Player().s.y = y;
        UpdatePlayerCamera();
  }

  public void Update(int x, int y) {
    // Minor detail: Don't forget to move the entity itself ;).
        Player().s.x = x;
        Player().s.y = y;
  }

  public void Draw4BattleOptions(Graphics g) {
    g.drawImage(battle_menu[0], (screenx / 2) - 25,
        screeny - 120, this);
    g.drawImage(battle_menu[3], (screenx / 2) - 25, screeny - 70,
        this);
    g.drawImage(battle_menu[1], (screenx / 2) - 75, screeny - 95,
        this);
    g.drawImage(battle_menu[2], (screenx / 2) + 25, screeny - 95,
        this);
  }

  public void DrawBattleMenu(Graphics g, int option_number) {
    if (option_number < 8) {
      Draw4BattleOptions(g);

      int rx = 0;
      int ry = 0;

      g.setColor(new Color(0, 0, 0, 128));
      if (option_number != 0) {
        rx = (  screenx / 2) - 25;
        ry =    screeny - 120;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }
      if (option_number != 3) {
        rx = (  screenx / 2) - 25;
        ry =    screeny - 70;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }
      if (option_number != 1) {
        rx = (  screenx / 2) - 75;
        ry =    screeny - 95;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }
      if (option_number != 2) {
        rx = (  screenx / 2) + 25;
        ry =    screeny - 95;
        g.fillRect(rx + 1, ry + 1, 48, 48);
      }

    } else if (option_number > 9 && option_number < 14) {
            spellMenu(g, Player(), option_number - 10,
            SL_choice());
    }
  }

  public void paintComponent(Graphics g) {

    super.paintComponent(g);

    g.setFont(normaltxt);

    if (ScaleRatio != 1.0) {
      ((Graphics2D) g).scale(ScaleRatio, ScaleRatio);
    }
        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 0, 1);
        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 1, 1);

    if (Mode() < 2) {
            renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 100, 1);
      // flashing tiles
    }

    if (Mode() == 2) {
      int playx = Player().s.x - getCX();
      int playy = Player().s.y - getCY();
      int maxran = Player().s.range;
      int minran = (Player().s.range + 3) / 3;
      int atk_type = Atk_type();

      // TODO: add spell chooser!
      if (atk_type > 1 && atk_type < 6) // spell 0 is cast
      {
        Spell tempS = new Spell(Player().spell[atk_type - 2].shortname,
                SL_choice());
        maxran = tempS.range;
        minran = 0;
        if (    Player().spell[atk_type - 2].offensive == false) {
          g.drawImage(getAtkRangeImage(), playx, playy, this);
        }
      }

      // Place targeting markers!
      for (int i = minran; i < maxran + 1; i++) {
        for (int j = 0; j < i; j++) {
          g.drawImage(getAtkRangeImage(), playx - tilesize * j,
              playy - tilesize * (i - j), this);
          g.drawImage(getAtkRangeImage(), playx + tilesize * j,
              playy + tilesize * (i - j), this);
          g.drawImage(getAtkRangeImage(), playx + tilesize
              * (i - j), playy - tilesize * j, this);
          g.drawImage(getAtkRangeImage(), playx - tilesize
              * (i - j), playy + tilesize * j, this);
        }
      }

    }

    /* TODO: Move this to Lib_Image */
    for (int i = 0; i < numEnts(); i++) {
      /* TODO: Be sure to add clipping of off screen entities !!! */
      g.drawImage(getEnt(i).getSprite().getFrame(getEnt(i).s.f),
            getEnt(i).s.x - getCX(),
            getEnt(i).s.y - getCY(), this);
    }

        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 2, 1);

    /* Layer 4!!! */
        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 6, 1);

    /* Layer 3 */
    // Lib_Image.renderMap(cur_map, g, this, Buffer.getCX(), Buffer.getCY(),
    // Buffer.screenx, Buffer.screeny, 3, 1);

    /* Menu Draw */
    if (Mode() == 1) {
      if (  Bm_option() >= 0) {
        DrawBattleMenu(g, Bm_option());
      } else {
                textBox(g, TempResp());
      }
    } else if (Mode() == 2) {
      // TextPanel.textBox(g,"Pick the target of your attack","Choose wisely.","Lest you make large mistakes");
      int area_size = 1;
      if (  Atk_type() > 1 && Atk_type() < 6) {
        Spell tempS = new Spell(
                Player().spell[Atk_type() - 2].shortname,
                SL_choice());
        area_size = tempS.area_size;
      }

      g.setColor(new Color(255, 255, 192));

      g.drawRect(getEnt(getTarget()).s.x - getCX(),
            getEnt(getTarget()).s.y - getCY(), tilesize, tilesize);

      if (area_size > 1) {
        int x = getEnt(getTarget()).s.x - getCX();
        int y = getEnt(getTarget()).s.y - getCY();

        // Place targeting markers!
        for (int i = 1; i < area_size; i++) {
          for (int j = 0; j < i; j++) {
            g.drawRect(x - tilesize * j, y - tilesize * (i - j), tilesize, tilesize);
            g.drawRect(x + tilesize * j, y + tilesize * (i - j), tilesize, tilesize);
            g.drawRect(x + tilesize * (i - j), y - tilesize * j, tilesize, tilesize);
            g.drawRect(x - tilesize * (i - j), y + tilesize * j, tilesize, tilesize);
          }
        }
      }
      // System.out.println("target = "+BattleFrame.getTarget());
            statBox(g, 3, screeny - 80,
            getEnt(getTarget()), false);
    } else if (Mode() == 7) {
      if (  DetectTalk() > 0) {
                textBox(g, getEnt(DetectTalk()).s.resptext);
      }
    }

    if (Mode() != 6) {
      /* Statistics box in top right corner! */
            playerStatBox(g);
            terrainStatBox(g);
    } else {
            statsPage(g, Player());
    }
  }
}
