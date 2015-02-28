import graphics.ConvertImage;
import graphics.DrawImage;
import graphics.LoadImage;

import java.awt.*; 

import javax.swing.*; 

import java.io.*; 
import java.awt.event.*; import java.awt.geom.*;
import java.awt.image.*; 

/*
  RangedSequencePanel.java
    (c)1999-2004 SSC Development Team
  Functions: 
  -Running Battle Animations.
  Allowed Dependencies: Buffer.java, Entity.java
*/

public class RangedSequencePanel extends JPanel implements ActionListener
{
  Entity a; //Attacking entity
  Entity d; //Defending entity
  BufferedImage bg;
  VolatileImage bg_v;
  Image[] att_frames;
  Image def_frame;
  
  int frame = 0; //Current frame
  
  int maxframe = 5; //Ranged sequences have 4 frames.
  /* Idea: increase maxframe for counterattacks and the like! 
   * Or: Switch the entities and start out at frame 0 again O_O. 
   */
  
  Timer timer = new Timer(Buffer.TimerDelay, this); //Timer delay.TWEAKABLE
  
  String checkHit;
  int damage = 0;
  int expGained = 0;
  int levelGained = 0;
  int goldGained = 0;
  
  int oldmaxhp = 0;
  int oldavdam = 0;
  
  /* Constructor for default attack */
  public RangedSequencePanel(Entity a, Entity d) 
  {
    super(true);
    
    bg = LoadImage.loadBufferedImage(Stats.getTileBattleBackground(d.s.x/Buffer.tilesize, d.s.y/Buffer.tilesize));
    int color = Buffer.getCurMap().getTileColor(d.s.x/Buffer.tilesize, d.s.y/Buffer.tilesize, 0);
    int color2 = Buffer.getCurMap().getWallColor(d.s.x/Buffer.tilesize, d.s.y/Buffer.tilesize);
    bg = Lib_Image.insertTileTextures(bg, color, color2);
    
    att_frames = new Image[a.img_attack.length];
    for(int i = 0; i < a.img_attack.length; i++) {
      att_frames[i] = a.img_attack[i];
      //att_frames[i].setAccelerationPriority((float)1);     
      
    }
    
    /* Load & Mirror Defender frame */
    def_frame = d.img_attack[0];
    
    AffineTransform tx = AffineTransform.getScaleInstance(-1.0, 1.0); 
    tx.translate(-def_frame.getWidth(null), 0);
    AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
    
    def_frame = op.filter(ConvertImage.toBufferedImage(def_frame), null);
    
    
    this.a = a;
    this.d = d;
    frame = 0;
    checkHit = Stats.checkHit(a,d,'R');
    damage = Stats.genDmg(a.s,d.s);
    
    startAnimation();  
  }
  
  public boolean Update() {   
    boolean running = true; 
    
    frame++;    
    this.paint(this.getGraphics()); 
    
    if(frame == 3) {
      if(checkHit.contains("critical")) {
        damage *= 2;
      }
      if(checkHit.contains("hit")) {
        d.s.curhp -= damage;
        if(d.s.curhp < 1) { //Opponent dies? Then we have a KILL!
          checkHit = checkHit+"kill";
        }
      }
    }
    
    if(frame == 4) {
      expGained = Stats.calcExp(d.s,damage,checkHit);
      a.s.exp += expGained;
      if(checkHit.contains("kill") && a.s.classname != null) {
        goldGained = Stats.calcGold(d.s);
        Buffer.gold += goldGained;
      }
    }
    
    if(frame == 5) {
      if(Stats.checkLevelUp(a.s)) {
        levelGained = 1;
        oldmaxhp = a.s.maxhp;
        oldavdam = a.s.mindam + (a.s.damran/2);
        //a.exp -= Stats.calcExp(a);
        Stats.levelupEntity(a);
      }
    }
    
    this.paint(this.getGraphics());    
        
    if(frame > 4) {
      stopAnimation();
      running = false;
    }  
    return(running);
  }
  
  public boolean Force() { //Force animation updates by pressing 's' or 'd' key!
    if(frame > 4) { return(false); }
    if(frame > 3) { Update(); }
    
    return(true);
  }
  
  public void paintComponent(Graphics g) {
    ((Graphics2D) g).scale(Buffer.ScaleRatio,Buffer.ScaleRatio);
    
    g.setColor(new Color(0,0,0));
    g.fillRect(0,0,Buffer.screenx,Buffer.screeny);
    
    if(frame != 2) {
      bg_v = DrawImage.fastDraw((Graphics2D) g, bg_v, 0, 40, bg);
      //g.drawImage(bg,0,40,this);
    }
    else {
      int offset = (anim_iterator*15);
      g.setColor(new Color(192,192,192));
      for(int i = 0; i<60; i++) {
        g.fillOval((((i/6)*79+offset)%Buffer.screenx)-30,60+60*(i%6),30,15);
        g.fillOval((((i/6)*79+offset+39)%Buffer.screenx)-30,60+60*(i%6)+30,30,15);
      }  
    }  
    
    //frame mapping for 2-frame animations
    int[] framemap = {0,1,2%att_frames.length,0,0,0,0};    
    int curfr = framemap[frame];
    
    int xdef=5;
    int ydef=300; //y coord of defender.
    if(frame == 3) {
      if(d.s.curhp>0 || frame < 2) {
        g.drawImage(def_frame,xdef,ydef-def_frame.getHeight(this),this);
      }
    }
    else {
      g.drawImage(att_frames[curfr],Buffer.screeny-5-att_frames[curfr].getWidth(this),ydef+30-att_frames[curfr].getHeight(this),this);

    }

    
    
    
    
    Lib_Image.targetStatBox(g, d);
    Lib_Image.playerStatBox(g);
       
    if(frame < 3) {
      Lib_Image.battleBox(g, a.s.name+" attacks from distance...","","");
    }
    else if(frame == 3) {
      String line1 = a.s.name+" attacks from distance...";
      String line2 = "...and inflicts "+damage+" damage!";
      String line3 = "";
      if(checkHit.contains("backstab")) {
        line1 = line1 + "hitting the back!";
      }
      else if(checkHit.contains("miss")) {
        line2 = "...but misses the opponent.";
      }
      else if(checkHit.contains("dodge")) {
        line2 = "...but "+d.s.name+" dodges the attack!";
      }
      else if(checkHit.contains("kill")) {
        line3 = d.s.name+" dies in honor...";
      }
      Lib_Image.battleBox(g,line1,line2,line3);
    }  
    else if(frame == 4) {
      Lib_Image.reportSpoils(g, a.s.name, expGained, goldGained);
    }  
    else if(frame == 5) {
      if(levelGained == 0) {
        Lib_Image.battleBox(g,a.s.name+" gains no level.","","");
      }  
      else {
        Lib_Image.battleBox(g,a.s.name+" becomes level "+a.s.level+".",
                            "Max HP increases by "+(a.s.maxhp-oldmaxhp),
                            "Average Damage increases by "+(a.s.mindam+(a.s.damran/2.0)-oldavdam));
      }
    }
    
  }    
  
  public synchronized void startAnimation() {
    timer.start();
  }

  public synchronized void stopAnimation() {
    timer.stop();
  }
  
  private int anim_delay = Buffer.AnimDelay*6; //Animation delay per frame. TWEAKABLE
  private int anim_iterator = 0;

  public void actionPerformed(ActionEvent e) {     
    //tile & sprite animation
    anim_iterator++;
    if(anim_iterator>=anim_delay) {
      anim_iterator = 0;
      Update();      
    }
    if(frame == 2) {
      //if(anim_iterator%2 == 0) { 
        this.paint(this.getGraphics()); 
      //}
    }
  }
}  