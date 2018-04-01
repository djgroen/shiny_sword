

import static graphics.ConvertImage.cropImage;
import static graphics.ConvertImage.scaleImage;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import static java.lang.System.out;
import java.util.*;
import javax.swing.*;

/*
 Tileset.java
 (c)1999-2002 SSC Development Team
 Functions: 
 -Interpreting Tileset resource files.
 -Managing the Tileset data structure and associated tiles for use in maps.
 Allowed Dependencies: Tile.java, Lib_Image.java
 */
public class Tileset implements Serializable {
  private Vector<Tile> tiles; // Contains all the tiles of the tileset.
  private int length; // Amount of different tiles in the tileset.

  public Tileset() {
    tiles = new Vector<>();
    for (int i = 0; i < 50; i++) {
      tiles.addElement(new Tile(tilesize));
    }

    this.length = tiles.size();
  }

  public Tileset(String sourcefile, int sourcesize, int destsize, boolean padding) { // Constructor
    tiles = new Vector<>();
    Image tileset = new ImageIcon(sourcefile).getImage();
    int ssize_padded = sourcesize;
    if (padding) {
      ssize_padded += 1;
    }
    int height = tileset.getHeight(null) / (ssize_padded);
    int width = tileset.getWidth(null) / (ssize_padded);
    
    BufferedImage t,u;
    
    // For loop to scan tiles from gif file
    for (int j = 0; j < height; j++) {
      for (int i = 0; i < width; i++) {
        t =     cropImage(tileset, i * (ssize_padded), j
            * (ssize_padded), sourcesize, sourcesize);
        if(sourcesize != destsize) {
          u =       scaleImage(t, sourcesize, sourcesize, destsize, destsize);
        } else { u = t; }
        tiles.addElement(new Tile(u, destsize));
      }
    }

    this.length = tiles.size();
  }

  public Tile getTile(int index) {
 // If the index is outside the Tile Vector
    if (index >= tiles.size()) {
            out.println("Tile #" + index
          + " does not reside in the tileset. Grabbing tile 0 instead");
      return tiles.elementAt(0);
    }
    return (Tile) tiles.elementAt(index);
  }

  public void addTile() {
    tiles.addElement(new Tile(tilesize));
    length++;
  }

  public void setTile(int index, Tile tile) {
    tiles.setElementAt(tile, index);
  }

  public BufferedImage getTileContents(int index) { // Obtains data of specified
                                                    // tile

    // If the index is outside the Tile Vector
    if (index >= tiles.size()) {
            out.println("Tile #" + index
          + " does not reside in the tileset. Grabbing tile 0 instead");
      return getTileContents(0);
    }

    BufferedImage contents = Buffer.getTile(index);
    return contents;

    // Otherwise
    // Tile t = (Tile) tiles.elementAt(index);
    // return t.getContents();
  }

  public int getLength() {
    return length;
  }
}