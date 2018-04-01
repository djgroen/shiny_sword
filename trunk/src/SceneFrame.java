import static graphics.LoadImage.getImage;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*; 

/*
  SceneFrame.java
    (c)1999-2005 SSC Development Team
  Functions: 
  -Managing Cutscenes, Intros and Outros.
  Allowed Dependencies: Lib_Image
*/

public abstract class SceneFrame extends JFrame 
            implements  ActionListener, KeyListener, 
                  WindowFocusListener
{
  
  Container c = getContentPane(); 
    
  javax.swing.Timer timer;
  private JTextField prompt;
  
  private Vector<Image> frames;  

  public SceneFrame(String filename) {
    Properties scenefile = ReadProperties(filename);
    
    int i = 0;
    
    String frame = scenefile.getProperty("frame."+i,"none");
    if(!frame.equals("none")) {
      frames.addElement(getImage(frame));
    }  
    
    while(!frame.equals("none")) {
     
      frame = scenefile.getProperty("frame."+i,"none");
      if(!frame.equals("none")) {
        frames.addElement(getImage(frame));
      }  
      
    }
    
    
  }
  
  
  
  public void paintComponent(Graphics g) {
    g.drawImage(frames.elementAt(0),0,40,this);
  }  
}
