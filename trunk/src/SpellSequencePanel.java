import graphics.ConvertImage;
import graphics.LoadImage;

import java.awt.*;

import javax.swing.*;

import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;

/*
 SpellSequencePanel.java
 (c)1999-2005 SSC Development Team
 Functions: 
 -Running Spellcasting Animations.
 Allowed Dependencies: Buffer.java, Entity.java
 */

public class SpellSequencePanel extends JPanel implements ActionListener {
  Entity a; // Attacking entity
  Entity[] d; // Defending entities
  Spell s; // Spell being used
  BufferedImage bg;
  Image[] att_frames;
  Image[] def_frames;

  int frame = 0; // Current frame

  // frame mapping for attack animations
  int curfr = 0;
  // defender index tracker
  int curdef = 0;

  int maxframe = 4; // Starts out at 3 for normal sequences

  /*
   * Idea: increase maxframe for counterattacks and the like! Or: Switch the
   * entities and start out at frame 0 again O_O.
   */

  Timer timer = new Timer(Buffer.TimerDelay, this); // Timer delay.TWEAKABLE

  char type; // var to indicate the type of spell attack.

  int expGained = 0;
  int levelGained = 0;
  int goldGained = 0;

  // memory vars for levelup.
  int oldmaxhp = 0;
  int oldavdam = 0;

  int intensity = 0; // amount of damage or points healed

  public void rpTextBox() {
    int xw = Buffer.ScrW();
    int yw = Buffer.ScrH();
    this.repaint(4, yw - 104, xw - 8, 100);
  }

  /* Constructor for default attack */
  public SpellSequencePanel(Entity a, Entity[] def, Spell s) {
    super(true);

    this.d = def;

    bg = LoadImage.loadBufferedImage(Stats.getTileBattleBackground(d[0].s.x
        / Buffer.tilesize, d[0].s.y / Buffer.tilesize));
    int color = Buffer.getCurMap().getTileColor(d[0].s.x / Buffer.tilesize,
        d[0].s.y / Buffer.tilesize, 0);
    int color2 = Buffer.getCurMap().getWallColor(d[0].s.x / Buffer.tilesize,
        d[0].s.y / Buffer.tilesize);
    bg = Lib_Image.insertTileTextures(bg, color, color2);

    att_frames = new Image[a.img_attack.length];
    for (int i = 0; i < a.img_attack.length; i++) {
      att_frames[i] = a.img_attack[i];
    }

    this.a = a;

    /* Scan map for entities within spell effect area */
    // int[] adj_ents = Buffer.getAdjacentEnts(def, -1, s.area_size-1, false);

    /* Make a list of affected entities */
    // this.d = new Entity[adj_ents.length];
    // for(int i=0; i<adj_ents.length; i++) {
    // System.out.println(adj_ents[i]+ "adj ent.");
    // this.d[i] = Buffer.getEnt(adj_ents[i]);
    // }

    /* Load & Mirror Defender frames */
    def_frames = new Image[d.length];

    for (int i = 0; i < d.length; i++) {

      def_frames[i] = this.d[i].img_attack[0];

      AffineTransform tx = AffineTransform.getScaleInstance(-1.0, 1.0);
      tx.translate(-def_frames[i].getWidth(null), 0);
      AffineTransformOp op = new AffineTransformOp(tx,
          AffineTransformOp.TYPE_NEAREST_NEIGHBOR);

      def_frames[i] = op.filter(ConvertImage.toBufferedImage(def_frames[i]), null);
    }
    // Dirty !
    while (def_frames[d.length - 1].getWidth(null) < 0) {
    }

    /* Load spell */
    this.s = s;
    frame = 0;

    setType();

    startAnimation();
  }

  private void setType() {
    /* define effect type here */
    if (s.effect.equals("Heal")) {
      type = 'h';
    }
    if (s.effect.equals("Normal Damage")) {
      type = 'd';
    }
    if (s.effect.equals("Fire Damage")) {
      type = 'd';
    }
    if (s.effect.equals("Lightning Damage")) {
      type = 'd';
    }
    if (s.effect.equals("Blast Damage")) {
      type = 'd';
    }
  }

  public boolean Update() {
    boolean running = true;

    if (frame < maxframe - 3) {
      curfr++;
      curfr = curfr % att_frames.length;
    }

    frame++;
    if (frame == maxframe - 2) {
      // do spell effect here
      int oldhp = d[curdef].s.curhp;

      d[curdef] = s.doEffect(a, d[curdef]);
      if (curdef < 1) {
        a.s.curmp -= s.mp_cost;
        System.out.println("MP Cost paid by "+a.s.name);
      }
      if (a.s.curmp < 0) {
        System.out
            .println("Stupid development error in SpellSequence class. Mail Derek about this blooper ;).");
      }

      intensity += Math.abs(d[curdef].s.curhp - oldhp);

      if (d[curdef].s.curhp < 1) { // Opponent dies? Then we have a KILL!
        type = 'k';
        // System.out.println(curdef+" died.");
      }
      // Add other status types :).

      /*
       * for(int i=0; i<d.length; i++) {
       * System.out.println(d[curdef].s.curhp+"...STATUS of "+curdef); }
       */

    }

    if (frame == maxframe - 1) {
      System.out.println("Intensity measured is: "+intensity);
      expGained += Stats.calcExp(d[curdef].s, intensity, "hit");
      a.s.exp += expGained;
      intensity = 0;
      if (type == 'k' && a.s.classname != null) {
        goldGained = Stats.calcGold(d[curdef].s);
        Buffer.gold += goldGained;
      }
    }

    // Repeat animation for multiple targets!
    if (curdef < d.length - 1 && frame == maxframe - 1) {
      curdef++;
      frame -= 2;
      setType();
    }

    if (frame == maxframe) {
      if (Stats.checkLevelUp(a.s)) {
        levelGained = 1;
        oldmaxhp = a.s.maxhp;
        oldavdam = a.s.mindam + (a.s.damran / 2);

        Stats.levelupEntity(a);
      }
    }

    if (frame > maxframe - 1) {
      stopAnimation();
      running = false;
    }

    this.repaint();

    return (running);
  }

  public boolean Force() { // Force animation updates by pressing 's' or 'd'
                           // key!
    if (frame > maxframe - 1) {
      return (false);
    }
    if (frame > maxframe - 3) {
      Update();
    }

    return (true);
  }

  private int xdef = Buffer.ScrW() / 20; // x coord of defender.
  private int ydef = Buffer.ScrH() * 2 / 3; // y coord of defender.

  public void paintComponent(Graphics g) {
    ((Graphics2D) g).scale(Buffer.ScaleRatio, Buffer.ScaleRatio);

    g.setColor(new Color(0, 0, 0));

    g.fill3DRect(0, 0, Buffer.screenx, Buffer.screeny, true);

    g.drawImage(bg, 0, 80, this);

    if (d[curdef].s.curhp > 0 || frame < 2) {
      g.drawImage(def_frames[curdef], xdef,
          ydef - def_frames[curdef].getHeight(this), this);
    }

    int sp = Buffer.AnimDelay / 5;

    /* Spell animations! */
    if (s.animation_type.equals("Flashing Above")) {
      if (frame == 1 && (anim_iterator / sp) % 2 == 1) {

        g.setColor(new Color(255, 255, 255));

        g.drawImage(s.spellImage.elementAt(0), xdef, (Buffer.ScrH() / 3) + 5
            * mathequations.Motions.UpDown(anim_iterator / sp, 10), this);
        //System.out.println(anim_iterator + " " + sp);
      }
    }
    if (s.animation_type.equals("Two-Frame Base")) {
      if (frame == 1 && (anim_iterator / sp) % 2 == 1) {
        g.drawImage(s.spellImage.elementAt(0), xdef + 9, ydef - 26, this);
      } else {
        g.drawImage(s.spellImage.elementAt(1), xdef + 9, ydef - 26, this);
      }
    }
    if (s.animation_type.equals("Three-Frame Launch")) {
      SpellGraphics.drawLaunch(g, s.spellImage, frame, anim_iterator,
          Buffer.AnimDelay, xdef, ydef, this);
    }
    if (s.animation_type.equals("Three-Frame Base")) {
      if (frame == 1 && (anim_iterator / sp) % 3 == 1) {
        g.drawImage(s.spellImage.elementAt(2), xdef, ydef - 26, this);
      } else if (frame == 1 && (anim_iterator / sp) % 3 == 2) {
        g.drawImage(s.spellImage.elementAt(1), xdef, ydef - 26, this);
      } else {
        g.drawImage(s.spellImage.elementAt(0), xdef, ydef - 26, this);
      }
    }
    if (s.animation_type.equals("Three-Frame Above")) {
      if (frame == 1 && (anim_iterator / sp) % 3 == 1) {
        g.drawImage(s.spellImage.elementAt(2), xdef, 0, this);
      } else if (frame == 1 && (anim_iterator / sp) % 3 == 2) {
        g.drawImage(s.spellImage.elementAt(1), xdef, 0, this);
      } else if (frame == 1) {
        g.drawImage(s.spellImage.elementAt(0), xdef, 0, this);
      }
    }

    g.drawImage(att_frames[curfr],
        Buffer.screeny - 5 - att_frames[curfr].getWidth(this), ydef + 30
            - att_frames[curfr].getHeight(this), this);
    // g.drawImage(def_frame,350-def_frame.getWidth(this),40,this);

    Lib_Image.targetStatBox(g, d[curdef]);
    Lib_Image.playerStatBox(g);

    if (frame < maxframe - 2) {
      Lib_Image.battleBox(g, a.s.name + " casts " + s.name + "...", "", "");
    } else if (frame == maxframe - 2) {
      if (type == 'h') {
        Lib_Image.battleBox(g, a.s.name + " casts " + s.name + " on "
            + d[curdef].s.name + "...", "...and heals " + intensity
            + " hit points!", "");
      } else if (type == 'd') {
        Lib_Image.battleBox(g, a.s.name + " casts " + s.name + " on "
            + d[curdef].s.name + "...", "...and inflicts " + intensity + " "
            + s.effect + "!", "");
      }
      // else if(type == 'm') {
      // Lib_Image.battleBox(g,a.s.name+" casts "+s.name+"...","...but "+d[curdef].s.name+" is unaffected!","");
      // }
      else if (type == 'k') {
        Lib_Image.battleBox(g, a.s.name + " casts " + s.name + "...",
            "...and inflicts in total " + intensity + " damage!",
            d[curdef].s.name + " dies in honor...");
      }
    } else if (frame == maxframe - 1) {
      Lib_Image.reportSpoils(g, a.s.name, expGained, goldGained);
    } else if (frame == maxframe) {
      if (levelGained == 0) {
        Lib_Image.battleBox(g, a.s.name + " gains no level.", "", "");
      } else {
        Lib_Image.battleBox(g, a.s.name + " becomes level " + a.s.level + ".",
            "Max HP increases by " + (a.s.maxhp - oldmaxhp),
            "Average Damage increases by "
                + (a.s.mindam + (a.s.damran / 2.0) - oldavdam));
      }
    }

  }

  public synchronized void startAnimation() {
    timer.start();
  }

  public synchronized void stopAnimation() {
    timer.stop();
  }

  private int anim_delay = Buffer.AnimDelay * 4; // Animation delay per frame.
                                                 // TWEAKABLE
  private int anim_iterator = 0;

  public void actionPerformed(ActionEvent e) {
    // tile & sprite animation
    anim_iterator++;

    this.repaint();// xdef,xdef+(Buffer.ScrW()/3),0,Buffer.ScrH());

    if (frame != 1) {
      if (anim_iterator >= anim_delay) {
        anim_iterator = 0;
        Update();
      }
    } else {
      if (anim_iterator >= Buffer.AnimDelay * 10) {
        anim_iterator = 0;
        Update();
        this.paint(this.getGraphics());
      }
      if (anim_iterator % Buffer.AnimDelay == 1) {
        this.repaint(0, 80, Buffer.ScrW(), Buffer.ScrH() - 80);
      }
    }

  }
}