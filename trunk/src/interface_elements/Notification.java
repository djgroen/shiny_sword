package interface_elements;

import java.awt.Color;
import java.awt.Font;
import static java.awt.Font.BOLD;
import java.awt.Graphics;
import java.util.Vector;
import static parsing.StringExtraction.splitLines;

public class Notification {
  public static Vector<String> notifications = new Vector<String>();
  public static Vector<Integer> time_remaining = new Vector<Integer>();
  public static Font f;
  
  public static void Expire() {
    int i=0;
    while(i<notifications.size()) {
      time_remaining.set(i, (time_remaining.get(i) - 1));
      if(time_remaining.get(i)<1) {
        notifications.remove(i);
        time_remaining.remove(i);
      } else {
        i++;
      }
    }
  }
  
  public static void Add(Graphics g, String a) {
    f = new Font("Dialog", BOLD, 14);
    Vector<String> as = splitLines(g.getFontMetrics(f),a,600);
    for(int i=0; i<as.size(); i++) {
      if(as.get(i).length() > 0) {
        notifications.add(as.get(i));
        time_remaining.add(10);
      }
    }
  }
  
  public static void Add(String a) {
    notifications.add(a);
    time_remaining.add(10);
  }
  
  public static void Draw(Graphics g, int xmax, int ymax) {
    for(int i=0; i<notifications.size(); i++) {
      g.setColor(new Color(64, 64, 0)); 
      g.drawString(notifications.get(i), 7, ymax + 8 -((notifications.size()-i)*20));
      g.setColor(new Color(255, 255, 192));    
      g.drawString(notifications.get(i), 5, ymax + 10 -((notifications.size()-i)*20));
      
    }
  }
}
