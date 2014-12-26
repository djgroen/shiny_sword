package dialogs;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.swing.JDialog;
import javax.swing.JPanel;

public class TileGroupPreviewPanel extends JPanel{
  
  JDialog parent;
  int panelsize;
  Graphics g;
  BufferedImage preview_image;
  
  public TileGroupPreviewPanel(BufferedImage preview_image, int psize, JDialog par) {
    panelsize = psize;
    parent = par;
    this.preview_image = preview_image;
  }
  
  public void updateImage(BufferedImage p) {
    preview_image = p;
  }
  
  public void paintComponent(Graphics g) {
    this.g = g;

    super.paintComponent(g);

    g.drawImage(preview_image, 0, 0, panelsize, panelsize, null);
  }
}
