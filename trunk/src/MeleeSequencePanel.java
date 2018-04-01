import static graphics.ConvertImage.toBufferedImage;
import static graphics.LoadImage.loadBufferedImage;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import static java.awt.geom.AffineTransform.getScaleInstance;
import java.awt.image.*;
import static java.awt.image.AffineTransformOp.TYPE_NEAREST_NEIGHBOR;
import static java.lang.System.out;
import javax.swing.*;

/*
  MeleeSequencePanel.java
    (c)1999-2004 SSC Development Team
  Functions: 
  -Running Battle Animations.
  Allowed Dependencies: Buffer.java, Entity.java
*/

public class MeleeSequencePanel extends JPanel implements ActionListener
{
  Entity a; //Attacking entity
  Entity d; //Defending entity
  BufferedImage bg;
  Image[] att_frames;
  Image def_frame;
  
  int frame = 0; //Current frame
  
  int maxframe = 3; //Starts out at 3 for normal sequences
  /* Idea: increase maxframe for counterattacks and the like! 
   * Or: Switch the entities and start out at frame 0 again O_O. 
   */
  
  Timer timer = new Timer(TimerDelay, this); //Timer delay.TWEAKABLE
  
  String checkHit;
  int damage = 0;
  int expGained = 0;
  int goldGained = 0;
  int levelGained = 0;
  int oldmaxhp = 0;
  int oldavdam = 0;
  
  /* Constructor for default attack */
  public MeleeSequencePanel(Entity a, Entity d) 
  {
    super(true);
  
    bg = loadBufferedImage(getTileBattleBackground(d.s.x/tilesize, d.s.y/tilesize));
    int color = getCurMap().getTileColor(d.s.x/tilesize, d.s.y/tilesize, 0);
    int color2 = getCurMap().getWallColor(d.s.x/tilesize, d.s.y/tilesize);
    bg = insertTileTextures(bg, color, color2);
    att_frames = new Image[a.img_attack.length];
    for(int i = 0; i < a.img_attack.length; i++) {
      att_frames[i] = a.img_attack[i];
    }
    
    /* Load & Mirror Defender frame */
    def_frame = d.img_attack[0];
    // Dirty !
    while(def_frame.getWidth(null) < 0) {    }
    
    AffineTransform tx = getScaleInstance(-1.0, 1.0); 
    tx.translate(-def_frame.getWidth(null), 0);
    AffineTransformOp op = new AffineTransformOp(tx, TYPE_NEAREST_NEIGHBOR);
    
    def_frame = op.filter(toBufferedImage(def_frame), null);
    
    
    this.a = a;
    this.d = d;
    frame = 0;
    checkHit = checkHit(a, d, 'M');
    damage = genDmg(a.s, d.s);
    startAnimation();  
  }
  
  public void rpTextBox() {
    int xw = ScrW();
    int yw = ScrH();
    this.repaint(4, yw-104, xw-8, 100);
  }
  
  public boolean Update() {   
    boolean running = true; 
    
    frame++;    
    //this.paint(this.getGraphics()); 
    
        out.println("Hit type = "+checkHit);
    
    if(frame == 1) {
      if(checkHit.contains("critical")) {
        damage *= 2;
      }
      if(checkHit.contains("hit")) {
        d.s.curhp -= damage;
        if(d.s.curhp < 1) { //Opponent dies? Then we have a KILL!
          checkHit = checkHit+"kill";
          d.s.curhp=0;
        }
        this.repaint(3,3,150,68);
      }
      this.repaint(0,80,ScrW(),ScrH()-80);
    }
    
    if(frame == 2) {
        expGained = calcExp(d.s,damage,checkHit);
        a.s.exp += expGained;
        if(checkHit.contains("kill") && a.s.classname != null) {
          goldGained = calcGold(d.s);
                gold += goldGained;
        }
      this.repaint(0,80,ScrW(),ScrH()-80);
    }
    
    if(frame == 3) {
      if(   checkLevelUp(a.s)) {
        levelGained = 1;
        oldmaxhp = a.s.maxhp;
        oldavdam = a.s.mindam + (a.s.damran/2);
        //a.exp -= Stats.calcExp(a);
                levelupEntity(a);
      }
      this.repaint(0,80,ScrW(),ScrH()-80);
    }  
    
    //this.paint(this.getGraphics());    
        
    if(frame > 2) {
      stopAnimation();
      running = false;
      //bg = null;
      //att_frames = null;
      //def_frame = null;
    } 
    
    this.rpTextBox();
    return(running);
  }
  
  public boolean Force() { //Force animation updates by pressing 's' or 'd' key!
    if(frame > 2) { return(false); }
    if(frame > 1) { Update(); }
       
    return(true);
  }
  
  public void paintComponent(Graphics g) {
    ((Graphics2D) g).scale(ScaleRatio, ScaleRatio);
    
    g.setColor(new Color(0,0,0));
    
    g.fill3DRect(0,0, screenx, screeny,true);
    
    g.drawImage(bg,0,40,this);
    
    int xdef=5;
    int ydef=300; //y coord of defender.
    if(d.s.curhp>0 || frame < 2) {
      g.drawImage(def_frame,xdef,ydef-def_frame.getHeight(this),this);
    }
      
    //frame mapping for 2-frame animations
    
    int[] framemap = {0,1,2%att_frames.length,0,0};    
    int curfr = framemap[frame];
    //System.out.println(frame+"/"+curfr+"/"+att_frames.length);
    
    g.drawImage(att_frames[curfr],screeny-5-att_frames[curfr].getWidth(this),ydef+30-att_frames[curfr].getHeight(this),this);
    //g.drawImage(def_frame,350-def_frame.getWidth(this),40,this);
    
        targetStatBox(g, d);
        playerStatBox(g);
    
    if(frame == 0) {
            battleBox(g,a.s.name+" attacks...","","");
    }
    else if(frame == 1) {
      String line1 = a.s.name+" attacks...";
      String line2 = "...and inflicts "+damage+" damage!";
      String line3 = "";
      if(checkHit.contains("backstab")) {
        line1 = line1 + "from the back!";
      }
      if(checkHit.contains("miss")) {
        line2 = "...but misses the opponent.";
      }
      else if(checkHit.contains("dodge")) {
        line2 = "...but "+d.s.name+" dodges the attack!";
      }
      else if(checkHit.contains("kill")) {
        line3 = d.s.name+" dies in honor...";
      }
            battleBox(g,line1,line2,line3);
    }  
    else if(frame == 2) {
            reportSpoils(g, a.s.name, expGained, goldGained);
    }  
    else if(frame == 3) {
      if(levelGained == 0) {
                battleBox(g,a.s.name+" gains no level.","","");
      }  
      else if(a.s.classname != null) {
                battleBox(g,a.s.name+" becomes level "+a.s.level+".",
                            "Max HP increases by "+(a.s.maxhp-oldmaxhp),
                            "Average Damage increases by "+(a.s.mindam+(a.s.damran/2.0)-oldavdam));
      } else {
                battleBox(g,a.s.name+" is on a rampage!",a.s.name+" increases in power due to high morale!!","");
      }
    }
    
  }    
  
  public synchronized void startAnimation() {
    timer.start();
  }

  public synchronized void stopAnimation() {
    timer.stop();
  }
  
  private int anim_delay = AnimDelay*4; //Animation delay per frame. TWEAKABLE
  private int anim_iterator = 0;

  public void actionPerformed(ActionEvent e) {     
    //tile & sprite animation
    anim_iterator++;
    if(anim_iterator>=anim_delay) {
      anim_iterator = 0;
      Update();
    }
  }
}  