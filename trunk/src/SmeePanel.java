import java.awt.*;
import java.awt.event.MouseEvent;

import javax.swing.*;

import java.io.*;
import java.util.*;

/*
 SmeePanel.java
 (c)1999-2002 SSC Development Team
 Functions: 
 -Rendering the map.
 Allowed Dependencies: Shiny_Sword.java
 */

public class SmeePanel extends JPanel {
  private int x, y, w, h;
  private WalkMap cur_map;

  public SmeePanel(WalkMap cur_map, int x, int y, int w, int h) {
    this.cur_map = cur_map;
    this.x = x;
    this.y = y;
    this.w = w;
    this.h = h;
    this.setBackground(new Color((float) 0.0, (float) 0.0, (float) 0.0));
    ToolTipManager.sharedInstance().registerComponent(this);
  }

  public void Update(int x, int y) {
    this.cur_map = Buffer.getCurMap();
    this.x = x;
    this.y = y;
  }

  public void paintComponent(Graphics g) {

    super.paintComponent(g);

    Lib_Image.renderMap(cur_map, g, this, this.x, this.y, this.w, this.h, 0, 0); 
    Lib_Image.renderMap(cur_map, g, this, this.x, this.y, this.w, this.h, 1, 0); 
    Lib_Image.renderSprites(g, this, this.x, this.y, this.w, this.h);
    Lib_Image.renderMap(cur_map, g, this, this.x, this.y, this.w, this.h, 2, 0); 
    Lib_Image.renderMap(cur_map, g, this, this.x, this.y, this.w, this.h, 3, 0); 
    Lib_Image.renderMap(cur_map, g, this, this.x, this.y, this.w, this.h, 4, 0);
    Lib_Image.renderMap(cur_map, g, this, this.x, this.y, this.w, this.h, 60, 0);
  }

  /* In zone mode, describes the zone under the mouse using the scriptfile. */
  @Override
  public String getToolTipText(MouseEvent e) {
    if (Buffer.getCurLayer() != 4) {
      return null;
    }
    int zone = Buffer.getCurMap().getValue(
        (e.getX() + this.x) / Buffer.tilesize,
        (e.getY() + this.y) / Buffer.tilesize, 4);
    return zone > 0 ? describeZone(zone, Buffer.cur_script) : null;
  }

  static String describeZone(int zone, Properties script) {
    String prefix = "zone." + zone + ".";
    String type = null;
    Map<String, String> fields = new TreeMap<String, String>();
    if (script != null) {
      for (String key : script.stringPropertyNames()) {
        if (key.startsWith(prefix)) {
          fields.put(key.substring(prefix.length()), script.getProperty(key));
        } else if (key.equals("gen.zone." + zone)) {
          fields.put("generator", script.getProperty(key));
        }
      }
      type = fields.remove("type");
      /* Lever settings are shared by all levers on a map. */
      if ("lever".equals(type)) {
        for (String key : new String[] { "lever.on", "lever.off", "lever.covertile" }) {
          if (script.getProperty(key) != null) {
            fields.put(key, script.getProperty(key));
          }
        }
      }
    }

    StringBuilder html = new StringBuilder("<html><b>Zone " + zone + ": "
        + (type == null ? "no type in scriptfile" : escape(type)) + "</b>");
    for (Map.Entry<String, String> field : fields.entrySet()) {
      String value = field.getValue();
      if (value.length() > 80) {
        value = value.substring(0, 77) + "...";
      }
      html.append("<br>").append(escape(field.getKey())).append(": ")
          .append(escape(value));
    }
    return html.append("</html>").toString();
  }

  private static String escape(String s) {
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

}
