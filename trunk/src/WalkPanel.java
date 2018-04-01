import static interface_elements.Notification.Draw;
import java.awt.*;
import static java.lang.System.out;
import javax.swing.*;

/*
 WalkPanel.java
 (c)1999-2005 SSC Development Team
 Functions: 
 -Rendering the map and associated functions.
 Allowed Dependencies: Shiny_Sword.java
 */

public class WalkPanel extends JPanel {
  private WalkMap cur_map;

  public WalkPanel(WalkMap cur_map, int x, int y) {

    // X and Y are left in so that a initial camerapoint can be picked!
    this.cur_map = cur_map;

    this.setBackground(new Color((float) 0.0, (float) 0.0, (float) 0.0));

    // System.out.println("Set PlayerM location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
    // Don't forget to set the entity itself ;).
        Player().s.x = x;
        Player().s.y = y;
    // System.out.println("Set PlayerN location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
        UpdatePlayerCamera();
  }

  public void Update(int x, int y) {
    // System.out.println("Set PlayerO location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
    // Minor detail: Don't forget to move the entity itself ;).
        Player().s.x = x;
        Player().s.y = y;
    // System.out.println("Set PlayerP location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
  }

  public void paintComponent(Graphics g) {

    super.paintComponent(g);

    g.setFont(normaltxt);

    if (ScaleRatio != 1.0) {
      ((Graphics2D) g).scale(ScaleRatio, ScaleRatio);
    }
        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 0, 1);
        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 1, 1);

        renderSprites(g, this, getCX(), getCY(), screenx, screeny);

        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 2, 1);

    /* Layer 4 :) */
    if (roofs) {
            renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 6, 1);
    }

        renderMap(cur_map, g, this, getCX(), getCY(), screenx, screeny, 7, 1);

    /* Visible Obstruction Layer (for debug purposes) */
    // Lib_Image.renderMap(cur_map,g,this,interface_elements.CameraManager.getCX(),interface_elements.CameraManager.getCY(),Buffer.screenx,Buffer.screeny,3,1);

    // else {
    // Lib_Image.statsPage(g);
    // }

        Draw(g, screenx, screeny);

    if (Mode() == 1) {
      String[] temp = TempResp().split(",");

      if (  Shopping() == 1 || temp[0].equals("shop") == true) {
        // this.cur_map = cur_map;
                out.println(TempResp());
                showshop(g, curMapName, "weapons"); // current map parsed
                                                          // with it to
        // get the shop.
      } else if (temp[0].equals("priest") == true) {
                showpriest(g);
      }
      /*
       * else if(WalkFrame.Prompting() == 1) { TextPanel.showPrompt(g); }
       */
      else if (ContextMenu() == 1) {
                Display(g);
      } else if (!BigText()) {
                textBox(g, TempResp());
        if (    getMode().equals("prompt")) {
                    showPromptChoices(g);
        }
      } else {
                bigTextBox(g, TempResp());
      }
    }
  }
}
