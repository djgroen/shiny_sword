package interface_elements;

import java.awt.Container;
import java.awt.event.ActionListener;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JLabel;

public class Widgets {
  public static void CreateButton(ActionListener i, Container c, Vector<JButton> buttons, String text, String command, int x, int y, int w,
      int h) {
    JButton b = new JButton(text);
    b.setActionCommand(command);
    buttons.add(b);
    c.add(b);
    b.setBounds(x, y, w, h);
    b.addActionListener(i);
  }
  
  public static void CreateLabel(Container c, Vector<JLabel> labels, String text, int x, int y) {
    JLabel l = new JLabel(text);
    labels.add(l);    
    //l.setLocation(x,y);
    l.setBounds(x, y, text.length()*10, 20);
    c.add(l);
  }
}
