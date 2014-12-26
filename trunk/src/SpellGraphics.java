import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Vector;

import javax.swing.JPanel;


public class SpellGraphics {
  public static void drawLaunch(Graphics g, Vector<BufferedImage> i, int frame, int animiter, int animdelay, int x, int y, JPanel parent) {
    int h = i.elementAt(0).getHeight(parent);
    if(frame == 0 && animiter%2==1) {
      g.drawImage(i.elementAt(animiter%3),x+400,y-h,parent);      
    }
    else if(frame == 1) {
      g.drawImage(i.elementAt(animiter%3),x+400-(200*animiter/(animdelay*5)),y-h,parent);      
    }
  }
}
