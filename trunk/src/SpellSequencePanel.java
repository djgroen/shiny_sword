import static graphics.ConvertImage.toBufferedImage;
import static graphics.LoadImage.loadBufferedImage;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import static java.awt.geom.AffineTransform.getScaleInstance;
import java.awt.image.*;
import static java.awt.image.AffineTransformOp.TYPE_NEAREST_NEIGHBOR;
import static java.lang.Math.abs;
import static java.lang.System.out;
import javax.swing.*;
import static mathequations.Motions.UpDown;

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

  Timer timer = new Timer(TimerDelay, this); // Timer delay.TWEAKABLE

  char type; // var to indicate the type of spell attack.

  int expGained = 0;
  int levelGained = 0;
  int goldGained = 0;

  // memory vars for levelup.
  int oldmaxhp = 0;
  int oldavdam = 0;

  int intensity = 0; // amount of damage or points healed

  public void rpTextBox() {
    int xw = ScrW();
    int yw = ScrH();
    this.repaint(4, yw - 104, xw - 8, 100);
  }

  /* Constructor for default attack */
  public SpellSequencePanel(Entity a, Entity[] def, Spell s) {
    super(true);

    this.d = def;

    bg = loadBufferedImage(getTileBattleBackground(d[0].s.x
        / tilesize, d[0].s.y / tilesize));
    int color = getCurMap().getTileColor(d[0].s.x / tilesize,
        d[0].s.y / tilesize, 0);
    int color2 = getCurMap().getWallColor(d[0].s.x / tilesize,
        d[0].s.y / tilesize);
    bg = insertTileTextures(bg, color, color2);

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

      AffineTransform tx = getScaleInstance(-1.0, 1.0);
      tx.translate(-def_frames[i].getWidth(null), 0);
      AffineTransformOp op = new AffineTransformOp(tx, TYPE_NEAREST_NEIGHBOR);

      def_frames[i] = op.filter(toBufferedImage(def_frames[i]), null);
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
                out.println("MP Cost paid by "+a.s.name);
      }
      if (a.s.curmp < 0) {
                out
            .println("Stupid development error in SpellSequence class. Mail Derek about this blooper ;).");
      }

      intensity += abs(d[curdef].s.curhp - oldhp);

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
            out.println("Intensity measured is: "+intensity);
      expGained += calcExp(d[curdef].s, intensity, "hit");
      a.s.exp += expGained;
      intensity = 0;
      if (type == 'k' && a.s.classname != null) {
        goldGained = calcGold(d[curdef].s);
                gold += goldGained;
      }
    }

    // Repeat animation for multiple targets!
    if (curdef < d.length - 1 && frame == maxframe - 1) {
      curdef++;
      frame -= 2;
      setType();
    }

    if (frame == maxframe) {
      if (  checkLevelUp(a.s)) {
        levelGained = 1;
        oldmaxhp = a.s.maxhp;
        oldavdam = a.s.mindam + (a.s.damran / 2);

                levelupEntity(a);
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

  private int xdef = ScrW() / 20; // x coord of defender.
  private int ydef = ScrH() * 2 / 3; // y coord of defender.

  public void paintComponent(Graphics g) {
    ((Graphics2D) g).scale(ScaleRatio, ScaleRatio);

    g.setColor(new Color(0, 0, 0));

    g.fill3DRect(0, 0, screenx, screeny, true);

    g.drawImage(bg, 0, 80, this);

    if (d[curdef].s.curhp > 0 || frame < 2) {
      g.drawImage(def_frames[curdef], xdef,
          ydef - def_frames[curdef].getHeight(this), this);
    }

    int sp = AnimDelay / 5;

    /* Spell animations! */
    if (s.animation_type.equals("Flashing Above")) {
      if (frame == 1 && (anim_iterator / sp) % 2 == 1) {

        g.setColor(new Color(255, 255, 255));

        g.drawImage(s.spellImage.elementAt(0), xdef, (ScrH() / 3) + 5
            *   UpDown(anim_iterator / sp, 10), this);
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
            drawLaunch(g, s.spellImage, frame, anim_iterator, AnimDelay, xdef, ydef, this);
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
        screeny - 5 - att_frames[curfr].getWidth(this), ydef + 30
            - att_frames[curfr].getHeight(this), this);
    // g.drawImage(def_frame,350-def_frame.getWidth(this),40,this);

        targetStatBox(g, d[curdef]);
        playerStatBox(g);

    if (frame < maxframe - 2) {
            battleBox(g, a.s.name + " casts " + s.name + "...", "", "");
    } else if (frame == maxframe - 2) {
      if (type == 'h') {
                battleBox(g, a.s.name + " casts " + s.name + " on "
            + d[curdef].s.name + "...", "...and heals " + intensity
            + " hit points!", "");
      } else if (type == 'd') {
                battleBox(g, a.s.name + " casts " + s.name + " on "
            + d[curdef].s.name + "...", "...and inflicts " + intensity + " "
            + s.effect + "!", "");
      }
      // else if(type == 'm') {
      // Lib_Image.battleBox(g,a.s.name+" casts "+s.name+"...","...but "+d[curdef].s.name+" is unaffected!","");
      // }
      else if (type == 'k') {
                battleBox(g, a.s.name + " casts " + s.name + "...",
            "...and inflicts in total " + intensity + " damage!",
            d[curdef].s.name + " dies in honor...");
      }
    } else if (frame == maxframe - 1) {
            reportSpoils(g, a.s.name, expGained, goldGained);
    } else if (frame == maxframe) {
      if (levelGained == 0) {
                battleBox(g, a.s.name + " gains no level.", "", "");
      } else {
                battleBox(g, a.s.name + " becomes level " + a.s.level + ".",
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

  private int anim_delay = AnimDelay * 4; // Animation delay per frame.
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
      if (anim_iterator >= AnimDelay * 10) {
        anim_iterator = 0;
        Update();
        this.paint(this.getGraphics());
      }
      if (anim_iterator % AnimDelay == 1) {
        this.repaint(0, 80, ScrW(), ScrH() - 80);
      }
    }

  }
}