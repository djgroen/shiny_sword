

import interface_elements.Widgets;
import io.TileGroup;

import java.awt.Container;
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
import javax.swing.JPanel;
import javax.swing.SpinnerNumberModel;

import dialogs.TileGroupPreviewPanel;

/*
 TileDialog.java
 (c)1999-2003 SSC Development Team
 Functions: 
 -Managing the Tile Editor GUI.
 Allowed Dependencies: Buffer.java, Tileset.java
 */

public class TileGroupDialog extends JDialog implements ActionListener,
    WindowListener, ChangeListener {
  JSpinner tgheight, tgwidth;
  
  Container c = this.getContentPane();
  JDialog dialogparent;
  private Vector<JButton> buttons = new Vector<JButton>();
  private Vector<JLabel> labels = new Vector<JLabel>();
  TileGroupPreviewPanel preview;
  JFrame parent;

  //placeholder variables for the TileGroup to be created.
  int tgx = 0;
  int tgy = 0;
  int[][][] tiles;
  int[][][] tilegroup_tiles;
  TileGroup t;
  
  public void CreateButton(String text, String command, int x, int y, int w,
      int h) {
    Widgets.CreateButton(this, c, buttons, text, command, x, y, w, h);
  }
  
  public void CreateLabel(String text, int x, int y) {
    Widgets.CreateLabel(c, labels, text, x, y);
  }
  
  public TileGroupDialog(JFrame owner, int x, int y, int[][][] tiles) {
    super(owner, "Create and Save Tile Group");
    this.setSize(320, 320);

    this.tgx = x;
    this.tgy = y;
    this.tiles = tiles;
    this.parent = owner;
    
    CreateButton("Save TileGroup", "TGSave", 10, 200, 140, 20);

    tgwidth = new JSpinner(new SpinnerNumberModel(2, 1, 32, 1));
    tgheight = new JSpinner(new SpinnerNumberModel(2, 1, 32, 1));
    tgwidth.addChangeListener(this);
    tgheight.addChangeListener(this);
    
    CreateLabel("Width:", 10, 10);
    CreateLabel("Height:", 10, 30);
    CreateLabel("X start: "+x, 100, 50);
    CreateLabel("Y start: "+x, 100, 70);

    tgwidth.setBounds(100, 10, 45, 20);
    tgheight.setBounds(100, 30, 45, 20);

    int bt2 = Buffer.tilesize*2;

    
    int h = 2;
    int w = 2;
    
    int[][][] tilegroup_tiles = new int[w][h][tiles[0][0].length];
    for (int i=0; i<w; i++) {
      for (int j=0; j<h; j++) {
        for (int k=0; k<tiles[0][0].length; k++) {
          tilegroup_tiles[i][j][k] = tiles[this.tgx+i][this.tgy+j][k];
        }
      }
    }
   
    BufferedImage preview_image = Lib_Image.renderTileGroup(Buffer.getCurMap(), tilegroup_tiles, w, h, tiles[0][0].length);
    if(preview_image == null) {
      System.out.println("ERROR: Empty preview image returned!");
    }
    preview = new TileGroupPreviewPanel(preview_image, bt2, this);
    
    preview.setBounds(10, 100, bt2, bt2);
    
    // interface positioning
    c.setLayout(null);
    c.add(tgwidth);
    c.add(tgheight);
    c.add(preview);
    
    this.addWindowListener(this);
    
    ChangeListener listener = new ChangeListener() {
      public void stateChanged(ChangeEvent e) {
        updateTileGroupTiles();
      }
    };

    tgwidth.addChangeListener(listener);
    tgheight.addChangeListener(listener);

    
    this.setVisible(true);
    this.requestFocus();
  }
  
  public void updateTileGroupTiles() {
    int h = (Integer) tgheight.getValue();
    int w = (Integer) tgwidth.getValue();
    
    tilegroup_tiles = new int[w][h][tiles[0][0].length];
    for (int i=0; i<w; i++) {
      for (int j=0; j<h; j++) {
        for (int k=0; k<tiles[0][0].length; k++) {
          tilegroup_tiles[i][j][k] = tiles[this.tgx+i][this.tgy+j][k];
        }
      }
    }
    this.t = new TileGroup(tilegroup_tiles, w, h, tiles[0][0].length);
    
    preview.updateImage(Lib_Image.renderTileGroup(Buffer.getCurMap(), tilegroup_tiles, w, h, tiles[0][0].length));
    preview.repaint();
  }
  
  public void actionPerformed(ActionEvent e) {
    String se = e.getActionCommand();   
    updateTileGroupTiles();
    
    if (se.startsWith("TG")) {
      if (se.endsWith("Save")) {
        FileIO.SaveTileGroup(this.t, parent);
      }
    }
  }

  public void windowClosing(WindowEvent e) {
    this.dispose();
  }

  public void stateChanged(ChangeEvent e) {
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