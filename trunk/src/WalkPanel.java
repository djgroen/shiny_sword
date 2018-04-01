import java.awt.*;

import javax.swing.*;

import java.io.*;
import java.util.*;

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
    Buffer.Player().s.x = x;
    Buffer.Player().s.y = y;
    // System.out.println("Set PlayerN location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
    CameraManager.UpdatePlayerCamera();
  }

  public void Update(int x, int y) {
    // System.out.println("Set PlayerO location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
    // Minor detail: Don't forget to move the entity itself ;).
    Buffer.Player().s.x = x;
    Buffer.Player().s.y = y;
    // System.out.println("Set PlayerP location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);
  }

  public void paintComponent(Graphics g) {

    super.paintComponent(g);

    g.setFont(Buffer.normaltxt);

    if (Buffer.ScaleRatio != 1.0) {
      ((Graphics2D) g).scale(Buffer.ScaleRatio, Buffer.ScaleRatio);
    }
    Lib_Image.renderMap(cur_map, g, this, CameraManager.getCX(), CameraManager.getCY(),
        Buffer.screenx, Buffer.screeny, 0, 1);
    Lib_Image.renderMap(cur_map, g, this, CameraManager.getCX(), CameraManager.getCY(),
        Buffer.screenx, Buffer.screeny, 1, 1);

    Lib_Image.renderSprites(g, this, CameraManager.getCX(), CameraManager.getCY(),
        Buffer.screenx, Buffer.screeny);

    Lib_Image.renderMap(cur_map, g, this, CameraManager.getCX(), CameraManager.getCY(),
        Buffer.screenx, Buffer.screeny, 2, 1);

    /* Layer 4 :) */
    if (Buffer.roofs) {
      Lib_Image.renderMap(cur_map, g, this, CameraManager.getCX(), CameraManager.getCY(),
          Buffer.screenx, Buffer.screeny, 6, 1);
    }

    Lib_Image.renderMap(cur_map, g, this, CameraManager.getCX(), CameraManager.getCY(),
        Buffer.screenx, Buffer.screeny, 7, 1);

    /* Visible Obstruction Layer (for debug purposes) */
    // Lib_Image.renderMap(cur_map,g,this,interface_elements.CameraManager.getCX(),interface_elements.CameraManager.getCY(),Buffer.screenx,Buffer.screeny,3,1);

    // else {
    // Lib_Image.statsPage(g);
    // }

    interface_elements.Notification.Draw(g, Buffer.screenx, Buffer.screeny);

    if (WalkFrame.Mode() == 1) {
      String[] temp = WalkFrame.TempResp().split(",");

      if (WalkFrame.Shopping() == 1 || temp[0].equals("shop") == true) {
        // this.cur_map = cur_map;
        System.out.println(WalkFrame.TempResp());
        ShopPanel.showshop(g, Buffer.curMapName, "weapons"); // current map parsed
                                                          // with it to
        // get the shop.
      } else if (temp[0].equals("priest") == true) {
        Priest.showpriest(g);
      }
      /*
       * else if(WalkFrame.Prompting() == 1) { TextPanel.showPrompt(g); }
       */
      else if (WalkFrame.ContextMenu() == 1) {
        ContextMenu.Display(g);
      } else if (!WalkFrame.BigText()) {
        TextPanel.textBox(g, WalkFrame.TempResp());
        if (Interactions.getMode().equals("prompt")) {
          TextPanel.showPromptChoices(g);
        }
      } else {
        TextPanel.bigTextBox(g, WalkFrame.TempResp());
      }
    }
  }
}
