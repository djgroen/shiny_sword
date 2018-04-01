import static graphics.ConvertImage.cropImage;
import static graphics.ConvertImage.scaleImage;
import io.*;
import java.awt.FileDialog;
import static java.awt.FileDialog.LOAD;
import static java.awt.FileDialog.SAVE;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import static java.awt.image.BufferedImage.TYPE_INT_RGB;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutput;
import java.io.ObjectOutputStream;
import static java.lang.System.out;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import static java.nio.channels.FileChannel.MapMode.READ_ONLY;
import static java.nio.charset.Charset.defaultCharset;
import static javax.imageio.ImageIO.write;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import static javax.swing.JFileChooser.APPROVE_OPTION;
import javax.swing.JFrame;

/*
 FileIO.java 
 (c)1999-2003 SSC Development Team
 Function: File interaction library
 Allowed Dependencies: None	
 */

public class FileIO {
  // TODO: Implement Load/Save dialogues!

  public static void SaveMap(Object object, JFrame parent) {
    // Open save dialog
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new SMFFilter());
    chooser.setAcceptAllFileFilterUsed(false);
    chooser.setDialogTitle("Save .smf Map");

    File f;
    try {
      f = new File(new File("maps/").getCanonicalPath());
      // Set the current directory
      chooser.setCurrentDirectory(f);
    } catch (IOException e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }

    int returnVal = chooser.showSaveDialog(parent);

    if (returnVal == APPROVE_OPTION) {
            out.println("You chose to save this file: "
          + chooser.getSelectedFile().getAbsolutePath());

      String output = chooser.getSelectedFile().getAbsolutePath();

      if (!output.endsWith(".smf")) {
        output = output + ".smf";
      }

      // Serialize to a file
      ObjectOutput out;
      try {
        out = new ObjectOutputStream(new FileOutputStream(chooser
            .getSelectedFile().getAbsolutePath()));
        out.writeObject(object);
        out.close();
      } catch (FileNotFoundException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
      }
    }
  }

  public static void SaveTileGroup(TileGroup tg, JFrame parent) {
    // Open save dialog
    JFileChooser chooser = new JFileChooser();
    chooser.setAcceptAllFileFilterUsed(false);
    chooser.setDialogTitle("Save Tile Group (as .txt)");

    File f;
    try {
      f = new File(new File("maps/tilegroups").getCanonicalPath());
      // Set the current directory
      chooser.setCurrentDirectory(f);
    } catch (IOException e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }

    int returnVal = chooser.showSaveDialog(parent);

    if (returnVal == APPROVE_OPTION) {
            out.println("You chose to save this file: "
          + chooser.getSelectedFile().getAbsolutePath());

      String output = chooser.getSelectedFile().getAbsolutePath();

      if (!output.endsWith(".txt")) {
        output = output + ".txt";
      }

      tg.Write(output);
    }
  }

  public static void SaveTileset(String fname, Object object, JFrame parent) {
    try {
            try ( // Serialize to a file
                    ObjectOutput out = new ObjectOutputStream(new FileOutputStream(fname))) {
                out.writeObject(object);
                // parent.Refocus();
            }
    } catch (FileNotFoundException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }  
  }
  
  public static void SaveTileset(Object object, JFrame parent) {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new TilesFilter());
    chooser.setAcceptAllFileFilterUsed(false);
    chooser.setDialogTitle("Save .tiles tileset");

    File f;
    try {
      f = new File(new File("maps/").getCanonicalPath());
      // Set the current directory
      chooser.setCurrentDirectory(f);
    } catch (IOException e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }

    int returnVal = chooser.showSaveDialog(parent);

    if (returnVal == APPROVE_OPTION) {
            out.println("You chose to save this file: "
          + chooser.getSelectedFile().getAbsolutePath());

      String output = chooser.getSelectedFile().getAbsolutePath();

      if (!output.endsWith(".tiles")) {
        output = output + ".tiles";
      }
      SaveTileset(output, object, parent);

    }
  }

  public static void SaveSpriteImage(BufferedImage[] SpriteImage, JFrame parent) {

    // Open save dialog
    FileDialog dia = new FileDialog(parent, "Save Sprite as PNG...", SAVE);
    dia.setVisible(true);
    if (dia.getFile() == null) {
      dia.dispose();
      return;
    }

    String output = dia.getDirectory() + dia.getFile();

    if (!output.endsWith(".png")) {
      output = output + ".png";
    }
    WriteSpriteImage(SpriteImage, output);
  }

  public static synchronized Object LoadMap(JFrame parent) {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new SMFFilter());
    chooser.setAcceptAllFileFilterUsed(false);
    chooser.setDialogTitle("Load .smf Map");

    File f;
    try {
      f = new File(new File("maps/").getCanonicalPath());
      // Set the current directory
      chooser.setCurrentDirectory(f);
    } catch (IOException e1) {
      // TODO Auto-generated catch block
      e1.printStackTrace();
    }

    int returnVal = chooser.showOpenDialog(parent);

    if (returnVal == APPROVE_OPTION) {
            out.println("You chose to load this file: "
          + chooser.getSelectedFile().getAbsolutePath());

      String input = chooser.getSelectedFile().getAbsolutePath();
            curMapName = input;

      // Deserialize from a file
      File file = new File(input); // was dir + input
            cur_script = ReadProperties(input.substring(0, input.length() - 4)+".scriptfile");
            out.println(input.substring(0, input.length() - 4)+".scriptfile");
      try {
          Object o;
                // Deserialize the object
                try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                    // Deserialize the object
                    o = in.readObject();
                }

        // parent.Refocus();
        return o;
      } catch (ClassNotFoundException e) {
                out.println(e);
                out.println("Unable to recognize stored class.");
      } catch (IOException e) {
                out.println(e);
                out.println("Load failed");
      }
    }
    return null;
  }

  public static synchronized Object LoadTileset(String name) {
    try {
      // Deserialize from a file
      File file = new File(name);
      Object o;
            // Deserialize the object
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                // Deserialize the object
                o = in.readObject();
            }

      return o;
    } catch (ClassNotFoundException e) {
            out.println(e);
            out.println("Unable to recognize stored class.");
    } catch (IOException e) {
            out.println(e);
            out.println("Load failed");
    }
    return null;
  }

  public static synchronized Object LoadTileset(JFrame parent) {
    // Open load dialog
    FileDialog dia = new FileDialog(parent, "Load Tileset file...", LOAD);
    dia.setVisible(true);
    if (dia.getFile() == null || dia.getFile().endsWith(".tiles") == false) {
      dia.dispose();
      // parent.Refocus();
            out
          .println("File has a wrong extension or does not seem to exist!");
      return ((Object) getCurMap().getTileset());
    }
    String input = dia.getFile();
    String dir = dia.getDirectory();
    // System.out.println(dir);

    // Deserialize from a file
    return LoadTileset(dir + input);
  }

  /*
   * Replace the existing tileset with a freshly loaded one from image (with
   * padding)
   */
  public static synchronized void LoadTileset(JDialog parent) {
    // Open load dialog
    FileDialog dia = new FileDialog(parent, "Load Tileset from image...", LOAD);
    dia.setVisible(true);
    if (dia.getFile() == null) {
      dia.dispose();
            out.println("File does not seem to exist!");
      return;
    }
    String input = dia.getFile();
    String dir = dia.getDirectory();
        out.println(dir + input);

        getCurMap().setTileset(new Tileset(dir + input, tilesize, tilesize, true));
        initializeTiles(getCurMap());

    dia.dispose();
  }

  /*
   * String filename = imptiles.getText();
   * System.out.println("The file is: "+filename); if(filename != "") {
   * Buffer.getCurMap
   * ().setTileset(Lib_Util.ImportIntoTileset(filename,Buffer.getCurMap
   * ().getTileset())); Buffer.initializeTiles(Buffer.getCurMap()); }
   */

  /* Add a second tileset to the existing one. */
  public static synchronized void ImportTileSet(JDialog parent) {
    // Open load dialog
    FileDialog dia = new FileDialog(parent, "Load Tileset...", LOAD);
    dia.setVisible(true);
    if (dia.getFile() == null) {
      dia.dispose();
            out.println("File does not seem to exist!");
      return;
    }
    String input = dia.getFile();
    String dir = dia.getDirectory();
        out.println(dir + input);

        getCurMap().setTileset(ImportIntoTileset(dir + input, getCurMap().getTileset()));
        initializeTiles(getCurMap());

    dia.dispose();
  }

  private static BufferedImage[] ConstructSpriteImage(String sourcefile) {
    Image sprite = new ImageIcon(sourcefile).getImage();
    int width = sprite.getWidth(null);
    boolean scaleup = false;

    BufferedImage[] sprite_frames = new BufferedImage[8];

    if (width == 50) {
      scaleup = true;
    }
    BufferedImage t;

    // For loop to scan tiles from gif file
    for (int i = 0; i < 8; i++) {

      if (scaleup) {
        t =     cropImage(sprite, 25 * (i % 2), 25 * (i / 2), 24, 24);
        t =     scaleImage(t, 24, 24, 48, 48);
      } else {
        t =     cropImage(sprite, 50 * (i % 2), 50 * (i / 2), 48, 48);
      }
      sprite_frames[i] = t;
    }
    return sprite_frames;
  }

  /* Add a second tileset to the existing one. */
  public static synchronized BufferedImage[] ImportSpriteImage(JDialog parent) {
    // Open load dialog
    FileDialog dia = new FileDialog(parent,
        "Load Sprite Image: Select a 200x100 .png file", LOAD);
    dia.setVisible(true);
    if (dia.getFile() == null) {
      dia.dispose();
            out.println("File does not seem to exist!");
      return null;
    }
    String input = dia.getFile();
    String dir = dia.getDirectory();
        out.println(dir + input);
    dia.dispose();
    return ConstructSpriteImage(dir + input);
  }

  /*
   * This functions renders a single map layer to a file with corresponding
   * name!
   */
  public static void RenderToImage(int layer) {

    int w = getCurMap().getWidth() * tilesize;
    int h = getCurMap().getHeight() * tilesize;

    // Create a buffered image in which to draw
    BufferedImage bufferedImage = new BufferedImage(w, h, TYPE_INT_RGB);

    // Create a graphics contents on the buffered image
    Graphics2D g2d = bufferedImage.createGraphics();

    if (layer < 3 && layer > -1) {
            renderMap(getCurMap(), g2d, null, 0, 0, w, h, layer, 0);
    } else {
            renderMap(getCurMap(), g2d, null, 0, 0, w
          * tilesize, h * tilesize, 0, 0);
            renderMap(getCurMap(), g2d, null, 0, 0, w
          * tilesize, h * tilesize, 1, 0);
            renderMap(getCurMap(), g2d, null, 0, 0, w
          * tilesize, h * tilesize, 2, 0);
    }

    // Graphics context no longer needed so dispose it
    g2d.dispose();

    try {
      // Save as PNG
      File file = new File("map_full.png");

      if (layer < 3 && layer > -1) {
        file = new File("layer" + layer + ".png");
      }

            write(bufferedImage, "png", file);
    } catch (IOException e) {
    }
  }

  public static void WriteSpriteImage(BufferedImage[] SpriteImage, String output) {
    // Create a buffered image in which to draw
    BufferedImage bufferedImage = new BufferedImage(100, 200, TYPE_INT_ARGB);

    // Create a graphics contents on the buffered image
    Graphics2D g2d = bufferedImage.createGraphics();

    for (int i = 0; i < 8; i++) {
      g2d.drawImage(SpriteImage[i], 50 * (i % 2), 50 * (i / 2), 48, 48, null);
    }
    File file = new File(output);
    try {
            write(bufferedImage, "png", file);
    } catch (IOException e) {
            out.println("Error saving sprite to PNG file.");
    }
  }

  /* Reads a text file, returns a string. */
  public static String loadText(String input) {
    try {
        MappedByteBuffer bb;
            try (FileInputStream stream = new FileInputStream(new File(input))) {
                FileChannel fc = stream.getChannel();
                bb = fc.map(READ_ONLY, 0, fc.size());
            }
      return defaultCharset().decode(bb).toString();
    } catch (IOException e) {
            out.println("Error in loading big text file" + input);
    }
    /* Instead of using default, pass in a decoder. */
    return "ERROR: bigText file not found!";
  }
}