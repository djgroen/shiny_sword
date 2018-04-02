
import java.awt.*;
import java.io.*;
import java.awt.image.*;

/*
	Tile.java
  	(c)1999-2002 SSC Development Team
	Function: Managing single Tile data structure for use in maps.
	Allowed Dependencies: None
 */

public class Tile implements Serializable {
    //private BufferedImage contents;	//The tile graphic

    private int nextTile = 0;
    public int landEffect = 0;
    private int[] rgbs;

    public Tile(int tilesize) {
        this.rgbs = new int[tilesize * tilesize];
    }

    public int[] getRgbs() {
        return this.rgbs;
    }

    public void setRgbs(int[] rgbs) {
        this.rgbs = rgbs;
    }

    public Tile(BufferedImage contents, int tilesize) {	//_very_ primitive constructor

        this.rgbs = new int[tilesize * tilesize];
        contents.getRGB(0, 0, tilesize, tilesize, rgbs, 0, tilesize);
    }

    public BufferedImage getSource(int tilesize) {

        BufferedImage contents = new BufferedImage(tilesize, tilesize, BufferedImage.TYPE_INT_ARGB);
        contents.setRGB(0, 0, tilesize, tilesize, rgbs, 0, tilesize);
        return contents;
    }

    public int getNextTile() {
        return nextTile;
    }

    public void setNextTile(int n) {
        this.nextTile = n;
    }

}
