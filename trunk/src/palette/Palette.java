package palette;

import java.awt.*;
import java.awt.event.*;
import static java.awt.event.MouseEvent.BUTTON1;
import static java.awt.event.MouseEvent.BUTTON3;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.System.out;
import java.util.*;
import javax.swing.*;

/*
 Palette.java 
 (c)1999-2003 SSC Development Team
 Function: Managing the palette.
 Allowed Dependencies: None	
 */

public class Palette extends JPanel implements MouseListener {
  // These are the methods that must be implemented
  // in order to create a color chooser panel.

  private Vector<Color> colors = new Vector<>();
  public Color[] current_color = new Color[2];
  int custom_ramp_index = 0;

  public Palette() {

    // OOgly Transparent Hot Pink ;)
    colors.addElement(new Color(255, 0, 255, 0));

    current_color[0] = new Color(0, 0, 0);
    current_color[1] = new Color(255, 0, 255, 0);
    
    // Grays
    for (int i = 0; i < 20; i++) {
      colors.addElement(new Color((255 * i) / 20, (255 * i) / 20,
          (255 * i) / 20));
    }

    // Blues
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(255 - ((255 * i) / 10),
          255 - ((255 * i) / 10), 255));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(0, 0, 255 - ((255 * i) / 10)));
    }

    // Greens
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(0, (255 * i) / 10, 0));
    }
    for (int i = 0; i < 9; i++) {
      colors.addElement(new Color((255 * i) / 9, 255, (255 * i) / 9));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(64 + (192 * i) / 10, 225 + i * 3,
          (255 * i) / 10));
    }

    // Reds
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(255, 255 - ((255 * i) / 10),
          255 - ((255 * i) / 10)));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(255 - ((255 * i) / 10), 0, 0));
    }

    // Browns
    for (int i = 0; i < 15; i++) {
      colors.addElement(new Color(32 + ((223 * i) / 15), 32 + ((223 * i) / 15),
          0));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(255, 255, (255 * i) / 10));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(192 - ((192 * i) / 10),
          223 - ((223 * i) / 10), 192 - ((192 * i) / 10)));
    }

    // Others
    for (int i = 0; i < 15; i++) {
      colors.addElement(new Color(223 - ((223 * i) / 15),
          223 - ((223 * i) / 15), 64));
    }
    for (int i = 0; i < 15; i++) {
      colors.addElement(new Color(128 - ((128 * i) / 15),
          223 - ((223 * i) / 15), 223 - ((223 * i) / 15)));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(64 + ((192 * i) / 10), (64 * i) / 10,
          64 + ((192 * i) / 10)));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color((255 * i) / 10, (128 * i) / 10, 0));
    }
    for (int i = 0; i < 10; i++) {
      colors.addElement(new Color(255, 128 + (128 * i) / 10, (255 * i) / 10));
    }
    
    //the custom ramp :)
    custom_ramp_index = colors.size();
    for (int i = 0; i < 15; i++) {
      int r = max(1, min(255, current_color[0].getRed() - 140 + 20*i));
      int g = max(1, min(255, current_color[0].getGreen() - 140 + 20*i));
      int b = max(1, min(255, current_color[0].getBlue() - 140 + 20*i));
      
            out.println(r+" "+g+" "+b);
     
      colors.addElement(new Color(r + 140 - 20*i, g + 140 - 20*i, b + 140 - 20*i));
    }

  }
  
  public void UpdateCustomRamp() {
    for (int i = 0; i < 15; i++) {
      int r = max(1, min(255, current_color[0].getRed() - 140 + 20*i));
      int g = max(1, min(255, current_color[0].getGreen() - 140 + 20*i));
      int b = max(1, min(255, current_color[0].getBlue() - 140 + 20*i));
      
            out.println(r+" "+g+" "+b);
      
      colors.setElementAt(new Color(r, g, b), custom_ramp_index+i);
      this.repaint();
    }
  }

  int dot_size = 20;
  
  public void paintComponent(Graphics g) {

    this.removeMouseListener(this);

    super.paintComponent(g);

    for (int i = 0; i < colors.size(); i++) {
      g.setColor((Color) colors.get(i));
      g.fillRect((i % 20) * dot_size, (i / 20) * dot_size, dot_size, dot_size);
    }

    g.setColor(current_color[0]);
    g.fillRect(130, 200, dot_size, dot_size);

    g.setColor(current_color[1]);
    g.fillRect(130+dot_size+5, 200, dot_size, dot_size);

    this.addMouseListener(this);
  }

  public void mousePressed(MouseEvent e) {
    int index = (e.getX() / dot_size) + (e.getY() / dot_size) * 20;

    if (index < colors.size()) {
      // changes tile value whenever clicked.
      if (e.getButton() == BUTTON1) {
        current_color[0] = (Color) colors.get(index);
        if (index == 0) {
          current_color[0] = new Color(255, 0, 255, 0);
        } else {
          UpdateCustomRamp();
        }
      } else if (e.getButton() == BUTTON3) {
        current_color[1] = (Color) colors.get(index);
        if (index == 0) {
          current_color[1] = new Color(255, 0, 255, 0);
        }
      }
      this.repaint();
    }
  }

  public void mouseReleased(MouseEvent e) {
  }

  public void mouseEntered(MouseEvent e) {
  }

  public void mouseExited(MouseEvent e) {
  }

  public void mouseClicked(MouseEvent e) {
  }

  public void mouseDragged(MouseEvent e) {
  }

}
