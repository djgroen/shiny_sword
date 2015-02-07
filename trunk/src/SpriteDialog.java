import interface_elements.Widgets;

import java.awt.Color;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.util.Vector;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerListModel;

import palette.Palette;

/*
 SpriteDialog.java
 (c)1999-2003 SSC Development Team
 Functions: 
 -Managing the Tile Editor GUI.
 Allowed Dependencies: Buffer.java, Tileset.java
 */

public class SpriteDialog extends JDialog implements ActionListener,
    WindowListener, ChangeListener {
  JButton next, previous, fill, tclear, tdith5, tdith20, tgrid, tbricks,
      tnoise5, tnoise20, tcopy, tpaste, trotate, tmirror;
  JLabel current, tgwlabel, tghlabel;
  JSpinner tgheight, tgwidth;
  SpriteViewPanel tile;
  Container c = this.getContentPane();
  Palette chooser;
  JDialog dialogparent = this;

  private Vector<JButton> buttons = new Vector<JButton>();

  javax.swing.Timer timer; // this is for the preview animation :)
  private int anim_delay = Buffer.AnimDelay; // Animation delay per frame.
  // TWEAKABLE
  private int anim_iterator = 0;

  public synchronized void startAnimation() {
    timer.start();
  }

  public synchronized void stopAnimation() {
    timer.stop();
  }

  public void CreateButton(String text, String command, int x, int y, int w,
      int h) {
    Widgets.CreateButton(this, c, buttons, text, command, x, y, w, h);
  }

  int tps = 672; // tilepanelsize
  
  public SpriteDialog(Frame owner, String title) {
    super(owner, title);
    this.setSize(1376, 768);
    c.setLayout(null);
    chooser = new Palette();

    tile = new SpriteViewPanel(tps, this, chooser);
    timer = new javax.swing.Timer(Buffer.TimerDelay, this);

    // interface elements
    CreateButton("next", "next", tps + 115, 5, 60, 20);
    CreateButton("prev", "prev", tps + 55, 5, 60, 20);

    int chooser_y = 85;
    int chooser_h = 220;
    int byo = 5 + chooser_y + chooser_h; // button y offset.
    CreateButton("load sprite", "Load Sprite", tps + 15, byo + 10, 170, 20);
    CreateButton("save sprite", "Save Sprite", tps + 15, byo + 35, 170, 20);
    CreateButton("additive load", "Additive Load Sprite", tps + 15, byo + 60,
        170, 20);
    CreateButton("Color Replace", "TTColorRepl", tps + 15, byo + 85,
        170, 20);
    CreateButton("Color Repl All", "TTColorReplAll", tps + 15, byo + 110,
        170, 20);
    
    CreateButton("Up", "TTUp", tps + 55, byo + 240,
        80, 20);
    CreateButton("Left", "TTLeft", tps + 15, byo + 260,
        80, 20);
    CreateButton("Right", "TTRight", tps + 95, byo + 260,
        80, 20);
    CreateButton("Down", "TTDown", tps + 55, byo + 280,
        80, 20);
    
    CreateButton("Blur Frame", "TTBlur", tps + 245, byo + 10, 170, 20);
    CreateButton("Blur All", "TTBlurAll", tps + 245, byo + 35, 170, 20);
    CreateButton("Hue Frame", "TTHue", tps + 245, byo + 60, 170, 20);
    CreateButton("Hue All", "TTHueAll", tps + 245, byo + 85, 170, 20);
    CreateButton("Widen", "TTWiden", tps + 245, byo + 110, 170, 20);
    CreateButton("Narrow", "TTNarrow", tps + 245, byo + 135, 170, 20);
    

    fill = new JButton("Paint");
    fill.setActionCommand("P");
    current = new JLabel("Frame #" + Buffer.getCurTile(0));

    tclear = new JButton("Clear");
    tdith5 = new JButton("Dither 5%");
    tdith20 = new JButton("Dither 20%");
    tnoise5 = new JButton("Noise 5");
    tnoise20 = new JButton("Noise 20");
    tgrid = new JButton("Grid");
    tbricks = new JButton("Brick");
    tcopy = new JButton("Copy");
    tpaste = new JButton("Paste");
    trotate = new JButton("Rotate");
    tmirror = new JButton("Mirror");
    tgwidth = new JSpinner(new SpinnerListModel(TileViewPanel.gridlist));
    tgheight = new JSpinner(new SpinnerListModel(TileViewPanel.gridlist));
    tgwidth.setValue(TileViewPanel.gwidth);
    tgheight.setValue(TileViewPanel.gheight);
    tgwidth.addChangeListener(this);
    tgheight.addChangeListener(this);

    tgwlabel = new JLabel("Width:");
    tghlabel = new JLabel("Height:");

    tclear.setActionCommand("TTClear");
    tdith5.setActionCommand("TTDith5");
    tdith20.setActionCommand("TTDith20");
    tnoise5.setActionCommand("TTNoise5");
    tnoise20.setActionCommand("TTNoise20");
    tgrid.setActionCommand("TTGrid");
    tbricks.setActionCommand("TTBricks");
    tcopy.setActionCommand("TTCopy");
    tpaste.setActionCommand("TTPaste");
    trotate.setActionCommand("TTRotate");
    tmirror.setActionCommand("TTMirror");

    // imptiles = new JTextField(35);

    // interface positioning

    c.add(current);
    c.add(tile);
    c.add(chooser);
    c.add(fill);
    c.add(tclear);
    c.add(tdith5);
    c.add(tdith20);
    c.add(tnoise5);
    c.add(tnoise20);
    c.add(tgrid);
    c.add(tbricks);
    c.add(tcopy);
    c.add(tpaste);
    c.add(trotate);
    c.add(tmirror);
    c.add(tgwidth);
    c.add(tgheight);
    c.add(tgwlabel);
    c.add(tghlabel);

    tile.setBounds(5, 5, tps, tps);

    chooser.setBounds(tps + 15, chooser_y, 400, chooser_h);
    current.setBounds(tps + 105, 30, 100, 20);

    fill.setBounds(5, tps + 10, 80, 20);
    tbricks.setBounds(365, tps + 35, 80, 20);
    tclear.setBounds(85, tps + 10, 80, 20);

    tdith5.setBounds(165, tps + 10, 100, 20);
    tdith20.setBounds(265, tps + 10, 100, 20);
    tgrid.setBounds(365, tps + 10, 80, 20);
    tgwlabel.setBounds(120, tps + 35, 45, 20);
    tgwidth.setBounds(165, tps + 35, 50, 20);
    tghlabel.setBounds(220, tps + 35, 45, 20);
    tgheight.setBounds(265, tps + 35, 50, 20);

    tcopy.setBounds(tps+5, tps + 10, 80, 20);
    tpaste.setBounds(tps+85, tps + 10, 80, 20);
    trotate.setBounds(tps+365, tps + 10, 80, 20);
    tmirror.setBounds(tps+445, tps + 10, 80, 20);
    tnoise5.setBounds(tps+165, tps + 10, 100, 20);
    tnoise20.setBounds(tps+265, tps + 10, 100, 20);
    
    // Add Listeners
    this.addWindowListener(this);
    // imp.addActionListener(this);
    fill.addActionListener(this);
    tclear.addActionListener(this);
    tdith5.addActionListener(this);
    tdith20.addActionListener(this);
    tnoise5.addActionListener(this);
    tnoise20.addActionListener(this);
    tgrid.addActionListener(this);
    tbricks.addActionListener(this);
    tcopy.addActionListener(this);
    tpaste.addActionListener(this);
    trotate.addActionListener(this);
    tmirror.addActionListener(this);

    this.setVisible(true);
    this.requestFocus();
    startAnimation();
  }

  public void repaintPalette() {
    chooser.repaint();
  }

  private void updateFrame() {
    /* Load new information */
    current.setText("Frame #" + tile.frame_number);

    tile.repaint();
  }

  int anim_frame = 0; // this toggles between 0 and 1 as part of the preview
                      // animation.
  float hue_frame = 0.0f;
  int preview_x = tps+200;
  int preview_y = 400;

  public void actionPerformed(ActionEvent e) {
    anim_iterator++;
    if (anim_iterator >= anim_delay) {
      anim_iterator = 0;
      Graphics g = this.getGraphics();
      anim_frame = 1 - anim_frame;
      if(anim_frame == 0) {
        hue_frame = hue_frame + 0.2f % 1.0f;
      }
      g.setColor(Color.getHSBColor(hue_frame, 0.7f, 0.5f));
      g.fillRect(preview_x, preview_y, 48, 48);
      g.drawImage(tile.SpriteImage[tile.frame_number - (tile.frame_number % 2)
          + anim_frame], preview_x, preview_y, 48, 48, null);
    }

    String se = e.getActionCommand();
    if (se != null) {
      if (se.startsWith("TT")) {
        if (se.endsWith("Clear")) {
          tile.Clear();
        } else if (se.endsWith("Blur")) {
          tile.Blur(1);
        } else if (se.endsWith("BlurAll")) {
          tile.BlurAll(1);
        } else if (se.endsWith("Hue")) {
          tile.Hue(0.05f);
        } else if (se.endsWith("HueAll")) {
          tile.HueAll(0.05f);
        } else if (se.endsWith("Dith5")) {
          tile.Dither(0.05);
        } else if (se.endsWith("Dith20")) {
          tile.Dither(0.2);
        } else if (se.endsWith("Grid")) {
          tile.Grid();
        } else if (se.endsWith("Noise5")) {
          tile.Noise(5);
        } else if (se.endsWith("Noise20")) {
          tile.Noise(20);
        } else if (se.endsWith("Copy")) {
          tile.Copy();
        } else if (se.endsWith("Paste")) {
          tile.Paste();
        } else if (se.endsWith("Rotate")) {
          tile.Rotate();
        } else if (se.endsWith("Mirror")) {
          tile.Mirror();
        } else if (se.endsWith("Right")) {
          tile.Move(1,0);
        } else if (se.endsWith("Left")) {
          tile.Move(-1,0);
        } else if (se.endsWith("Up")) {
          tile.Move(0,-1);
        } else if (se.endsWith("Down")) {
          tile.Move(0,1);
        } else if (se.endsWith("ColorRepl")) {
          tile.ColorReplace(chooser.current_color[0],chooser.current_color[1]);
        } else if (se.endsWith("ColorReplAll")) {
          tile.ColorReplaceAll(chooser.current_color[0],chooser.current_color[1]);
        } else if (se.endsWith("Widen")) {
          tile.Widen(1);
        } else if (se.endsWith("Narrow")) {
          tile.Widen(-1);
        }
        tile.repaint();
      }

      if ("Load Sprite".equals(e.getActionCommand())) {
        tile.SpriteImage = FileIO.ImportSpriteImage(this.dialogparent);
        tile.repaint();
      }
      if ("Additive Load Sprite".equals(e.getActionCommand())) {
        BufferedImage[] other = FileIO.ImportSpriteImage(this.dialogparent);
        System.out.println(other.length);
        tile.SpriteImage = Lib_Image.AddSprites(tile.SpriteImage, other);
        tile.repaint();
      }

      if ("P".equals(e.getActionCommand())) {
        tile.pf = (tile.pf + 1) % 4;
        switch (tile.pf) {
        case 0:
          fill.setText("Paint");
          break;
        case 1:
          fill.setText("Fill");
          break;
        case 2:
          fill.setText("XFill");
          break;
        case 3:
          fill.setText("YFill");
          break;
        }
      }

      if ("Save Sprite".equals(e.getActionCommand())) {
        FileIO.SaveSpriteImage(tile.SpriteImage, (JFrame) this.getParent());
      }
      if ("prev".equals(e.getActionCommand())) {
        if (tile.frame_number > 0) {
          tile.frame_number--;
        } else {
          tile.frame_number = tile.SpriteImage.length - 1;
        }
        updateFrame();
      }
      if ("next".equals(e.getActionCommand())) {
        tile.frame_number++;
        if (tile.frame_number == tile.SpriteImage.length) {
          tile.frame_number = 0;
        }
        updateFrame();
      }
    }
  }

  public void windowClosing(WindowEvent e) {

    this.dispose();
  }

  public void stateChanged(ChangeEvent e) {
    TileViewPanel.gwidth = (String) tgwidth.getValue();
    TileViewPanel.gheight = (String) tgheight.getValue();
  }

  public void windowClosed(WindowEvent e) {
  }

  public void windowOpened(WindowEvent e) {
  }

  public void windowIconified(WindowEvent e) {
  }

  public void windowDeiconified(WindowEvent e) {
  }

  public void windowActivated(WindowEvent e) {
  }

  public void windowDeactivated(WindowEvent e) {
  }

  /* Start animation routine on focus */
  public void windowGainedFocus(WindowEvent e) {
  }

  /* Halt animation routine on unfocus */
  public void windowLostFocus(WindowEvent e) {
  }

}
