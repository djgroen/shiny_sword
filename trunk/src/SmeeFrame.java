import graphics.ConvertImage;
import graphics.LoadImage;
import io.TileGroup;

import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;
import java.awt.image.BufferedImage;
import java.util.Vector;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;

/*
 SmeeFrame.java
 (c)1999-2002 SSC Development Team
 Functions: 
 -Managing the Map Editor GUI and input as a whole.
 Allowed Dependencies: SmeePanel.java
 */

public class SmeeFrame extends JFrame implements ActionListener, KeyListener,
    MouseListener, MouseMotionListener, MouseWheelListener, WindowFocusListener {
  Container c = getContentPane();

  Timer timer;
  private JTextField prompt;
  private Image save, load, tile, resize, newmap, uparrow, downarrow, to_png,
      ts_save, ts_load, tog_roof, sprite;
  private Image button1, button2, button3, button4, button5, button6;
  private Image b1A, b2A, b3A, b1B, b2B, b3B, b4A, b4B, b5A, b5B, b6A, b6B;
  private String mouseover = "";
  private JFrame jframeparent = this;

  SmeePanel screen;
  int twidth = 1366;
  int theight = 600;

  int scrwidth = twidth * 3 / 5;
  int scrheight = theight - 100;

  int tsx = scrwidth + 30;
  int tsy = 46;
  int tswidth = ((twidth - tsx - 10) / (Buffer.tilesize + 1))
      * (Buffer.tilesize + 1);
  int tsheight = scrheight - 10;

  int scrx = 20;
  int scry = 19;

  int map_mtx = 0;
  int map_mty = 0;
  boolean show_tilegroups = false; // false = show tiles, true = show groups

  // ButtonPanel buttons;

  public SmeeFrame(WalkMap cur_map) {
    Tile_Groups = TileGroup.ReadTileGroupsFromDirectory();

    this.setVisible(false);

    /*
     * IMAGE PRELOAD
     */
    save = LoadImage.getImage("interface/Buttons/save_map_A.gif");
    load = LoadImage.getImage("interface/Buttons/open_map_A.gif");
    tile = LoadImage.getImage("interface/Buttons/tile_edit_A.gif");
    resize = LoadImage.getImage("interface/Buttons/map_size_A.gif");
    to_png = LoadImage.getImage("interface/Buttons/map_to_png_A.gif");
    ts_save = LoadImage.getImage("interface/Buttons/save_tileset_A.gif");
    ts_load = LoadImage.getImage("interface/Buttons/load_tileset_A.gif");
    tog_roof = LoadImage.getImage("interface/Buttons/toggle_roof_A.gif");
    sprite = LoadImage.getImage("interface/Buttons/sprite_edit_A.gif");

    newmap = LoadImage.getImage("interface/Buttons/new_map_A.gif");
    uparrow = LoadImage.getImage("interface/Scrollbar/up_A.gif");
    downarrow = LoadImage.getImage("interface/Scrollbar/down_A.gif");
    b1A = LoadImage.getImage("interface/Layers/1A.gif");
    b1B = LoadImage.getImage("interface/Layers/1B.gif");
    b2A = LoadImage.getImage("interface/Layers/2A.gif");
    b2B = LoadImage.getImage("interface/Layers/2B.gif");
    b3A = LoadImage.getImage("interface/Layers/3A.gif");
    b3B = LoadImage.getImage("interface/Layers/3B.gif");
    b4A = LoadImage.getImage("interface/Layers/4A.gif");
    b4B = LoadImage.getImage("interface/Layers/4B.gif");
    b5A = LoadImage.getImage("interface/Layers/5A.gif");
    b5B = LoadImage.getImage("interface/Layers/5B.gif");
    b6A = LoadImage.getImage("interface/Layers/6A.gif");
    b6B = LoadImage.getImage("interface/Layers/6B.gif");
    button1 = b1B;
    button2 = b2A;
    button3 = b3A;
    button4 = b4A;
    button5 = b5A;
    button6 = b6A;

    /*
     * Waiting for actual loading
     */

    /* Set the map */
    this.cur_map = cur_map;

    // buttons = new ButtonPanel(this);
    Buffer.setCurMap(cur_map);
    Buffer.setCurLayer(0);
    screen = new SmeePanel(cur_map, 0, 0, (int) scrwidth, scrheight);

    timer = new Timer(25, this);
    // timer.setInitialDelay(3000);

    prompt = new JTextField("");

    screen.setBounds(scrx, scry, (int) scrwidth, scrheight);
    prompt.setBounds(5, 385, 0, 0);

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

    this.setVisible(true);

    prompt.addKeyListener(this);
    // buttons.addMouseListener(buttons);
    // buttons.addMouseMotionListener(this);
    screen.addMouseListener(this);
    screen.addMouseMotionListener(this);
    this.addWindowFocusListener(this);
    this.addMouseListener(this);
    this.addMouseMotionListener(this);
    this.addMouseWheelListener(this);

    startAnimation();

    this.setTitle("Simple Map Editing Environment (SMEE) v4");
    this.setSize(twidth, theight);
    this.setResizable(false);
    this.setVisible(true);
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    this.paint(this.getGraphics());
  }

  public synchronized void startAnimation() {
    timer.start();
  }

  public synchronized void stopAnimation() {
    timer.stop();
  }

  int x = 0; // map x offset
  int y = 0; // map y offset
  int anim_delay = 10; // Animation delay per frame
  int anim_iterator = 0;

  /*
   * DRAWING ROUTINE
   */

  WalkMap cur_map;
  int start;

  public void paintCurTiles(Graphics f) {
    if (Buffer.getCurLayer() < 3 || Buffer.getCurLayer() == 6) {
      if (!show_tilegroups) {

        f.drawImage(cur_map.getTileset().getTileContents(Buffer.getCurTile(0)),
            scrx + scrwidth + 10, scry + scrheight + 24, scrx + scrwidth + 57,
            scry + scrheight + 71, 0, 0, 47, 47, new Color(0), this);
        f.drawImage(cur_map.getTileset().getTileContents(Buffer.getCurTile(1)),
            scrx + scrwidth + 60, scry + scrheight + 24, scrx + scrwidth + 107,
            scry + scrheight + 71, 0, 0, 47, 47, new Color(0), this);

      } else { // draw current tile groups

        int[][][] t = Tile_Groups.get(Buffer.getCurTile(0)).tiles();
        int[][][] u = Tile_Groups.get(Buffer.getCurTile(1)).tiles();

        int i = Buffer.getCurTile(0);
        int j = Buffer.getCurTile(1);

        BufferedImage y = Lib_Image.renderTileGroup(Buffer.getCurMap(), t,
            Tile_Groups.get(i).w(), Tile_Groups.get(i).h(), Tile_Groups.get(i)
                .layers());
        y = ConvertImage.scaleImage(y, Tile_Groups.get(i).w(), Tile_Groups.get(i)
            .h(), 48, 48);
        f.drawImage(y, scrx + scrwidth + 10, scry + scrheight + 24, scrx
            + scrwidth + 57, scry + scrheight + 71, 0, 0, 47, 47, new Color(0),
            this);

        BufferedImage z = Lib_Image.renderTileGroup(Buffer.getCurMap(), u,
            Tile_Groups.get(j).w(), Tile_Groups.get(j).h(), Tile_Groups.get(j)
                .layers());
        z = ConvertImage.scaleImage(z, Tile_Groups.get(j).w(), Tile_Groups.get(j)
            .h(), 48, 48);
        f.drawImage(z, scrx + scrwidth + 60, scry + scrheight + 24, scrx
            + scrwidth + 107, scry + scrheight + 71, 0, 0, 47, 47,
            new Color(0), this);

      }
    } else {
      f.setColor(new Color(192, 192, 192));
      f.fillRect(scrx + scrwidth + 10, scry + scrheight + 24, 48, 48);
      f.fillRect(scrx + scrwidth + 60, scry + scrheight + 24, 48, 48);
      f.setColor(new Color(0, 0, 0));
      f.drawString("" + Buffer.getCurTile(0) + "", scrx + scrwidth + 25, scry
          + scrheight + 44);
      f.drawString("" + Buffer.getCurTile(1) + "", scrx + scrwidth + 75, scry
          + scrheight + 44);
    }
  }

  int tswidth_t = tswidth / (Buffer.tilesize + 1);
  int tsheight_t = tsheight / (Buffer.tilesize + 1);

  public void drawTileset(Graphics f) {
    // drawing tileset
    f.setColor(new Color(0, 0, 0));
    f.fillRect(tsx, tsy, tswidth, tsheight);

    int maxt = Math.min(start + tswidth_t * tsheight_t, cur_map.getTileset()
        .getLength());

    for (int i = start; i < maxt; i++) {
      f.drawImage(cur_map.getTileset().getTileContents(i), tsx
          + (((i - start) % tswidth_t) * (Buffer.tilesize + 1)), tsy
          + (((i - start) / tswidth_t) * (Buffer.tilesize + 1)), new Color(0),
          this);
    }
  }

  private Vector<TileGroup> Tile_Groups = new Vector<TileGroup>();

  public void drawTileGroups(Graphics f) {
    /*
     * what is needed: V Vector for storing the Tile Groups (as part of this
     * frame for now, rather than Buffer?) V Method for loading in existing tile
     * groups VV iterate over all files in directory VV load each of them and
     * add them to the vector V Method for generating and storing a thumbnail
     * image for each Tile Group V thumbnail preview drawing code. * thumbnail
     * panel drawing code (to be placed in this function). - mouse control code
     * for selecting TGs and placing them on the map.
     */

    f.setColor(new Color(0, 0, 0));
    f.fillRect(tsx, tsy, tswidth, tsheight);

    int tgwidth_t = tswidth_t / 2;
    int tgheight_t = tsheight_t / 2;

    int maxt = Math.min(start + tgwidth_t * tgheight_t, Tile_Groups.size());

    for (int i = start; i < maxt; i++) {
      System.out.println("iter: " + i + " " + maxt);
      f.drawImage(Lib_Image.renderTileGroup(Buffer.getCurMap(), Tile_Groups
          .get(i).tiles(), Tile_Groups.get(i).w(), Tile_Groups.get(i).h(),
          Tile_Groups.get(i).layers()), tsx
          + (((i - start) % tgwidth_t) * (2 * Buffer.tilesize + 2)), tsy
          + (((i - start) / tgwidth_t) * (2 * Buffer.tilesize + 2)), new Color(
          0), this);
    }
  }

  void paintMouseOver(Graphics f) {
    /* Mouseover part */
    f.setColor(new Color(238, 238, 238));
    f.fillRect(600, scrheight + 60, 150, 20);
    f.setColor(new Color(0, 0, 0));
    f.drawString(mouseover, 600, scrheight + 72);
  }

  int row1y = 26;
  int row2y = 52;

  public void paint(Graphics f) {
    super.paint(f);
    // Graphics2D g = (Graphics2D) f;

    // f.drawImage(bg, 3, 22, this);
    f.drawImage(resize, 36, scry + scrheight + row2y, this);
    f.drawImage(save, 36, scry + scrheight + row1y, this);
    f.drawImage(load, 64, scry + scrheight + row2y, this);
    f.drawImage(tile, 64, scry + scrheight + row1y, this);
    f.drawImage(newmap, 92, scry + scrheight + row1y, this);
    f.drawImage(to_png, 92, scry + scrheight + row2y, this);
    f.drawImage(ts_save, 120, scry + scrheight + row1y, this);
    f.drawImage(ts_load, 120, scry + scrheight + row2y, this);
    f.drawImage(tog_roof, 148, scry + scrheight + row1y, this);
    f.drawImage(sprite, 148, scry + scrheight + row2y, this);

    drawLayerButtons(f);

    f.drawImage(uparrow, tsx + tswidth, 45, this);
    f.drawImage(downarrow, tsx + tswidth, tsy + tsheight, this);

    // f.drawString("CurTile = ", 31, 304);
    paintCurTiles(f);

    if (!show_tilegroups) {
      start = 0;
      drawTileset(f);
    } else {
      start = 0;
      drawTileGroups(f);
    }

    paintMouseOver(f);
  }

  public void update() {
    // super.update(f);

    System.out.println("update");

    Graphics f = this.getGraphics();
    // this.paint(this.getGraphics());

    if (Buffer.FullDraw == true) {
      this.paint(f);
    } else {
      paintCurTiles(f);
      drawLayerButtons(f);
      drawTileset(f);
    }
  }

  /* Updates the current tile only! */
  public void updateCurTile(int slot) {
    Graphics f = this.getGraphics();
    paintCurTiles(f);
  }

  /* Updates the layer tabs only! */
  public void updateCurLayer(Graphics f) {
    drawLayerButtons(f);
    paintMouseOver(f);
    paintCurTiles(f);
  }

  /* Layer Button Display */
  public void drawLayerButtons(Graphics f) {
    f.drawImage(button1, 7, 87, this);
    f.drawImage(button2, 7, 112, this);
    f.drawImage(button3, 7, 137, this);
    f.drawImage(button4, 7, 162, this);
    f.drawImage(button5, 7, 187, this);
    f.drawImage(button6, 7, 212, this);
  }

  public void actionPerformed(ActionEvent e) {

    // Tile animation
    anim_iterator++;
    if (anim_iterator >= anim_delay) {
      anim_iterator = 0;
      Buffer.getCurMap().updateMap();
    }

    // Map repaint
    // this.paint(this.getGraphics());
    screen.repaint();

  }

  // Map Scrolling speed!
  private int scrollspeed = 24;
  private boolean bucketfill = false;

  /* Tile group parameters. */
  private boolean usetilegroup = false;
  private int tilegroup_start_x = 0;
  private int tilegroup_start_y = 0;

  public void updateScreenAndMapMouseOver(Graphics g) {
    screen.Update(x, y);
    this.mouseover = "Map x: " + (mx + this.x) / Buffer.tilesize + ", y: "
        + (my + this.y) / Buffer.tilesize;
    paintMouseOver(g);
  }

  public void ScrollTileset(int change) {
    int start_old = this.start;
    this.start = Math.min(Math.max(0, this.start + change * tswidth_t), cur_map
        .getTileset().getLength() - (tswidth_t * tsheight_t));
    if (this.start != start_old) {
      drawTileset(this.getGraphics());
    }
  }

  public void keyPressed(KeyEvent e) {
    // Key controls
    int key = e.getKeyCode();

    // The arrow keys are used to scroll the map.
    if (key == KeyEvent.VK_UP) {
      /*if (MouseInTileArea()) { // tile scroll with mouse wheel
        ScrollTileset(-1);
      } else */if (y > (scrollspeed - 1)) {
        y -= scrollspeed;
      }
      updateScreenAndMapMouseOver(this.getGraphics());
    }
    if (key == KeyEvent.VK_DOWN) {
      /*if (MouseInTileArea()) { // tile scroll with mouse wheel
        ScrollTileset(1);
      } else*/ if (y < (Buffer.getCurMap().getHeight()) * Buffer.tilesize
          - (scrheight + scrollspeed)) {
        y += scrollspeed;
      }
      updateScreenAndMapMouseOver(this.getGraphics());
    }
    if (key == KeyEvent.VK_LEFT) {
      if (x > (scrollspeed - 1))
        x -= scrollspeed;
      updateScreenAndMapMouseOver(this.getGraphics());
    }
    if (key == KeyEvent.VK_RIGHT) {
      if (x < (Buffer.getCurMap().getWidth()) * Buffer.tilesize
          - (scrwidth + scrollspeed))
        x += scrollspeed;
      updateScreenAndMapMouseOver(this.getGraphics());
    }

    // Keys 1,2 and 3 are used to switch layers.
    if (key == KeyEvent.VK_1) {
      Buffer.setCurLayer(0);
      button1 = b1B;
      button2 = b2A;
      button3 = b3A;
      button4 = b4A;
      button5 = b5A;
      button6 = b6A;
      this.updateCurLayer(this.getGraphics());
    }
    if (key == KeyEvent.VK_2) {
      Buffer.setCurLayer(1);
      button1 = b1A;
      button2 = b2B;
      button3 = b3A;
      button4 = b4A;
      button5 = b5A;
      button6 = b6A;
      this.updateCurLayer(this.getGraphics());
    }
    if (key == KeyEvent.VK_3) {
      Buffer.setCurLayer(2);
      button1 = b1A;
      button2 = b2A;
      button3 = b3B;
      button4 = b4A;
      button5 = b5A;
      button6 = b6A;
      this.updateCurLayer(this.getGraphics());
    }
    if (key == KeyEvent.VK_4) // Layer 4!
    {
      Buffer.setCurLayer(6);
      button1 = b1A;
      button2 = b2A;
      button3 = b3A;
      button4 = b4B;
      button5 = b5A;
      button6 = b6A;
      this.updateCurLayer(this.getGraphics());
    }
    if (key == KeyEvent.VK_5) // Obstruction layer!
    {
      Buffer.setCurLayer(3);
      button1 = b1A;
      button2 = b2A;
      button3 = b3A;
      button4 = b4A;
      button5 = b5B;
      button6 = b6A;
      this.updateCurLayer(this.getGraphics());
    }
    if (key == KeyEvent.VK_6) // Event layer!
    {
      Buffer.setCurLayer(4);
      button1 = b1A;
      button2 = b2A;
      button3 = b3A;
      button4 = b4A;
      button5 = b5A;
      button6 = b6B;
      this.updateCurLayer(this.getGraphics());
    }

    if (key == KeyEvent.VK_S) // Key S invokes the save dialogue
    {
      // Saving in SMF1 format
      if(!Buffer.linkedtileset.equals("none")) {
        FileIO.SaveTileset(Buffer.linkedtileset,
            Lib_Util.Tileset2SMF_Tileset1(Buffer.getCurMap().getTileset()),
            this.jframeparent);
      }
      FileIO.SaveMap(Lib_Util.WalkMap2SMF_WalkMap1(Buffer.getCurMap(), Buffer.linkedtileset),
          this.jframeparent);
    }
    if (key == KeyEvent.VK_L) // Key L invokes the load dialogue
    {
      this.stopAnimation();
      // Loading in SMF1 format
      Buffer.setCurMap(Lib_Util.SMF_WalkMap12WalkMap((SMF_WalkMap1) FileIO
          .LoadMap(this.jframeparent)));
      Buffer.initializeTiles(Buffer.getCurMap());
      this.cur_map = Buffer.getCurMap();
      screen.Update(0, 0);
      this.paint(this.getGraphics());
      this.startAnimation();
    }

    if (key == KeyEvent.VK_F5) // Key F5 invokes a very simple refresh :)
    {
      this.paint(this.getGraphics());
    }
    if (key == KeyEvent.VK_SHIFT) {
      scrollspeed = 96;
      bucketfill = true;
    }
    if (key == KeyEvent.VK_CONTROL) {
      usetilegroup = true;
    }
    if (key == KeyEvent.VK_G) {
      // toggle view between tiles and tile groups. Should add a button
      // for this too!
      if (!show_tilegroups) {
        show_tilegroups = true;
        Buffer.setCurTile(0, 0);
        Buffer.setCurTile(0, 1);
      } else {
        show_tilegroups = false;
        Buffer.setCurTile(0, 0);
        Buffer.setCurTile(0, 1);
      }
      this.paint(this.getGraphics());
    }
  }

  public void keyTyped(KeyEvent e) {
  }

  public void keyReleased(KeyEvent e) {
    // Key controls
    int key = e.getKeyCode();
    if (key == KeyEvent.VK_SHIFT) {
      scrollspeed = 24;
      bucketfill = false;
    }
    if (key == KeyEvent.VK_CONTROL) {
      usetilegroup = false;
    }
  }

  int lastobsaction = 1; // sets obs to 1 on default when

  int mx;
  int my;
  boolean mb1; // left mouse button
  boolean mb2; // right mouse button

  boolean MouseInTileArea() {
    if (mx > tsx && mx < tsx + tswidth + 1 && my > tsy
        && my < tsy + tsheight + 1) {
      return true;
    }
    return false;
  }

  public boolean checkButton(String button_name) {
    if (button_name.equals("Resize Map")) {
      return (mx > 35 && mx < 60 && my > scry + scrheight + row2y && my < scry
          + scrheight + row2y + 25);
    }
    if (button_name.equals("Save Map As")) {
      return (mx > 35 && mx < 60 && my > scry + scrheight + row1y && my < scry
          + scrheight + row1y + 25);
    }
    if (button_name.equals("Load Map")) {
      return (mx > 63 && mx < 88 && my > scry + scrheight + row2y && my < scry
          + scrheight + row2y + 25);
    }
    if (button_name.equals("Tile Editor")) {
      return (mx > 63 && mx < 88 && my > scry + scrheight + row1y && my < scry
          + scrheight + row1y + 25);
    }
    if (button_name.equals("New Map")) {
      return (mx > 91 && mx < 116 && my > scry + scrheight + row1y && my < scry
          + scrheight + row1y + 25);
    }
    if (button_name.equals("Export To PNG")) {
      return (mx > 91 && mx < 116 && my > scry + scrheight + row2y && my < scry
          + scrheight + row2y + 25);
    }
    if (button_name.equals("Save Tileset As")) {
      return (mx > 119 && mx < 144 && my > scry + scrheight + row1y && my < scry
          + scrheight + row1y + 25);
    }
    if (button_name.equals("Load Tileset")) {
      return (mx > 119 && mx < 144 && my > scry + scrheight + row2y && my < scry
          + scrheight + row2y + 25);
    }
    if (button_name.equals("Toggle Roofs")) {
      return (mx > 147 && mx < 172 && my > scry + scrheight + row1y && my < scry
          + scrheight + row1y + 25);
    }
    if (button_name.equals("Sprite Editor")) {
      return (mx > 147 && mx < 172 && my > scry + scrheight + row2y && my < scry
          + scrheight + row2y + 25);
    }
    return false;
  }

  public void mousePressed(MouseEvent e) {
    int button_status = e.getButton();

    if (button_status == e.BUTTON1) {
      mb1 = true;
    }
    if (button_status == e.BUTTON2 || button_status == e.BUTTON3) {
      mb2 = true;
    }

    mx = e.getX();
    my = e.getY();
    int tile_len = cur_map.getTileset().getLength();

    /* TILE PICKER */
    if (MouseInTileArea()) {
      int selected = 0;
      if (!show_tilegroups) { // select single tiles
        selected = ((e.getX() - tsx) / (Buffer.tilesize + 1))
            + (((e.getY() - tsy) / (Buffer.tilesize + 1)) * tswidth_t)
            + this.start;
      } else { // select tile groups, which have double-sized panels.
        selected = ((e.getX() - tsx) / (Buffer.tilesize * 2 + 2))
            + (((e.getY() - tsy) / (Buffer.tilesize * 2 + 2)) * (tswidth_t/2))
            + this.start;
      }
      if (selected < tile_len) {
        if (mb1) {
          Buffer.setCurTile(selected, 0);
          this.updateCurTile(0);
        } else {
          Buffer.setCurTile(selected, 1);
          this.updateCurTile(1);
        }
      }

    }

    /* MAP PANEL */
    int x = (mx + this.x) / Buffer.tilesize;
    int y = (my + this.y) / Buffer.tilesize;
    WalkMap map = Buffer.getCurMap();
    int layer = Buffer.getCurLayer();

    if (e.getSource() == screen && mx < scrwidth && my < scrheight) {
      if (!show_tilegroups) {
        if (bucketfill == true) {
          if (layer != 3 && layer != 4) { // normal layers
            int curValue = map.getTiles()[x][y][layer];
            if (mb1) {
              Lib_Map
                  .TileFill(map, x, y, layer, curValue, Buffer.getCurTile(0));
            } else {
              Lib_Map
                  .TileFill(map, x, y, layer, curValue, Buffer.getCurTile(1));
            }
          }
        } else if (usetilegroup == true) {
          tilegroup_start_x = this.map_mtx;
          tilegroup_start_y = this.map_mty;
          /* Start save TileGroup dialog */
          TileGroupDialog t = new TileGroupDialog(this, tilegroup_start_x,
              tilegroup_start_y, map.getTiles());
          /*
           * Update Tile Groups so that the new group can be used in the editor.
           */
          Tile_Groups = TileGroup.ReadTileGroupsFromDirectory();
          this.paint(this.getGraphics());
        } else {
          if (layer != 3) { // normal layers
            if (mb1 || layer == 4) {
              map.setBlock(x, y, layer, Buffer.getCurTile(0));
            } else {
              map.setBlock(x, y, layer, Buffer.getCurTile(1));
            }
          } else { // obstruction layer!
            if (mb1) {
              map.setBlock(x, y, 3, 1);
              lastobsaction = 1;
            } else if (mb2) {
              map.setBlock(x, y, 3, 0);
              lastobsaction = 0;
            }
          }
        }

      } else { // draw tile group on map.
        System.out.println("Drawing tile group " + this.map_mtx + " "
            + this.map_mty);
        if (mb1) {
          Lib_Map.DrawTileGroup(map, this.map_mtx, this.map_mty, Tile_Groups
              .get(Buffer.getCurTile(0)).tiles());
        } else {
          Lib_Map.DrawTileGroup(map, this.map_mtx, this.map_mty, Tile_Groups
              .get(Buffer.getCurTile(1)).tiles());
        }
      }
    }

    /* BUTTON PANEL */
    /* Resize Map */
    if (checkButton("Resize Map")) {
      ResizeDialog R = new ResizeDialog(this, "Resize Map:");
    }
    /* Save Map as... */
    else if (checkButton("Save Map As")) {
      this.stopAnimation();
      // Saving in SMF1 format
      if(!Buffer.linkedtileset.equals("none")) {
        FileIO.SaveTileset(Buffer.linkedtileset,
            Lib_Util.Tileset2SMF_Tileset1(Buffer.getCurMap().getTileset()),
            this.jframeparent);
      }
      FileIO.SaveMap(Lib_Util.WalkMap2SMF_WalkMap1(Buffer.getCurMap(), Buffer.linkedtileset),
          (JFrame) this.jframeparent);
      this.startAnimation();
    }

    /* Load Map */
    if (checkButton("Load Map")) {
      this.stopAnimation();
      // Loading in SMF1 format
      Buffer.setCurMap(Lib_Util.SMF_WalkMap12WalkMap((SMF_WalkMap1) FileIO
          .LoadMap(this.jframeparent)));
      Buffer.initializeTiles(Buffer.getCurMap());
      this.cur_map = Buffer.getCurMap();
      screen.Update(0, 0);
      this.paint(this.getGraphics());
      this.startAnimation();
    }
    /* Tile Editor */
    if (checkButton("Tile Editor")) {
      TileDialog dia = new TileDialog(this, "Tile Properties",
          Buffer.getCurTile(0));
      this.update(this.getGraphics());
    }
    /* New Map */
    if (checkButton("New Map")) {
      this.stopAnimation();
      Buffer.setCurMap((WalkMap) new WalkMap(new Tileset(), 35, 35, Buffer.tilesize));
      Buffer.initializeTiles(Buffer.getCurMap());
      this.cur_map = Buffer.getCurMap();
      screen.Update(0, 0);
      this.paint(this.getGraphics());
      this.startAnimation();
    }

    /* Map to PNG export */
    if (checkButton("Export To PNG")) {
      FileIO.RenderToImage(0);
      FileIO.RenderToImage(1);
      FileIO.RenderToImage(2);
      FileIO.RenderToImage(3);
    }

    /* Save Tileset as... */
    if (checkButton("Save Tileset As")) {
      this.stopAnimation();
      // Saving in SMF1 format
      FileIO.SaveTileset(
          Lib_Util.Tileset2SMF_Tileset1(Buffer.getCurMap().getTileset()),
          this.jframeparent);
      this.startAnimation();
    }

    /* Load Tileset as... */
    if (checkButton("Load Tileset")) {
      this.stopAnimation();
      // Saving in SMF1 format
      Buffer.getCurMap().setTileset(
          Lib_Util.SMF_Tileset12Tileset((SMF_Tileset1) FileIO
              .LoadTileset(this.jframeparent)));
      Buffer.initializeTiles(Buffer.getCurMap());
      this.cur_map = Buffer.getCurMap();
      this.paint(this.getGraphics());
      this.startAnimation();
    }

    /* Toggle Roof visibility */
    if (checkButton("Toggle Roofs")) {
      this.stopAnimation();
      if (Buffer.visibleRoofs == true) {
        Buffer.visibleRoofs = false;
      } else {
        Buffer.visibleRoofs = true;
      }
      this.startAnimation();
    }

    /* Sprite Editor */
    if (checkButton("Sprite Editor")) {
      SpriteDialog dia = new SpriteDialog(this, "Edit Sprites");
      this.update(this.getGraphics());
    }

    /* TILE SCROLL ARROWS */
    // g.drawImage(uparrow,502,45,this);
    // g.drawImage(downarrow,502,289,this);
    // size = 7 x 6

    if (mx > tsx + tswidth && mx < tsx + tswidth + 8 && my > 45 && my < 52) {
      ScrollTileset(-5);
    }

    if (mx > tsx + tswidth && mx < tsx + tswidth + 8 && my > tsy + tsheight
        && my < tsy + tsheight + 8) {
      ScrollTileset(5);
    }
  }

  public void mouseReleased(MouseEvent e) {
    int button_status = e.getButton();
    if (button_status == MouseEvent.BUTTON1) {
      mb1 = false;
    }
    if (button_status == MouseEvent.BUTTON2
        || button_status == MouseEvent.BUTTON3) {
      mb2 = false;
    }
  }

  public void mouseEntered(MouseEvent e) {
  }

  public void mouseExited(MouseEvent e) {
  }

  public void mouseClicked(MouseEvent e) {
  }

  public void mouseDragged(MouseEvent e) {
    if (!show_tilegroups) {
      // changes tile value whenever dragged and clicked.
      int mx = e.getX();
      int my = e.getY();
      int cur_tile = Buffer.getCurTile(1);
      if (mb1) {
        cur_tile = Buffer.getCurTile(0);
      }

      int x = (mx + this.x) / Buffer.tilesize;
      int y = (my + this.y) / Buffer.tilesize;
      if (e.getSource() == screen && mx < scrwidth && my < scrheight) {
        if (Buffer.getCurLayer() < 3 || Buffer.getCurLayer() == 6) { // normal
          // layers
          Buffer.getCurMap().setBlock(x, y, Buffer.getCurLayer(), cur_tile);
        } else if (Buffer.getCurLayer() == 3) { // obstruction layer!
          Buffer.getCurMap().setBlock(x, y, 3, this.lastobsaction);
          /* Currently no land effect supported yet. Only obs or non-obs. */
        }
      }
    }
  }

  public void mouseMoved(MouseEvent e) {
    int changed = 0;
    if (e.getSource() == screen) {
      map_mtx = (e.getX() + this.x) / Buffer.tilesize;
      map_mty = (e.getY() + this.y) / Buffer.tilesize;
      this.mouseover = "Map x: " + map_mtx + ", y: " + map_mty;
      Graphics f = this.getGraphics();
      paintMouseOver(f);
    } else if (e.getSource() == this) {
      /* Mouseover part */
      mx = e.getX();
      my = e.getY();
      if (MouseInTileArea()) {
        if (this.mouseover != "Tile Picker") {
          this.mouseover = "Tile Picker";
          changed = 1;
        }
      } else if (checkButton("Resize Map")) {
        if (this.mouseover != "Resize Map") {
          this.mouseover = "Resize Map";
          changed = 1;
        }
      } else if (checkButton("Save Map As")) {
        if (this.mouseover != "Save Map As...") {
          this.mouseover = "Save Map As...";
          changed = 1;
        }
      } else if (checkButton("Load Map")) {
        if (this.mouseover != "Load Map") {
          this.mouseover = "Load Map";
          changed = 1;
        }
      } else if (checkButton("New Map")) {
        if (this.mouseover != "New Map") {
          this.mouseover = "New Map";
          changed = 1;
        }
      } else if (checkButton("Tile Editor")) {
        if (this.mouseover != "Tile Editor") {
          this.mouseover = "Tile Editor";
          changed = 1;
        }
      } else if (checkButton("Save Tileset As")) {
        if (this.mouseover != "Save Tileset") {
          this.mouseover = "Save Tileset";
          changed = 1;
        }
      } else if (checkButton("Load Tileset")) {
        if (this.mouseover != "Load Tileset") {
          this.mouseover = "Load Tileset";
          changed = 1;
        }
      } else if (checkButton("Toggle Roofs")) {
        if (this.mouseover != "Toggle Roofs") {
          this.mouseover = "Toggle Roofs";
          changed = 1;
        }
      } else if (mx > 6 && mx < 21 && my > 86 && my < 107) {
        if (this.mouseover != "Layer 1") {
          this.mouseover = "Layer 1";
          changed = 1;
        }
      } else if (mx > 6 && mx < 21 && my > 111 && my < 132) {
        if (this.mouseover != "Layer 2") {
          this.mouseover = "Layer 2";
          changed = 1;
        }
      } else if (mx > 6 && mx < 21 && my > 136 && my < 157) {
        if (this.mouseover != "Layer 3") {
          this.mouseover = "Layer 3";
          changed = 1;
        }
      } else if (mx > 6 && mx < 21 && my > 161 && my < 182) {
        if (this.mouseover != "Layer 4") {
          this.mouseover = "Layer 4";
          changed = 1;
        }
      } else if (mx > 6 && mx < 21 && my > 186 && my < 207) {
        if (this.mouseover != "Obstruction Layer") {
          this.mouseover = "Obstruction Layer";
          changed = 1;
        }
      } else if (mx > 6 && mx < 21 && my > 211 && my < 232) {
        if (this.mouseover != "Script Zone Layer") {
          this.mouseover = "Script Zone Layer";
          changed = 1;
        }
      } else if (checkButton("Export To PNG")) {
        if (this.mouseover != "Export to PNG") {
          this.mouseover = "Export to PNG";
          changed = 1;
        }
      }

      else {
        if (this.mouseover != "") {
          this.mouseover = "";
          changed = 1;
        }
      }
      if (changed == 1) {
        changed = 0;
        Graphics f = this.getGraphics();
        paintMouseOver(f);
      }
    }
  }

  public void mouseWheelMoved(MouseWheelEvent e) {
    if (MouseInTileArea()) { // tile scroll with mouse wheel
      int rotation = e.getWheelRotation();
      ScrollTileset(rotation*5);
    }
  }

  public void Refocus() {
    prompt.requestFocus();
  }

  public void windowGainedFocus(WindowEvent e) {
    Refocus();
    timer.start();
  }

  public void windowLostFocus(WindowEvent e) {
    timer.stop();
  }
}